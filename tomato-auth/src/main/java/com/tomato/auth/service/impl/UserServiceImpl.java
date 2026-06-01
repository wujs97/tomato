package com.tomato.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.auth.entity.SecurityUser;
import com.tomato.auth.mapper.SysRoleMapper;
import com.tomato.auth.mapper.SysUserMapper;
import com.tomato.auth.mapper.SysUserRoleMapper;
import com.tomato.auth.service.SetCacheService;
import com.tomato.common.constant.MessageConstant;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import com.tomato.tomatobean.entity.SysRole;
import com.tomato.tomatobean.entity.SysUser;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @program: tomato
 * @description: 用户管理service
 * @author: wujs
 * @create: 2021-09-29 15:59
 */
@Service
public class UserServiceImpl implements UserDetailsService {

	@Autowired
	private SysUserMapper sysUserMapper;
	@Autowired
	private RedisUtil redisUtil;
	@Autowired
	private SetCacheService setCacheService;
	@Autowired
	private PasswordEncoder passwordEncoder;


	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		//判断登录类型
		String type = "";
		if (username.endsWith(":other_login")) {
			username = username.replace(":other_login", "");
			type = ":other_login";
		}
		SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("name", username));
		if (null == sysUser) {
			throw new UsernameNotFoundException(MessageConstant.USERNAME_PASSWORD_ERROR);
		}
		if (sysUser.getStatus().equals(SysConstant.STATUS_STOP)) {
			throw new DisabledException(MessageConstant.ACCOUNT_DISABLED);
		}
		List<SysRole> roleList;
		Object object = redisUtil.get(RedisConstant.USER_ROLE_LIST + sysUser.getId());
		if (null == object) {
			//缓存中没有用户_角色信息，就去库里面查
			roleList = setCacheService.cacheUserRole(sysUser.getId());
		} else {
			roleList = ObjectCastUtil.toEntityList(object, SysRole.class);
		}
		//如果是手机号登录、根据refresh_token刷新token，密码是根据手机号去数据库查的，这时候需要把密码再加密一次
		if (":other_login".equals(type)) {
			sysUser.setPasswd(passwordEncoder.encode(sysUser.getPasswd()));
		}
		//保存登录的用户信息
		SecurityUser securityUser = new SecurityUser(sysUser, roleList);
		if (!securityUser.isEnabled()) {
			throw new DisabledException(MessageConstant.ACCOUNT_DISABLED);
		} else if (!securityUser.isAccountNonLocked()) {
			throw new LockedException(MessageConstant.ACCOUNT_LOCKED);
		} else if (!securityUser.isAccountNonExpired()) {
			throw new AccountExpiredException(MessageConstant.ACCOUNT_EXPIRED);
		} else if (!securityUser.isCredentialsNonExpired()) {
			throw new CredentialsExpiredException(MessageConstant.CREDENTIALS_EXPIRED);
		}
		return securityUser;
	}
}
