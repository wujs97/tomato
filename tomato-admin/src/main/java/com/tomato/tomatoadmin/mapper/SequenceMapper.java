package com.tomato.tomatoadmin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface SequenceMapper {
	@Select("select nextval(#{seq_name})")
	BigDecimal getSeq(@Param("seq_name") String seqName);
}
