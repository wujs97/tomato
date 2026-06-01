package com.tomato.common.annotation;

import org.springframework.web.bind.annotation.Mapping;
import java.lang.annotation.*;

/**
 * @author wujs
 * @description: 重复请求过滤
 * @return
 * @date 2022/2/27 17:11
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Mapping
@Documented
public @interface RepeatRequest {

    String clazz();//类的全限定名
    long overdue() default 5000;//失效时间，默认5秒
}
