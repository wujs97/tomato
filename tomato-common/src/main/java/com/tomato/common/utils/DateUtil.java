package com.tomato.common.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @program: tomato
 * @description:时间转换
 * @author: wujs
 * @create: 2021-12-07 16:06
 */
public class DateUtil {
	public static Date toDate(String pattern, String time) {
		SimpleDateFormat format = new SimpleDateFormat(pattern);
		try {
			return format.parse(time);
		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static String toStr(String pattern, Date time) {
		SimpleDateFormat format = new SimpleDateFormat(pattern);
		return format.format(time);
	}
}
