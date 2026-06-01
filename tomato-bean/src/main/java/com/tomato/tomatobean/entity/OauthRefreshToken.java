package com.tomato.tomatobean.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;
import java.sql.Blob;

import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 *
 * </p>
 *
 * @author wujs
 * @since 2022-01-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("oauth_refresh_token")
public class OauthRefreshToken {

    private static final long serialVersionUID = 1L;

    @TableField("create_time")
    private Date createTime;

    @TableField("token_id")
    private String tokenId;

    @TableField(value = "token", typeHandler = org.apache.ibatis.type.BlobTypeHandler.class)
    private byte[] token;

    @TableField(value = "authentication", typeHandler = org.apache.ibatis.type.BlobTypeHandler.class)
    private byte[] authentication;


}
