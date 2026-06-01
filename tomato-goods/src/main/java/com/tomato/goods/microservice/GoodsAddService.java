package com.tomato.goods.microservice;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.common.api.CommonResult;
import com.tomato.goods.mapper.GoodsMapper;
import com.tomato.goods.service.GoodsService;
import com.tomato.tomatobean.entity.Goods;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class GoodsAddService {

	Logger logger = LoggerFactory.getLogger(GoodsService.class);
	@Autowired
	private GoodsMapper goodsMapper;

	@RequestMapping(value = "/goods-add-one", method = RequestMethod.GET)
	public CommonResult add() throws Exception {
		List<Goods> goods = goodsMapper.selectList(new QueryWrapper<Goods>().orderByDesc("id").last("limit 1").select("id"));
		Goods good = new Goods();
		if (CollectionUtil.isEmpty(goods)) {
			good.setId(new BigDecimal(1));
		} else {
			good.setId(goods.get(0).getId().add(new BigDecimal(1)));
		}
		good.setDescription("这是商品描述");
		good.setName(good.getId().toString());
		try {
			int i = 1 / 0;
			goodsMapper.insert(good);
			logger.info(good + "插入商品成功");
			return CommonResult.success(good, "插入商品成功");
		} catch (Exception e) {
			e.printStackTrace();
			return CommonResult.failed(good, "插入商品失败");
		}

	}
}
