package com.chensq.web.vo;

import com.chensq.admin.domain.GoodsProduct;
import com.chensq.admin.domain.vo.GoodsVo;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 购物车带商品列表 vo
 *
 * @author chensq
 * @date 2023-04-21
 */
@Data
public class CartQueryVo {
    private Long goodsId;
    @NotNull(message = "商店id不能为空")
    private Long storeId;
    private Long num;
    @NotNull
    private GoodsProduct product;

    //返回前端需要
    private GoodsVo goodsVo;
    private Long price;
}
