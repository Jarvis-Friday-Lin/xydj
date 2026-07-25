package com.chensq.admin.mapper;

import com.chensq.admin.domain.CommunityUser;
import com.chensq.admin.domain.vo.CommunityUserVo;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommunityUserMapper extends BaseMapperPlus<CommunityUserMapper, CommunityUser, CommunityUserVo> {
}
