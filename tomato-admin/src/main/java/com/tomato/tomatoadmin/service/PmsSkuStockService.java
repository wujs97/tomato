package com.tomato.tomatoadmin.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.mapper.PmsSkuStockMapper;
import com.tomato.tomatobean.entity.PmsSkuStock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author wujs
 * @description:商品SKU库存管理Service
 * @date 2022/1/8 12:56
 */


@Service
public class PmsSkuStockService {
    @Autowired
    private PmsSkuStockMapper skuStockMapper;


    
    public List<PmsSkuStock> getList(Long pid,String keyword) {
        QueryWrapper<PmsSkuStock> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(keyword)) {
            queryWrapper.like("sku_code","%"+keyword+"%");
        }
        queryWrapper.eq("product_id",pid);
        return skuStockMapper.selectList(queryWrapper);
    }

    
    public int update(Long pid, List<PmsSkuStock> skuStockList) {
        return skuStockMapper.replaceList(skuStockList);
    }
}
