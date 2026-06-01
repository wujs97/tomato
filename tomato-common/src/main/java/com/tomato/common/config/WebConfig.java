package com.tomato.common.config;

import com.tomato.common.handler.LoginUserHandlerMethodArgumentResolve;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addArgumentResolvers(List resolvers) {
        resolvers.add(new LoginUserHandlerMethodArgumentResolve());
    }
}