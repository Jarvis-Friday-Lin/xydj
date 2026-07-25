package com.chensq.admin.mapper;

import com.chensq.admin.domain.TycUserCart;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface TycUserCartMapper extends BaseMapperPlus<TycUserCartMapper, TycUserCart, TycUserCart> {
    @Select("select * from tyc_user_cart where user_id = #{cart.userId} and store_id = #{cart.storeId}")
    @Result(column = "goods_id", property = "goodsId")
    @Result(column = "goods_id", property = "goods", one=@One( select = "com.chensq.admin.mapper.GoodsMapper.selectById"))
    @Result(column = "goods_sku_id", property = "goodsSkuId")
    @Result(column = "goods_sku_id", property = "tycGoodsSku", one=@One( select = "com.chensq.admin.mapper.TycGoodsSkuMapper.selectById"))
    List<TycUserCart> listCartAndGoodsAndSku(@Param("cart") TycUserCart tycUserCart);
}
