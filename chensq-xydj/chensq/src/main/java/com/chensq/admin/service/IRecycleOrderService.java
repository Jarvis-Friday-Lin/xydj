package com.chensq.admin.service;

import com.chensq.admin.domain.RecycleOrder;
import com.chensq.admin.domain.vo.RecycleOrderVo;
import com.chensq.admin.domain.vo.RecycleOrderWxVo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 回收下单Service接口
 *
 * @author zzx
 * @date 2023-04-19
 */
public interface IRecycleOrderService {

    /**
     * 查询回收下单
     */
    RecycleOrderVo queryById(Long id);

    /**
     * 查询回收下单列表
     */
    TableDataInfo<RecycleOrderVo> queryPageList(RecycleOrder bo, PageQuery pageQuery);
    TableDataInfo<RecycleOrderVo> wxPageList(RecycleOrder bo, PageQuery pageQuery);
    TableDataInfo<RecycleOrderWxVo> wxPageListByDeptId(RecycleOrder bo, Long deptId, PageQuery pageQuery);
    /**
     * 查询回收下单列表
     */
    List<RecycleOrderVo> queryList(RecycleOrder bo);

    /**
     * 新增回收下单
     */
    Boolean insertByBo(RecycleOrder bo);
    Boolean wxCreateOrder(RecycleOrder bo);

    /**
     * 修改回收下单
     */
    Boolean updateByBo(RecycleOrder bo);

    /**
     * 校验并批量删除回收下单信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    boolean overOrder(Long id);
}
