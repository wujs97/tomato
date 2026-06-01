package com.tomato.tomatoadmin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.tomatoadmin.mapper.PmsBrandMapper;
import com.tomato.tomatoadmin.mapper.PmsProductMapper;
import com.tomato.tomatoadmin.mapper.SysInterfaceCategoryRelationMapper;
import com.tomato.tomatobean.entity.PmsBrand;
import com.tomato.tomatobean.entity.PmsProduct;
import com.tomato.tomatobean.entity.SysInterface;
import com.tomato.tomatobean.entity.SysInterfaceCategoryRelation;
import com.tomato.tomatobean.entity.dto.PmsBrandDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/***
 * @Description: 商品品牌管理
 * @Author: wujs
 * @Date: 2022-1-5 16:14
 */

@Service
public class PmsBrandService extends ServiceImpl<PmsBrandMapper, PmsBrand> {
	@Autowired
	private PmsBrandMapper brandMapper;
	@Autowired
	private PmsProductMapper productMapper;


	/***
	 * @Description: 全部品牌
	 * @Author: wujs
	 * @Date: 2022-1-5 17:21
	 */
	public List<PmsBrand> listAllBrand() {
		return brandMapper.selectList(new QueryWrapper<PmsBrand>());
	}


	/***
	 * @Description: 新增一个品牌
	 * @Author: wujs
	 * @Date: 2022-1-5 17:17
	 */
	public int createBrand(PmsBrandDto PmsBrandDto) {
		PmsBrand pmsBrand = new PmsBrand();
		BeanUtils.copyProperties(PmsBrandDto, pmsBrand);
		//如果创建时首字母为空，取名称的第一个为首字母
		if (StringUtils.isEmpty(pmsBrand.getFirstLetter())) {
			pmsBrand.setFirstLetter(pmsBrand.getName().substring(0, 1));
		}
		return brandMapper.insert(pmsBrand);
	}


	/***
	 * @Description: 修改品牌
	 * @Author: wujs
	 * @Date: 2022-1-5 17:21
	 */
	public int updateBrand(Long id, PmsBrandDto PmsBrandDto) {
		PmsBrand pmsBrand = new PmsBrand();
		BeanUtils.copyProperties(PmsBrandDto, pmsBrand);
		pmsBrand.setId(id);
		//如果创建时首字母为空，取名称的第一个为首字母
		if (StringUtils.isEmpty(pmsBrand.getFirstLetter())) {
			pmsBrand.setFirstLetter(pmsBrand.getName().substring(0, 1));
		}
		//更新品牌时要更新商品中的品牌名称
		PmsProduct product = new PmsProduct();
		product.setBrandName(pmsBrand.getName());
		productMapper.update(product, new QueryWrapper<PmsProduct>().eq("brand_id", id));
		return brandMapper.updateById(pmsBrand);
	}

	public int deleteBrand(Long id) {
		return brandMapper.deleteById(id);
	}


	/***
	 * @Description: 批量删除
	 * @Author: wujs
	 * @Date: 2022-1-5 17:22
	 */
	public int deleteBrand(List<Long> ids) {
		return brandMapper.delete(new QueryWrapper<PmsBrand>().in("id", ids));
	}


	/***
	 * @Description: 分页查询
	 * @Author: wujs
	 * @Date: 2022-1-5 17:22
	 */
	public CommonResult listInfo(PageRequest pageRequest) {
		PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
		List<PmsBrand> list = brandMapper.listInfo(pageRequest);

		return CommonResult.success(new PageInfo<>(list));
	}


	/***
	 * @Description: 根据id获取品牌
	 * @Author: wujs
	 * @Date: 2022-1-5 17:23
	 */
	public PmsBrand getBrand(Long id) {
		return brandMapper.selectById(id);
	}


	/***
	 * @Description: 批量更新显示状态
	 * @Author: wujs
	 * @Date: 2022-1-5 17:23
	 */
	public int updateShowStatus(List<Long> ids, Integer showStatus) {
		PmsBrand pmsBrand = new PmsBrand();
		pmsBrand.setShowStatus(showStatus);
		return brandMapper.update(pmsBrand, new QueryWrapper<PmsBrand>().in("id", ids));
	}


	/***
	 * @Description:
	 * @Author: wujs
	 * @Date: 2022-1-5 17:25
	 */
	public int updateFactoryStatus(List<Long> ids, Integer factoryStatus) {
		PmsBrand pmsBrand = new PmsBrand();
		pmsBrand.setFactoryStatus(factoryStatus);
		return brandMapper.update(pmsBrand, new QueryWrapper<PmsBrand>().in("id", ids));
	}
}
