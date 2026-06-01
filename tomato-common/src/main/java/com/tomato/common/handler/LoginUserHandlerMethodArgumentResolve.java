package com.tomato.common.handler;

import cn.hutool.json.JSONUtil;
import com.tomato.tomatobean.entity.LoginUserInfo;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.net.URLDecoder;

/**
 * @ClassName: LoginUserHandlerMethodArgumentResolve
 * @Author: wujs
 * @Time: 2022/1/15 13:51
 */
public class LoginUserHandlerMethodArgumentResolve implements HandlerMethodArgumentResolver {
    /**
     * 用于判定是否需要处理该参数分解，返回true为需要，并会去调用下面的方法resolveArgument。
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().isAssignableFrom(LoginUserInfo.class) && parameter.hasParameterAnnotation(com.tomato.common.annotation.LoginUser.class);
    }

    /**
     * 真正用于处理参数分解的方法，返回的Object就是controller方法上的形参对象。
     */
    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer container, NativeWebRequest request, WebDataBinderFactory factory) throws Exception {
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

