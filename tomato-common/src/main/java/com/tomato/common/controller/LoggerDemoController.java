package com.tomato.common.controller;

import org.apache.logging.log4j.core.util.JsonUtils;

/**
 * @program: tomato
 * @description:
 * @author: wujs
 * @create: 2021-09-23 14:52
 */
public class LoggerDemoController {
	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LoggerDemoController.class);

	public static void main(String... args) {
		log.error("Something else is wrong here");
	}
}
