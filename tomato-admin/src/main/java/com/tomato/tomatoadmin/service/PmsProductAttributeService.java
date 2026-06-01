package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;

import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.mapper.PmsProductAttributeCategoryMapper;
import com.tomato.tomatoadmin.mapper.PmsProductAttributeMapper;
import com.tomato.tomatobean.entity.PmsProductAttribute;
import com.tomato.tomatobean.entity.PmsProductAttributeCategory;
import com.tomato.tomatobean.entity.dto.PmsProductAttributeDto;
import com.tomato.tomatobean.entity.vo.ProductAttrVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author wujs
 * @description: 商品属性管理Service
 * @return
 * @date 2022/1/5 21:44
 */


@Service
public class PmsProductAttributeService {
    @Autowired
    private PmsProductAttributeMapper productAttributeMapper;
    @Autowired
    private PmsProductAttributeCategoryMapper productAttributeCategoryMapper;


    public CommonResult getList(PageRequest pageRequest) {
        PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
        List<PmsProductAttribute> list = productAttributeMapper.listInfo(pageRequest,
                pageRequest.getData().get("type") + "",
                pageRequest.getData().get("cid") + "");
        return CommonResult.success(new PageInfo<>(list));
    }

    public int create(PmsProductAttributeDto pmsProductAttributeParam) {
        PmsProductAttribute pmsProductAttribute = new PmsProductAttribute();
        BeanUtils.copyProperties(pmsProductAttributeParam, pmsProductAttribute);
        int count = productAttributeMapper.insert(pmsProductAttribute);
        //新增商品属性以后需要更新商品属性分类数量
        PmsProductAttributeCategory pmsProductAttributeCategory = productAttributeCategoryMapper.selectById(pmsProductAttribute.getProductAttributeCategoryId());
        if (null != pmsProductAttributeCategory) {
            if (pmsProductAttribute.getType() == 0) {
                pmsProductAttributeCategory.setAttributeCount(pmsProductAttributeCategory.getAttributeCount() + 1);
            } else if (pmsProductAttribute.getType() == 1) {
                pmsProductAttributeCategory.setParamCount(pmsProductAttributeCategory.getParamCount() + 1);
            }
            productAttributeCategoryMapper.updateById(pmsProductAttributeCategory);
        }
        return count;
    }


    public int update(Long id, PmsProductAttributeDto productAttributeParam) {
        PmsProductAttribute pmsProductAttribute = new PmsProductAttribute();
        pmsProductAttribute.setId(id);
        BeanUtils.copyProperties(productAttributeParam, pmsProductAttribute);
        return productAttributeMapper.updateById(pmsProductAttribute);
    }


    public PmsProductAttribute getItem(Long id) {
        return productAttributeMapper.selectById(id);
    }


    @Transactional
    public int delete(List<Long> ids) {
        //获取分类
        PmsProductAttribute pmsProductAttribute = productAttributeMapper.selectById(ids.get(0));
        Integer type = pmsProductAttribute.getType();
        PmsProductAttributeCategory pmsProductAttributeCategory = productAttributeCategoryMapper.selectById(pmsProductAttribute.getProductAttributeCategoryId());
        int count = productAttributeMapper.delete(new QueryWrapper<PmsProductAttribute>().in("id", ids));
        //删除完成后修改数量
        if (null != type) {
            if (type == 0) {
                if (pmsProductAttributeCategory.getAttributeCount() >= count) {
                    pmsProductAttributeCategory.setAttributeCount(pmsProductAttributeCategory.getAttributeCount() - count);
                } else {
                    pmsProductAttributeCategory.setAttributeCount(0);
                }
            } else if (type == 1) {
                if (pmsProductAttributeCategory.getParamCount() >= count) {
                    pmsProductAttributeCategory.setParamCount(pmsProductAttributeCategory.getParamCount() - count);
                } else {
                    pmsProductAttributeCategory.setParamCount(0);
                }
            }
            productAttributeCategoryMapper.updateById(pmsProductAttributeCategory);
        }
        return count;
    }

    public CommonResult getProductAttrInfo(Long productCategoryId) {
        return CommonResult.success(productAttributeMapper.getProductAttrInfo(productCategoryId));
    }
}
