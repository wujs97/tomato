package com.tomato.auth.controller;


import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.nimbusds.jose.JWSObject;
import com.tomato.auth.entity.Oauth2TokenDto;
import com.tomato.auth.mapper.OauthAccessTokenMapper;
import com.tomato.auth.mapper.OauthRefreshTokenMapper;
import com.tomato.auth.mapper.SysUserMapper;
import com.tomato.auth.microservice.consumer.SysUserRegisterService;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.utils.DingMsgUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.tomatobean.entity.OauthAccessToken;
import com.tomato.tomatobean.entity.OauthRefreshToken;
import com.tomato.tomatobean.entity.LoginUserInfo;
import com.tomato.tomatobean.entity.SysUser;
import com.tomato.tomatobean.entity.vo.SysUserVo;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.endpoint.TokenEndpoint;
import org.springframework.security.oauth2.provider.token.ConsumerTokenServices;
import org.springframework.util.CollectionUtils;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/***
 * @Description: 自定义Oauth2获取令牌接口
 * @Author: wujs
 * @Date: 2021-10-15 16:06
 */
@RestController
@RequestMapping("/oauth")
public class AuthController {

	Logger logger = LoggerFactory.getLogger(AuthController.class);

	@Autowired
	private TokenEndpoint tokenEndpoint;

	@Autowired
	private OauthAccessTokenMapper oauthAccessTokenMapper;

	@Autowired
	private OauthRefreshTokenMapper oauthRefreshTokenMapper;

	@Autowired
	private ConsumerTokenServices consumerTokenServices;

	@Autowired
	private SysUserMapper sysUserMapper;

	@Autowired
	private RedisUtil redisUtil;

	@Autowired
	private DingMsgUtil dingMsgUtil;

	@Autowired
	private SysUserRegisterService sysUserRegisterService;

	/**
	 * Oauth2登录认证
	 */
	@RequestMapping(value = "/token", method = RequestMethod.POST)
	public CommonResult<Oauth2TokenDto> postAccessToken(Principal principal, @RequestParam Map<String, String> parameters) throws HttpRequestMethodNotSupportedException {

		//刷新token
		if ("refresh_token".equals(parameters.get("grant_type"))) {
			parameters = dealRefreshToken(parameters);
			if (CollectionUtil.isEmpty(parameters)) {
				return CommonResult.failed("登录已过期，请重新登录");
			}
		}
		//手机号+验证码登录
		if ("phone".equals(parameters.get("type"))) {
			if (StringUtils.isBlank(parameters.get("phone"))) {
				return CommonResult.failed("手机号不能为空");
			}
			Object code = redisUtil.get(RedisConstant.USER_LOGIN_PHONE_CODE + parameters.get("phone"));
			if (null == code || !parameters.get("code").equals(code.toString())) {
				return CommonResult.failed("验证码错误");
			}
			parameters = dealPhoneLogin(parameters);
			if (CollectionUtils.isEmpty(parameters)) {
				return CommonResult.failed("手机号未注册！");
			}
		}

		OAuth2AccessToken oAuth2AccessToken;

		try {
			//先删除数据库里的token数据
			List<OauthAccessToken> accessTokens = oauthAccessTokenMapper.selectList(new QueryWrapper<OauthAccessToken>()
					.eq("user_name", parameters.get("username")));

			if (CollectionUtil.isNotEmpty(accessTokens)) {
				oauthRefreshTokenMapper.delete(new QueryWrapper<OauthRefreshToken>()
						.in("token_id",
								accessTokens.stream()
										.map(OauthAccessToken::getRefreshToken)
										.collect(Collectors.toList())));
				oauthAccessTokenMapper.delete(new QueryWrapper<OauthAccessToken>().eq("user_name", parameters.get("username")));
			}

			oAuth2AccessToken = tokenEndpoint.postAccessToken(principal, parameters).getBody();

		} catch (RuntimeException exception) {
			exception.printStackTrace();
			logger.error("登录错误:" + parameters + " " + exception.getMessage());
			return CommonResult.failed(exception.getMessage());
		}
		assert oAuth2AccessToken != null;
		Oauth2TokenDto oauth2TokenDto = Oauth2TokenDto.builder()
				.token(oAuth2AccessToken.getValue())
				.refreshToken(oAuth2AccessToken.getRefreshToken().getValue())
				.expiresIn(oAuth2AccessToken.getExpiresIn())
				.userName(parameters.get("username"))
				.jti(oAuth2AccessToken.getAdditionalInformation().get("jti").toString())
				.realName(oAuth2AccessToken.getAdditionalInformation().get("real_name") + "")
				.tokenHead("Bearer ").build();
		//把jwt存入Redis
		redisUtil.set(RedisConstant.USER_LOGIN_TOKEN + oAuth2AccessToken.getAdditionalInformation().get("jti").toString(),
				oAuth2AccessToken.getValue(),
				oAuth2AccessToken.getExpiresIn());

		//refresh_token
		redisUtil.set(RedisConstant.USER_LOGIN_REFRESH_TOKEN + oAuth2AccessToken.getAdditionalInformation().get("jti").toString(),
				oAuth2AccessToken.getRefreshToken().getValue(),
				RedisConstant.REFRESH_TOKEN_EXPIRE_TIME);
		//删除旧的refresh_token
		redisUtil.del(RedisConstant.USER_LOGIN_REFRESH_TOKEN + parameters.get("jti"));

		//删除旧的token
		redisUtil.del(RedisConstant.USER_LOGIN_TOKEN + parameters.get("jti"));

		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String str = sdf2.format(new Date());
		dingMsgUtil.sendMsg("用户：" + (parameters.get("username") == null ? parameters.get("phone") : parameters.get("username"))
				+ " 于 " + str + " 登录系统"
		);

		return CommonResult.success(oauth2TokenDto);
	}

	/***
	 * @Description:处理refresh_token重新获取token的情况
	 * @Author: wujs
	 * @Date: 2022-1-19 9:36
	 */
	private Map<String, String> dealRefreshToken(Map<String, String> parameters) {
		Object freshToken = redisUtil.get(RedisConstant.USER_LOGIN_REFRESH_TOKEN + parameters.get("jti"));
		if (null == freshToken) {
			return null;
		}
		//从refresh_token中解析用户名
		JWSObject jwsObject = null;
		try {
			jwsObject = JWSObject.parse((String) freshToken);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		assert jwsObject != null;
		Map map = JSON.parseObject(jwsObject.getPayload().toString(), HashMap.class);
		SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("name", map.get("user_name")));
		if (null == sysUser) {
			return null;
		}
		parameters.put("grant_type", "password");
		parameters.put("username", sysUser.getName() + ":other_login");
		parameters.put("password", sysUser.getPasswd());
		return parameters;

	}

	/***
	 * @Description:处理手机号登录的情况
	 * @Author: wujs
	 * @Date: 2022-1-19 9:36
	 */
	private Map<String, String> dealPhoneLogin(Map<String, String> map) {
		SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("phone", map.get("phone")));
		if (null == sysUser) {
			//如果手机号不存在,则直接注册
			registerUser(map.get("phone"));
			sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("phone", map.get("phone")));
			if (null == sysUser) {
				return null;
			}
		}
		map.put("username", sysUser.getName() + ":other_login");
		map.put("password", sysUser.getPasswd());
		//删除验证码
		redisUtil.del(RedisConstant.USER_LOGIN_PHONE_CODE + map.get("phone"));
		return map;
	}

	private void registerUser(String phone) {
		SysUserVo userVo = new SysUserVo();
		userVo.setPhone(phone);
		sysUserRegisterService.registerUser(userVo);
	}


	@RequestMapping(value = "/out", method = RequestMethod.POST)
	public CommonResult<String> loginOut(@com.tomato.common.annotation.LoginUser LoginUserInfo user, @RequestBody Map<String, String> map) {
		if (StringUtils.isBlank(map.get("token"))) {
			return CommonResult.failed("token不能为空");
		}
		consumerTokenServices.revokeToken(map.get("token").replace("Bearer ", ""));
		redisUtil.del(RedisConstant.USER_LOGIN_TOKEN + user.getJti());
		redisUtil.del(RedisConstant.USER_LOGIN_REFRESH_TOKEN + user.getJti());
		return CommonResult.success("退出成功");
	}
}
