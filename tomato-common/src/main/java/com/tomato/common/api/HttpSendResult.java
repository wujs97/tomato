package com.tomato.common.api;

import lombok.Data;

/**
 * @program: tomato
 * @description: 调用第三方接口返回值
 * @author: wujs
 * @create: 2022-01-25 15:37
 */
@Data
public class HttpSendResult<T> {
	private Integer code;
	private T data;
	private boolean success;
	private String message;
}
