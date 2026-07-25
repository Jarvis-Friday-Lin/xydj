package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.GoodsProduct;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 购物车视图对象 tyc_cart_goods
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class CartGoodsVo {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 购物车id
     */
    @ExcelProperty(value = "购物车id")
    private Long cartId;

    /**
     * 商品id
     */
    @ExcelProperty(value = "商品id")
    private Long goodsId;

    /**
     * 商品单价
     */
    @ExcelProperty(value = "商品单价")
    private Long price;

    /**
     * 规格
     */
    @ExcelProperty(value = "规格")
    private GoodsProduct product;

    /**
     * 数量
     */
    @ExcelProperty(value = "数量")
    private Long num;


}
