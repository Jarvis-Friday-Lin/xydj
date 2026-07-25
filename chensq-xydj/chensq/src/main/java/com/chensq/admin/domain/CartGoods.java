package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 购物车对象 tyc_cart_goods
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@TableName(value = "tyc_cart_goods",autoResultMap = true)
public class CartGoods {

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 购物车id
     */
    private Long cartId;
    /**
     * 商品id
     */
    private Long goodsId;
    /**
     * 商品单价
     */
    private Long price;
    /**
     * 规格
     */
    @TableField(value = "product",typeHandler = JacksonTypeHandler.class)
    private GoodsProduct product;
    /**
     * 数量
     */
    private Long num;

}
