package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.co.SkuAndSpec;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;


/**
 * 商品对象 tyc_goods
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tyc_goods",autoResultMap = true)
public class Goods extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 商品id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 分类id
     */
    private Long cId;
    /**
     * 店铺id
     */
    private Long sId;
    /**
     * 商品名称
     */
    private String name;
    /**
     * 图片id
     */
    private Long imgId;
    /**
     * 商品图片
     */
    private String goodsImg;
    /**
     * 价格
     */
    private Long price;
    /**
     * 商品概述
     */
    private String goodsDescription;
    /**
     * 是否多规格
     */
    private String isProduct;
    /**
     * 商品买点
     */
    private String sellingPoint;
    /**
     * 库存总量(包含所有sku)
     */
    private Long stockTotal;
    /**
     * 排序
     */
    private Long sort;
    /**
     * 商品详情
     */
    private String content;
    /**
     * 状态
     */
    private String goodsStatus;

    /**
     * 规格-json字符串
     */
    @TableField(value = "product",typeHandler = JacksonTypeHandler.class)
    private List<GoodsProduct> product;

    @TableLogic
    private String isDelete;

}
