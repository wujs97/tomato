package com.tomato.common.utils;

import cn.hutool.json.JSONUtil;
import com.tomato.tomatobean.entity.LoginUserInfo;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;

/**
 * @program: tomato
 * @description: 当前登录用户
 * @author: wujs
 * @create: 2021-11-22 15:26
 */
public class UserInfo {
	public static LoginUserInfo loginUser() {
		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		HttpServletRequest request = servletRequestAttributes.getRequest();
		String user = request.getHeader("user");
		try {
			user = URLDecoder.decode(user, "UTF-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		LoginUserInfo loginUserInfo = JSONUtil.toBean(user, LoginUserInfo.class);
		return loginUserInfo;
	}
}
