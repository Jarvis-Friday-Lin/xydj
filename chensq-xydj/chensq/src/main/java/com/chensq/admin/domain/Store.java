package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.co.FileList;
import com.chensq.admin.domain.co.StorePrint;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户对象 tyc_store
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tyc_store",autoResultMap = true)
public class Store extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 商户id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 分类id
     */
    private Long categoryId;

    private Long deptId;

    private Long communityId;
    /**
     * 商户名称
     */
    private String storeName;
    /**
     * 商户照片
     */
    private String storeImg;
    /**
     * 商户概述
     */
    private String storeDescription;
    /**
     * 商户电话
     */
    private String phone;
    /**
     * 备注
     */
    private String remark;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 地址名称
     */
    private String addressName;
    /**
     * 纬度
     */
    private BigDecimal latitude;
    /**
     * 经度
     */
    private BigDecimal lonitude;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<FileList> file;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<StorePrint> printData;
}

