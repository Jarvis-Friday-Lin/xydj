package com.chensq.admin.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * 商品规格对象 tyc_goods_sku
 *
 * @author chensq
 * @date 2023-04-25
 */
@Data
@TableName( value = "tyc_goods_sku" ,autoResultMap = true)
public class TycGoodsSku{

    private static final long serialVersionUID=1L;

    /**
     * 记录ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 商品sku唯一标识 (由规格id组成)
     */
    private String goodsSkuId;
    /**
     * 商品ID
     */
    private Long goodsId;
    /**
     * 规格图片ID
     */
    private Long imageId;

    private String goodsImg;
    /**
     * 商品sku编码
     */
    private String goodsSkuNo;
    /**
     * 商品价格
     */
    private Long goodsPrice;
    /**
     * 当前库存数量
     */
    private Long stockNum;
    /**
     * SKU的规格属性(json格式)
     */
    @TableField(value = "goods_props",typeHandler = JacksonTypeHandler.class)
    private List<Map<String,String>> goodsProps;
    /**
     * 规格值ID集(json格式)
     */
    private String specValueIds;
    /**
     * 商城ID
     */
    private Long storeId;

    @TableField(exist = false)
    private BigDecimal goodsPriceFalse;

    public void setGoodsPrice(Long goodsPrice) {
        this.goodsPrice = goodsPrice;
        this.goodsPriceFalse = new BigDecimal(goodsPrice).divide(new BigDecimal(100),2,2);//小数点2位
    }
}
