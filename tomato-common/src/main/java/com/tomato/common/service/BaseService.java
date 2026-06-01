package com.tomato.common.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @program: tomato
 * @description: 基础service
 * @author: wujs
 * @create: 2021-09-23 15:03
 */
@Service
public interface BaseService{
	Logger logger = LoggerFactory.getLogger(BaseService.class);

}
