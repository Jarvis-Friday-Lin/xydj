package com.chensq.admin.service;

import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.bo.StoreBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 商户Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface IStoreService {

    /**
     * 查询商户
     */
    StoreVo queryById(Long id);

    /**
     * 查询商户列表
     */
    TableDataInfo<StoreVo> queryPageList(StoreBo bo, PageQuery pageQuery);
    TableDataInfo<StoreVo> queryPageListIgnore(StoreBo bo, PageQuery pageQuery,List<Long> categoryIds);
    TableDataInfo<StoreVo> queryPageListAndDept(StoreBo bo, PageQuery pageQuery);
    /**
     * 查询商户列表
     */
    List<StoreVo> queryList(StoreBo bo);

    List<StoreVo> queryListIgnore(StoreBo bo,List<Long> categoryIds);

    /**
     * 新增商户
     */
    Boolean insertByBo(StoreBo bo);

    /**
     * 修改商户
     */
    Boolean updateByBo(StoreBo bo);

    /**
     * 校验并批量删除商户信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
