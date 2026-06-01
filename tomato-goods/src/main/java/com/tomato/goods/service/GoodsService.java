package com.tomato.goods.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tomato.common.api.CommonResult;
import com.tomato.goods.mapper.GoodsMapper;
import com.tomato.tomatobean.entity.Goods;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-10-19
 */
@Service
public class GoodsService extends ServiceImpl<GoodsMapper, Goods> {

	Logger logger = LoggerFactory.getLogger(GoodsService.class);
	@Autowired
	private GoodsMapper goodsMapper;

	public CommonResult add() {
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
			goodsMapper.insert(good);
			logger.info(goods + "插入成功");
			return CommonResult.success(good, "插入成功");
		} catch (Exception e) {
			logger.error(goods + "插入失败");
			return CommonResult.failed(good, "插入失败");
		}
	}
}
