package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 用户购物车对象 tyc_user_cart
 *
 * @author chensq
 * @date 2023-04-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_user_cart")
public class TycUserCart extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 商品ID
     */
    private Long goodsId;
    /**
     * 商品sku唯一标识
     */
    private Long goodsSkuId;
    /**
     * 商品数量
     */
    private Long goodsNum;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 是否删除
     */
    private String isDelete;
    /**
     * 商城ID
     */
    private Long storeId;

    @TableField(exist = false)
    private Goods goods;

    @TableField(exist = false)
    private TycGoodsSku tycGoodsSku;
}
