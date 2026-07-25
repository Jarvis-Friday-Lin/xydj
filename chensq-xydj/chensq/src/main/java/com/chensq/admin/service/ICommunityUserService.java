package com.chensq.admin.service;

import com.chensq.admin.domain.CommunityUser;
import com.chensq.admin.domain.vo.CommunityUserImportVo;
import com.chensq.admin.domain.vo.CommunityUserVo;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.entity.SysUser;
import com.chensq.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

public interface ICommunityUserService {
    TableDataInfo<CommunityUserVo> queryPageList(CommunityUser bo, PageQuery pageQuery);

    boolean insert(CommunityUser bo);

    boolean update(CommunityUser bo);

    boolean deleteById(Long id);

    CommunityUser getById(Long id);

    boolean deleteBatchIds(Collection<Long> ids);

    CommunityUser selectUser(CommunityUserImportVo userVo);

    List<CommunityUserVo> queryList(CommunityUser bo);
}
