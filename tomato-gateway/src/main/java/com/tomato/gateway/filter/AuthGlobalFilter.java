package com.tomato.gateway.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.nimbusds.jose.JWSObject;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.utils.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.util.HashMap;

/***
 * @Description: 将登录用户的JWT转化成用户信息的全局过滤器
 * @Author: wujs
 * @Date: 2021-10-12 11:20
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Autowired
    RedisUtil redisUtil;
    private static Logger LOGGER = LoggerFactory.getLogger(AuthGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (StrUtil.isEmpty(token)) {
            return chain.filter(exchange);
        }
        try {
            //从token中解析用户信息并设置到Header中去
            String realToken = token.replace("Bearer ", "");
            JWSObject jwsObject = JWSObject.parse(realToken);
            String userStr = jwsObject.getPayload().toString();
            //验证用户退出后token是否过期， consumerTokenServices.revokeToken未能真正的删除token
            HashMap map = JSON.parseObject(userStr, HashMap.class);
            Object jwt = redisUtil.get(RedisConstant.USER_LOGIN_TOKEN +map.get("jti") + "");
            if (null == jwt) {
                ServerHttpResponse response = exchange.getResponse();
                String body = JSONUtil.toJsonStr(CommonResult.unauthorized(null));
                DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(Charset.forName("UTF-8")));
                return response.writeWith(Mono.just(buffer));
            }
            LOGGER.info("AuthGlobalFilter.filter() 当前操作用户 user:{}", userStr);
            userStr = URLEncoder.encode(userStr, "UTF-8");
            ServerHttpRequest request = exchange.getRequest().mutate().header("user", userStr).build();
            exchange = exchange.mutate().request(request).build();
        } catch (ParseException | UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
