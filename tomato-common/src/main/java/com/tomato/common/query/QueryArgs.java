package com.tomato.common.query;

import java.util.List;

/**
 * @program: tomato
 * @description:
 * @author: wujs
 * @create: 2021-12-07 15:14
 */
public class QueryArgs {

	private String query_key;
	private String op = "=";
	private List<Object> query_value;
	private String type;

	public QueryArgs() {
	}

	public QueryArgs(String query_key, String op, List<Object> query_value, String type) {
		this.query_key = query_key;
		this.op = op;
		this.query_value = query_value;
		this.type = type;
	}

	public String getQuery_key() {
		return query_key;
	}

	public void setQuery_key(String query_key) {
		this.query_key = query_key;
	}

	public String getOp() {
		return op;
	}

	public void setOp(String op) {
		this.op = op;
	}

	public List<Object> getQuery_value() {
		return query_value;
	}

	public void setQuery_value(List<Object> query_value) {
		this.query_value = query_value;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
}
