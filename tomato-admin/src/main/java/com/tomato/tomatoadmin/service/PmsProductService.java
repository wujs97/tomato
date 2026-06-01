package com.tomato.tomatoadmin.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.query.PageRequest;
import com.tomato.common.utils.DateUtil;
import com.tomato.common.utils.DingMsgUtil;
import com.tomato.common.utils.UserInfo;
import com.tomato.tomatoadmin.mapper.*;
import com.tomato.tomatobean.entity.*;
import com.tomato.tomatobean.entity.dto.PmsProductDto;
import com.tomato.tomatobean.entity.dto.SysDataDto;
import com.tomato.tomatobean.entity.vo.PmsProductVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wujs
 * @description:商品管理Service
 * @date 2022/1/6 21:43
 */


@Service
public class PmsProductService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PmsProductService.class);
	@Autowired
	private PmsProductMapper productMapper;
	@Autowired
	private PmsMemberPriceMapper memberPriceMapper;

	@Autowired
	private PmsProductLadderMapper productLadderMapper;

	@Autowired
	private PmsProductFullReductionMapper productFullReductionMapper;

	@Autowired
	private PmsSkuStockMapper skuStockMapper;

	@Autowired
	private PmsProductAttributeValueMapper productAttributeValueMapper;
	@Autowired
	private CmsSubjectProductRelationMapper subjectProductRelationMapper;

	@Autowired
	private CmsPrefrenceAreaProductRelationMapper prefrenceAreaProductRelationMapper;

	@Autowired
	private PmsProductVertifyRecordMapper pmsProductVertifyRecordMapper;

	@Autowired
	private PmsProductCategoryMapper pmsProductCategoryMapper;

	@Autowired
	private KafkaTemplate<String, PmsProductDto> kafkaTemplateProduct;

	@Autowired
	private DingMsgUtil dingMsgUtil;

	//新增商品放入kafka消息队列，异步添加
	@Async
	public void add(PmsProductDto productParam) {
		//加入消息队列
		kafkaTemplateProduct.send("productCreateTopic", productParam);

		dingMsgUtil.sendMsg("商品：" + productParam.getName() + "加入kafka消息队列成功，等待消费。操作人："
				+ UserInfo.loginUser().getReal_name() + " 加入队列时间：" + DateUtil.toStr("yyyy-MM-dd HH:mm:ss", new Date()));
	}

	//监听消息队列，进行添加
	@KafkaListener(topics = {"productCreateTopic"})
	@Transactional
	public void create(PmsProductDto productParam) {
		//创建商品
		PmsProduct product = productParam;
		product.setId(null);
		productMapper.insert(product);
		//根据促销类型设置价格：会员价格、阶梯价格、满减价格
		Long productId = product.getId();
		//会员价格
		relateAndInsertList(memberPriceMapper, productParam.getMemberPriceList(), productId);
		//阶梯价格
		relateAndInsertList(productLadderMapper, productParam.getProductLadderList(), productId);
		//满减价格
		relateAndInsertList(productFullReductionMapper, productParam.getProductFullReductionList(), productId);
		//处理sku的编码
		handleSkuStockCode(productParam.getSkuStockList(), productId);
		//添加sku库存信息
		relateAndInsertList(skuStockMapper, productParam.getSkuStockList(), productId);
		//添加商品参数,添加自定义商品规格
		relateAndInsertList(productAttributeValueMapper, productParam.getProductAttributeValueList(), productId);
		//关联专题
		relateAndInsertList(subjectProductRelationMapper, productParam.getSubjectProductRelationList(), productId);
		//关联优选
		relateAndInsertList(prefrenceAreaProductRelationMapper, productParam.getPrefrenceAreaProductRelationList(), productId);
		dingMsgUtil.sendMsg("商品：" + productParam.getName() + " id=" + productParam.getId() + " 消费完成，新增商品成功！" + " 消费时间：" + DateUtil.toStr("yyyy-MM-dd HH:mm:ss", new Date()));

	}

	@Transactional
	public int create1(PmsProductDto productParam) {
		int count;
		count = 1;
		return count;
	}

	private void handleSkuStockCode(List<PmsSkuStock> skuStockList, Long productId) {
		if (CollectionUtils.isEmpty(skuStockList)) return;
		for (int i = 0; i < skuStockList.size(); i++) {
			PmsSkuStock skuStock = skuStockList.get(i);
			if (StringUtils.isEmpty(skuStock.getSkuCode())) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				StringBuilder sb = new StringBuilder();
				//日期
				sb.append(sdf.format(new Date()));
				//四位商品id
				sb.append(String.format("%04d", productId));
				//三位索引id
				sb.append(String.format("%03d", i + 1));
				skuStock.setSkuCode(sb.toString());
			}
		}
	}


	public PmsProductVo getUpdateInfo(Long id) {
		PmsProductVo pmsProductVo = new PmsProductVo();
		//产品基本信息
		PmsProduct pmsProduct = productMapper.selectById(id);
		if (null == pmsProduct) {
			return pmsProductVo;
		}
		BeanUtils.copyProperties(pmsProduct, pmsProductVo);

		//获取商品分类上级id
		PmsProductCategory category = pmsProductCategoryMapper.selectById(pmsProduct.getProductCategoryId());
		pmsProductVo.setCateParentId(category.getParentId());

		//产品阶梯价格信息
		List<PmsProductLadder> productLadders = productLadderMapper.selectList(
				new QueryWrapper<PmsProductLadder>()
						.eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setProductLadderList(productLadders);

		//产品满减信息
		List<PmsProductFullReduction> fullReductionList = productFullReductionMapper.selectList(
				new QueryWrapper<PmsProductFullReduction>()
						.eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setProductFullReductionList(fullReductionList);

		//商品会员价格信息
		List<PmsMemberPrice> memberPrices = memberPriceMapper.selectList(
				new QueryWrapper<PmsMemberPrice>().eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setMemberPriceList(memberPrices);

		//sku的库存信息
		List<PmsSkuStock> pmsSkuStocks = skuStockMapper.selectList(
				new QueryWrapper<PmsSkuStock>()
						.eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setSkuStockList(pmsSkuStocks);

		List<PmsProductAttributeValue> attributeValueList = productAttributeValueMapper.selectList(
				new QueryWrapper<PmsProductAttributeValue>().eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setProductAttributeValueList(attributeValueList);

		//专题和商品关系
		List<CmsSubjectProductRelation> subjectProductRelations = subjectProductRelationMapper.selectList(
				new QueryWrapper<CmsSubjectProductRelation>()
						.eq("product_id", pmsProduct.getId())
		);
		pmsProductVo.setSubjectProductRelationList(subjectProductRelations);

		//优选专区和商品的关系
		pmsProductVo.setPrefrenceAreaProductRelationList(
				prefrenceAreaProductRelationMapper.selectList(
						new QueryWrapper<CmsPrefrenceAreaProductRelation>()
								.eq("product_id", pmsProduct.getId()))
		);

		return pmsProductVo;
	}


	@Transactional
	public int update(Long id, PmsProductDto productParam) {
		int count;
		//更新商品信息
		PmsProduct product = productParam;
		product.setId(id);
		productMapper.updateById(product);
		//会员价格
		memberPriceMapper.delete(new QueryWrapper<PmsMemberPrice>().eq("product_id", id));
		relateAndInsertList(memberPriceMapper, productParam.getMemberPriceList(), id);
		//阶梯价格
		productLadderMapper.delete(new QueryWrapper<PmsProductLadder>().eq("product_id", id));
		relateAndInsertList(productLadderMapper, productParam.getProductLadderList(), id);
		//满减价格
		productFullReductionMapper.delete(new QueryWrapper<PmsProductFullReduction>().eq("product_id", id));
		relateAndInsertList(productFullReductionMapper, productParam.getProductFullReductionList(), id);
		//修改sku库存信息
		handleUpdateSkuStockList(id, productParam);
		//修改商品参数,添加自定义商品规格
		productAttributeValueMapper.delete(new QueryWrapper<PmsProductAttributeValue>().eq("product_id", id));
		relateAndInsertList(productAttributeValueMapper, productParam.getProductAttributeValueList(), id);
		//关联专题
		subjectProductRelationMapper.delete(new QueryWrapper<CmsSubjectProductRelation>().eq("product_id", id));
		relateAndInsertList(subjectProductRelationMapper, productParam.getSubjectProductRelationList(), id);
		//关联优选
		prefrenceAreaProductRelationMapper.delete(new QueryWrapper<CmsPrefrenceAreaProductRelation>().eq("product_id", id));
		relateAndInsertList(prefrenceAreaProductRelationMapper, productParam.getPrefrenceAreaProductRelationList(), id);
		count = 1;
		return count;
	}

	private void handleUpdateSkuStockList(Long id, PmsProductDto productParam) {
		//当前的sku信息
		List<PmsSkuStock> currSkuList = productParam.getSkuStockList();
		//当前没有sku直接删除
		if (CollUtil.isEmpty(currSkuList)) {
			skuStockMapper.delete(new QueryWrapper<PmsSkuStock>().eq("product_id", id));
			return;
		}
		//获取初始sku信息
		List<PmsSkuStock> oriStuList = skuStockMapper.selectList(new QueryWrapper<PmsSkuStock>().eq("product_id", id));
		//获取新增sku信息
		List<PmsSkuStock> insertSkuList = currSkuList.stream().filter(item -> item.getId() == null).collect(Collectors.toList());
		//获取需要更新的sku信息
		List<PmsSkuStock> updateSkuList = currSkuList.stream().filter(item -> item.getId() != null).collect(Collectors.toList());
		List<Long> updateSkuIds = updateSkuList.stream().map(PmsSkuStock::getId).collect(Collectors.toList());
		//获取需要删除的sku信息
		List<PmsSkuStock> removeSkuList = oriStuList.stream().filter(item -> !updateSkuIds.contains(item.getId())).collect(Collectors.toList());
		handleSkuStockCode(insertSkuList, id);
		handleSkuStockCode(updateSkuList, id);
		//新增sku
		if (CollUtil.isNotEmpty(insertSkuList)) {
			relateAndInsertList(skuStockMapper, insertSkuList, id);
		}
		//删除sku
		if (CollUtil.isNotEmpty(removeSkuList)) {
			List<Long> removeSkuIds = removeSkuList.stream().map(PmsSkuStock::getId).collect(Collectors.toList());
			skuStockMapper.delete(new QueryWrapper<PmsSkuStock>().in("id", removeSkuIds));
		}
		//修改sku
		if (CollUtil.isNotEmpty(updateSkuList)) {
			for (PmsSkuStock pmsSkuStock : updateSkuList) {
				skuStockMapper.updateById(pmsSkuStock);
			}
		}

	}


	/**
	 * @param pageRequest
	 * @return java.util.List<com.tomato.tomatobean.entity.PmsProduct>
	 * @description:分页条件查询
	 * @author wujs
	 * @date 2022/1/8 10:52
	 */
	public CommonResult listInfo(PageRequest pageRequest) {
		PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
		List<PmsProduct> list = productMapper.listInfo(pageRequest);
		return CommonResult.success(new PageInfo<>(list));
	}


	public int updateVerifyStatus(List<Long> ids, Integer verifyStatus, String detail) {
		PmsProduct product = new PmsProduct();
		product.setVerifyStatus(verifyStatus);
		int count = productMapper.update(product, new QueryWrapper<PmsProduct>().in("id", ids));
		//修改完审核状态后插入审核记录
		for (Long id : ids) {
			PmsProductVertifyRecord record = new PmsProductVertifyRecord();
			record.setProductId(id);
			record.setCreateTime(new Date());
			record.setDetail(detail);
			record.setStatus(verifyStatus);
			record.setVertifyMan("test");
			pmsProductVertifyRecordMapper.insert(record);
		}

		return count;
	}


	public int updatePublishStatus(List<Long> ids, Integer publishStatus) {
		PmsProduct record = new PmsProduct();
		record.setPublishStatus(publishStatus);
		return productMapper.update(record, new QueryWrapper<PmsProduct>().in("id", ids));
	}


	public int updateRecommendStatus(List<Long> ids, Integer recommendStatus) {
		PmsProduct record = new PmsProduct();
		record.setRecommandStatus(recommendStatus);
		return productMapper.update(record, new QueryWrapper<PmsProduct>().in("id", ids));
	}


	public int updateNewStatus(List<Long> ids, Integer newStatus) {
		PmsProduct record = new PmsProduct();
		record.setNewStatus(newStatus);
		return productMapper.update(record, new QueryWrapper<PmsProduct>().in("id", ids));

	}


	public int updateDeleteStatus(List<Long> ids, Integer deleteStatus) {
		return productMapper.delete(new QueryWrapper<PmsProduct>().in("id", ids));
	}


	/**
	 * @param dao
	 * @param dataList
	 * @param productId
	 * @return void
	 * @description: 建立和插入关系表操作
	 * @author wujs
	 * @date 2022/1/6 21:46
	 */
	private void relateAndInsertList(Object dao, List dataList, Long productId) {
		try {
			if (CollectionUtils.isEmpty(dataList)) return;
			for (Object item : dataList) {
				Method setId = item.getClass().getMethod("setId", Long.class);
				setId.invoke(item, (Long) null);
				Method setProductId = item.getClass().getMethod("setProductId", Long.class);
				setProductId.invoke(item, productId);
			}
			Method insertList = dao.getClass().getMethod("insertList", List.class);
			insertList.invoke(dao, dataList);
		} catch (Exception e) {
			LOGGER.warn("创建产品出错:{}", e.getMessage());
			throw new RuntimeException(e.getMessage());
		}
	}

}
