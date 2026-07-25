package com.chensq.admin.service;

import com.chensq.admin.domain.RecycleSort;
import com.chensq.admin.domain.vo.RecycleSortVo;
import com.chensq.admin.domain.bo.RecycleSortBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 回收分类Service接口
 *
 * @author zzx
 * @date 2023-04-19
 */
public interface IRecycleSortService {

    /**
     * 查询回收分类
     */
    RecycleSortVo queryById(Long id);

    /**
     * 查询回收分类列表
     */
    TableDataInfo<RecycleSortVo> queryPageList(RecycleSortBo bo, PageQuery pageQuery);

    /**
     * 查询回收分类列表
     */
    List<RecycleSortVo> queryList(RecycleSortBo bo);

    /**
     * 新增回收分类
     */
    Boolean insertByBo(RecycleSortBo bo);

    /**
     * 修改回收分类
     */
    Boolean updateByBo(RecycleSortBo bo);

    /**
     * 校验并批量删除回收分类信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
