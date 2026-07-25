package com.chensq.admin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chensq.admin.domain.CartGoods;
import com.chensq.admin.domain.vo.CartGoodsVo;
import com.chensq.common.core.mapper.BaseMapperPlus;
import com.chensq.web.vo.CartQueryVo;

import java.util.List;

/**
 * 购物车Mapper接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface CartGoodsMapper extends BaseMapperPlus<CartGoodsMapper, CartGoods, CartGoodsVo> {

    List<CartQueryVo> selectCartList(Long cartId);
}
