package com.tomato.common.query;

import java.util.List;

/**
 * @program: tomato
 * @description:
 * @author: wujs
 * @create: 2021-12-07 15:10
 */
public class QueryRequest {
	private String logic_op = "and";
	private List<QueryArgs> query_list;

	public QueryRequest() {
	}

	public QueryRequest(String logic_op, List<QueryArgs> query_list) {
		this.logic_op = logic_op;
		this.query_list = query_list;
	}

	public String getLogic_op() {
		return logic_op;
	}

	public void setLogic_op(String logic_op) {
		this.logic_op = logic_op;
	}

	public List<QueryArgs> getQuery_list() {
		return query_list;
	}

	public void setQuery_list(List<QueryArgs> query_list) {
		this.query_list = query_list;
	}
}
