package com.chensq.admin.service;

import com.chensq.admin.domain.TycStoreOperate;
import com.chensq.admin.domain.vo.TycStoreOperateVo;
import com.chensq.admin.domain.bo.TycStoreOperateBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商户运营Service接口
 *
 * @author chensq
 * @date 2023-06-04
 */
public interface ITycStoreOperateService {

    /**
     * 查询商户运营
     */
    TycStoreOperateVo queryById(Long id);

    /**
     * 查询商户运营列表
     */
    TableDataInfo<TycStoreOperateVo> queryPageList(TycStoreOperateBo bo, PageQuery pageQuery);
    TableDataInfo<TycStoreOperateVo> queryPageListAndMatch(TycStoreOperateBo bo, PageQuery pageQuery);


    /**
     * 查询商户运营列表
     */
    List<TycStoreOperateVo> queryList(TycStoreOperateBo bo);

    /**
     * 新增商户运营
     */
    Boolean insertByBo(TycStoreOperateBo bo);

    /**
     * 修改商户运营
     */
    Boolean updateByBo(TycStoreOperateBo bo);

    /**
     * 校验并批量删除商户运营信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<TycStoreOperateVo> queryByStoreId(Long id);
}
