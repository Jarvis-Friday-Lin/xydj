package com.chensq.admin.service;

import com.chensq.admin.domain.TycStoreSettlement;
import com.chensq.admin.domain.vo.TycStoreSettlementVo;
import com.chensq.admin.domain.bo.TycStoreSettlementBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商家结算记录Service接口
 *
 * @author chensq
 * @date 2023-06-04
 */
public interface ITycStoreSettlementService {

    /**
     * 查询商家结算记录
     */
    TycStoreSettlementVo queryById(Long id);

    /**
     * 查询商家结算记录列表
     */
    TableDataInfo<TycStoreSettlementVo> queryPageList(TycStoreSettlementBo bo, PageQuery pageQuery);

    /**
     * 查询商家结算记录列表
     */
    List<TycStoreSettlementVo> queryList(TycStoreSettlementBo bo);

    /**
     * 新增商家结算记录
     */
    Boolean insertByBo(TycStoreSettlementBo bo);

    /**
     * 修改商家结算记录
     */
    Boolean updateByBo(TycStoreSettlementBo bo);

    /**
     * 校验并批量删除商家结算记录信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
