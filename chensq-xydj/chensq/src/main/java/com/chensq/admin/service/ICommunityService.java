package com.chensq.admin.service;

import com.chensq.admin.domain.Community;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 小区Service接口
 *
 * @author zzx
 * @date 2023-04-25
 */
public interface ICommunityService {

    /**
     * 查询小区
     */
    CommunityVo queryById(Long communityId);

    List<CommunityVo> queryByDeptId(Long deptId);
    List<CommunityVo> queryByDeptId(Long deptId, boolean permission);

    /**
     * 查询小区列表
     */
    TableDataInfo<CommunityVo> queryPageList(CommunityBo bo, PageQuery pageQuery);
    TableDataInfo<CommunityVo> wxQueryPageList(CommunityBo bo, PageQuery pageQuery);

    /**
     * 查询小区列表
     */
    List<CommunityVo> queryList(CommunityBo bo);
    List<CommunityVo> queryListByIds(List<Long> ids);

    /**
     * 新增小区
     */
    Boolean insertByBo(CommunityBo bo);

    /**
     * 修改小区
     */
    Boolean updateByBo(CommunityBo bo);

    /**
     * 校验并批量删除小区信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Community queryByName(String cmyName);
}
