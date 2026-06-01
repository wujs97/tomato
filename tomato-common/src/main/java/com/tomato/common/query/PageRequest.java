package com.tomato.common.query;

import cn.hutool.core.collection.CollectionUtil;
import com.tomato.common.utils.DateUtil;
import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @program: tomato
 * @description: 分页查询数据类
 * @author: wujs
 * @create: 2021-11-15 16:30
 */

public class PageRequest {
	private Integer page;
	private Integer limit;
	private Map data;
	private QueryRequest queryRequest;

	public PageRequest() {
	}

	public PageRequest(Integer page, Integer limit, Map data, QueryRequest queryRequest) {
		this.page = page;
		this.limit = limit;
		this.data = data;
		this.queryRequest = queryRequest;
	}

	public Integer getPage() {
		return page;
	}

	public void setPage(Integer page) {
		this.page = page;
	}

	public Integer getLimit() {
		return limit;
	}

	public void setLimit(Integer limit) {
		this.limit = limit;
	}

	public Map getData() {
		return data;
	}

	public void setData(Map data) {
		this.data = data;
	}

	public QueryRequest getQueryRequest() {
		return queryRequest;
	}

	public void setQueryRequest(QueryRequest queryRequest) {
		this.queryRequest = queryRequest;
	}

	private List<Object> getParamsArray() {
		if (queryRequest == null) return new ArrayList<>();
		List<QueryArgs> query_list = queryRequest.getQuery_list();
		ArrayList<Object> list = new ArrayList<>();
		for (QueryArgs queryArgs : query_list) {
			if (CollectionUtil.isNotEmpty(queryArgs.getQuery_value())) {
				list.add(queryArgs);
			}
		}
		return list;
	}

	private Boolean hasQuery() {
		if (this.getQueryRequest() == null) {
			return false;
		}

		if (CollectionUtil.isEmpty(this.getQueryRequest().getQuery_list())) {
			return false;
		}

		List<QueryArgs> filterList = this.getQueryRequest().getQuery_list().stream()
				.filter(it -> StringUtils.isNotBlank(it.getQuery_key()) && CollectionUtil.isNotEmpty(it.getQuery_value()))
				.collect(Collectors.toList());
		for (QueryArgs queryArgs : filterList) {
			if ("daterange".equals(queryArgs.getType()) || "datetimerange".equals(queryArgs.getType()) || "monthrange".equals(queryArgs.getType())) {
				queryArgs.setOp("between");
			} else if (CollectionUtil.isNotEmpty(queryArgs.getQuery_value()) && "range".equals(queryArgs.getOp())) {
				queryArgs.setOp("in");
			}
			if ("date".equals(queryArgs.getType()) || "daterange".equals(queryArgs.getType())) {
				queryArgs.setQuery_value(
						queryArgs.getQuery_value().stream()
								.filter(Objects::nonNull)
								.map(it -> DateUtil.toDate("yyyy-MM-dd", it.toString()))
								.collect(Collectors.toList())
				);
			}
			if ("datetime".equals(queryArgs.getType()) || "datetimerange".equals(queryArgs.getType())) {
				queryArgs.setQuery_value(
						queryArgs.getQuery_value().stream()
								.filter(Objects::nonNull)
								.map(it -> DateUtil.toDate("yyyy-MM-dd HH:mm:ss", it.toString()))
								.collect(Collectors.toList())
				);
			}
			if ("number".equals(queryArgs.getType())) {
				queryArgs.setQuery_value(
						queryArgs.getQuery_value().stream()
								.filter(Objects::nonNull)
								.map(it -> new BigDecimal(it.toString()))
								.collect(Collectors.toList())
				);
			}
		}
		this.queryRequest.setQuery_list(filterList);
		return CollectionUtil.isNotEmpty(filterList);
	}
}
