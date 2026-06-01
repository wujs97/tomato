package com.tomato.gateway.authorization;

import com.tomato.common.constant.AuthConstant;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.utils.ObjectCastUtil;
import com.tomato.common.utils.RedisUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.ReactiveAuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/***
 * @Description: 鉴权管理器，用于判断是否有资源的访问权限
 * @Author: wujs
 * @Date: 2021-10-12 14:57
 */
@Component
public class AuthorizationManager implements ReactiveAuthorizationManager<AuthorizationContext> {
	@Autowired
	private RedisUtil redisUtil;

	@Override
	public Mono<AuthorizationDecision> check(Mono<Authentication> mono, AuthorizationContext authorizationContext) {
		//从Redis中获取当前路径可访问角色列表
		URI uri = authorizationContext.getExchange().getRequest().getURI();
		String str = uri.getPath();
		//排除/list/{id}或者list-info/{id}
		if (str.contains("/list/") || str.contains("/list-info/") || str.contains("/listAll/")) {
			str = str.substring(0, str.lastIndexOf("/"));
		}
		Object item = redisUtil.get(RedisConstant.URL_ROLE_RELATION + str);
		ArrayList<String> authorities = new ArrayList<>();
		if (null == item) {
			//如果这个uri没有对应的角色,那么通配该模块下的所有uri 对应的角色
			str = str.substring(0, StringUtils.ordinalIndexOf(str, "/", 3)) + "/*";
			item = redisUtil.get(RedisConstant.URL_ROLE_RELATION + str);
		}
		//不为null 说明该uri有对应的角色,直接使用此uri对应的角色
		if (null != item) {
			//获取缓存中该接口的权限
			List<String> list = ObjectCastUtil.toList(item, String.class).stream().map(it -> it.replaceAll(" ", "")).collect(Collectors.toList());
			list.forEach(it -> authorities.add(AuthConstant.AUTHORITY_PREFIX + it));
		}
		//认证通过且角色匹配的用户可访问当前路径
		return mono
				.filter(Authentication::isAuthenticated)
				.flatMapIterable(Authentication::getAuthorities)
				.map(GrantedAuthority::getAuthority)
				.any(authorities::contains)
				.map(AuthorizationDecision::new)
				.defaultIfEmpty(new AuthorizationDecision(false));
	}

}
