package com.chensq.admin.service;

import com.chensq.admin.domain.TycAdvert;
import com.chensq.admin.domain.vo.TycAdvertVo;
import com.chensq.admin.domain.bo.TycAdvertBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 广告Service接口
 *
 * @author chensq
 * @date 2023-05-30
 */
public interface ITycAdvertService {

    /**
     * 查询广告
     */
    TycAdvertVo queryById(Long id);

    /**
     * 查询广告列表
     */
    TableDataInfo<TycAdvertVo> queryPageList(TycAdvertBo bo, PageQuery pageQuery);

    /**
     * 查询广告列表
     */
    List<TycAdvertVo> queryList(TycAdvertBo bo);

    /**
     * 新增广告
     */
    Boolean insertByBo(TycAdvertBo bo);

    /**
     * 修改广告
     */
    Boolean updateByBo(TycAdvertBo bo);

    /**
     * 校验并批量删除广告信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
