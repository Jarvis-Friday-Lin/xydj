package com.chensq.admin.service;

import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.domain.bo.GoodsBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商品Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface IGoodsService {

    /**
     * 查询商品
     */
    GoodsVo queryById(Long id);

    /**
     * 查询商品列表
     */
    TableDataInfo<GoodsVo> queryPageList(GoodsBo bo, PageQuery pageQuery);

    /**
     * 查询商品列表
     */
    List<GoodsVo> queryList(GoodsBo bo);

    /**
     * 新增商品
     */
    Boolean insertByBo(GoodsBo bo);

    /**
     * 修改商品
     */
    Boolean updateByBo(GoodsBo bo);

    /**
     * 校验并批量删除商品信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 新增商品 带规格和sku
     */
    Boolean insertOrUpdateGoodsByBo(GoodsBo bo);

    GoodsVo queryGoodsById(Long id);
}
