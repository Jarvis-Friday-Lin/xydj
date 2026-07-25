package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;


/**
 * 订单商品记录对象 tyc_order_goods
 *
 * @author chensq
 * @date 2023-04-28
 */
@Data
@TableName(value = "tyc_order_goods",autoResultMap = true)
public class TycOrderGoods {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "order_goods_id")
    private Long orderGoodsId;
    /**
     * 商品ID
     */
    private Long goodsId;
    /**
     * 订单ID
     */
    private Long orderId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 商城ID
     */
    private Long storeId;
    /**
     * 商品sku ID
     */
    private Long goodsSkuId;
    /**
     * 商品封面图ID
     */
    private Long imageId;

    private String imgUrl;
    /**
     * 商品名称
     */
    private String goodsName;
    /**
     * 规格类型(0单规格 1多规格)
     */
    @TableField(value = "spec_type")
    private String isProduct;
    /**
     * SKU的规格属性(json格式)
     */

    @TableField(value = "goods_props",typeHandler = JacksonTypeHandler.class)
    private List<Map<String,String>> goodsProps;
    /**
     * 商品价格(单价)
     */
    private Long goodsPrice;
    /**
     * 购买数量
     */
    private Long totalNum;
    /**
     * 商品总价(数量×单价)
     */
    private Long totalPrice;

}
