package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.GoodsProduct;
import com.chensq.admin.domain.co.SkuAndSpec;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


/**
 * 商品视图对象 tyc_goods
 *
 * @author chensq
 * @date 2023-04-25
 */
@Data
@ExcelIgnoreUnannotated
public class GoodsVo {

    private static final long serialVersionUID = 1L;

    /**
     * 商品id
     */
    @ExcelProperty(value = "商品id")
    private Long id;

    /**
     * 分类id
     */
    @ExcelProperty(value = "分类id")
    private Long cId;

    /**
     * 店铺id
     */
    @ExcelProperty(value = "店铺id")
    private Long sId;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String name;

    /**
     * 图片id
     */
    @ExcelProperty(value = "图片id")
    private Long imgId;

    /**
     * 商品图片
     */
    @ExcelProperty(value = "商品图片")
    private String goodsImg;

    /**
     * 价格
     */
    @ExcelProperty(value = "价格")
    private Long price;

    /**
     * 商品概述
     */
    @ExcelProperty(value = "商品概述")
    private String goodsDescription;

    /**
     * 是否多规格
     */
    @ExcelProperty(value = "是否多规格")
    private String isProduct;

    /**
     * 商品买点
     */
    @ExcelProperty(value = "商品买点")
    private String sellingPoint;

    /**
     * 库存总量(包含所有sku)
     */
    @ExcelProperty(value = "库存总量(包含所有sku)")
    private Long stockTotal;

    /**
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Long sort;

    /**
     * 商品详情
     */
    @ExcelProperty(value = "商品详情")
    private String content;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String goodsStatus;

    /**
     * 规格-json字符串
     */
    @ExcelProperty(value = "规格-json字符串")
    private List<GoodsProduct> product;

    /**
     * 用于接受前端小数价格
     */
    private BigDecimal priceFalse;

    /**
     * 规格和sku
     */
    private SkuAndSpec skuAndSpec;

    public void setPrice(Long price) {
        this.price = price;
        this.priceFalse = new BigDecimal(price).divide(new BigDecimal(100),2,2);//小数点2位
    }
}
