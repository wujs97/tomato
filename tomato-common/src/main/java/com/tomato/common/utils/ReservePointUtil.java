package com.tomato.common.utils;

import com.google.gson.internal.$Gson$Preconditions;

import java.math.BigDecimal;

/**
 * @program: tomato
 * @description: 保留两位小数
 * @author: wujs
 * @create: 2021-12-30 10:03
 */
public class ReservePointUtil {
	/***
	* @Description:
	* @Param object: 需要保留的数字
	* @Param class:  转换的类型  BigDecimal Integer
	* @Param object: 需要保留的数字
	* @Author: wujs
	* @Date: 2021-12-30 10:08
	*/
	public static <T> String ObjectReservePoint(Object object ,Class<T> clazz,Integer number){
		if (null == object) {
			return "";
		}
		if (!(object instanceof BigDecimal)) {
			return object.toString();
		}
		return "";

	}
}
