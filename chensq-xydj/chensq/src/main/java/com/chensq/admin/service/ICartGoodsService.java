package com.chensq.admin.service;

import com.chensq.admin.domain.vo.CartGoodsVo;
import com.chensq.admin.domain.bo.CartGoodsBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.web.vo.CartQueryVo;

import java.util.Collection;
import java.util.List;

/**
 * 购物车Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface ICartGoodsService {

    /**
     * 查询购物车
     */
    CartGoodsVo queryById(Long id);

    /**
     * 查询购物车列表
     */
    TableDataInfo<CartGoodsVo> queryPageList(CartGoodsBo bo, PageQuery pageQuery);

    /**
     * 查询购物车列表
     */
    List<CartGoodsVo> queryList(CartGoodsBo bo);

    /**
     * 新增购物车
     */
    Boolean insertByBo(CartGoodsBo bo);

    /**
     * 修改购物车
     */
    Boolean updateByBo(CartGoodsBo bo);

    /**
     * 校验并批量删除购物车信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<CartQueryVo>  listCartGoods(CartGoodsBo cartGoodsBo);

    Boolean insertOrUpdate(CartGoodsBo cartGoodsBo);
}
