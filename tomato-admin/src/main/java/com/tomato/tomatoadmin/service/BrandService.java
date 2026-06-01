package com.tomato.tomatoadmin.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tomato.common.api.CommonResult;
import com.tomato.tomatoadmin.mapper.BrandMapper;
import com.tomato.tomatoadmin.microservice.consumer.GoodsService;
import com.tomato.tomatobean.entity.Brand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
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
public class BrandService extends ServiceImpl<BrandMapper, Brand> {
	Logger logger = LoggerFactory.getLogger(BrandService.class);
	@Autowired
	private BrandMapper brandMapper;
	@Autowired
	private GoodsService goodsService;

	public CommonResult add() throws Exception {
		List<Brand> goods = baseMapper.selectList(new QueryWrapper<Brand>().orderByDesc("id").last("limit 1").select("id"));
		Brand brand = new Brand();
		if (CollectionUtil.isEmpty(goods)) {
			brand.setId(new BigDecimal(1));
		} else {
			brand.setId(goods.get(0).getId().add(new BigDecimal(1)));
		}
		brand.setDescription("这是品牌描述");
		brand.setName(brand.getId().toString());

		brandMapper.insert(brand);
		logger.info(brand + "插入品牌成功");
		CommonResult result = goodsService.addGoods();
		logger.info(result + "插入商品成功");
		HashMap<String, Object> map = new HashMap<>();
		map.put("brand", CommonResult.success(brand));
		map.put("goods", result);

		return CommonResult.success(map);

	}

}
