package com.chensq.admin.domain.bo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.chensq.admin.domain.co.SkuAndSpec;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;


/**
 * 商品业务对象 tyc_goods
 *
 * @author chensq
 * @date 2023-04-20
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class GoodsBo extends BaseEntity {

    /**
     * 商品id
     */
    @NotNull(message = "商品id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 分类id
     */
    @NotNull(message = "分类id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long cId;

    /**
     * 店铺id
     */
    @NotNull(message = "店铺id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long sId;

    private Long price;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 商品图片
     */
//    @NotBlank(message = "商品图片不能为空", groups = { AddGroup.class, EditGroup.class })
    private String goodsImg;

    /**
     * 图片id
     */
    private Long imgId;

    /**
     * 商品概述
     */
//    @NotBlank(message = "商品概述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String goodsDescription;

    /**
     * 规格-json字符串
     */
//    @NotBlank(message = "规格-json字符串不能为空", groups = { AddGroup.class, EditGroup.class })
    private String product;

    /**
     * 是否多规格
     */
    @NotBlank(message = "规格类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String isProduct;

    /**
     * 买点
     */
//    @NotBlank(message = "买点不能为空", groups = { AddGroup.class, EditGroup.class })
    private String sellingPoint;

    /**
     * 状态
     */
    @NotBlank(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String goodsStatus;

    /**
     * 商品总库存
     */
    private Long stockTotal;

    /**
     * 排序
     */
    private Long sort;

    /**
     * 内容详情
     */
    private String content;

    /**
     * 用于接受前端小数价格
     */
    private BigDecimal priceFalse;

    /**
     * 规格和sku
     */
    private SkuAndSpec skuAndSpec;

}
