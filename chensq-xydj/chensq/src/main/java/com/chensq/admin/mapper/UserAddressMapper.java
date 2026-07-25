package com.chensq.admin.mapper;

import com.chensq.admin.domain.UserAddress;
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户地址Mapper接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface UserAddressMapper extends BaseMapperPlus<UserAddressMapper, UserAddress, UserAddressVo> {

    @Select("select id,community_id,link_name,phone,sex,zone_name from tyc_user_address where user_id = #{userId}")
    @Result(column = "community_id",property = "communityId")
    @Result(column = "community_id",property = "community",one=@One( select = "com.chensq.admin.mapper.CommunityMapper.selectById"))
    List<UserAddressVo> listAddressVoByUserId(@Param("userId") Long userId);

    @Select("select id,community_id,link_name,phone,sex,zone_name from tyc_user_address where id = #{id}")
    @Result(column = "community_id",property = "communityId")
    @Result(column = "community_id",property = "community",one=@One( select = "com.chensq.admin.mapper.CommunityMapper.selectById"))
    UserAddressVo getAddressVoById(@Param("id") Long id);

    @Select("select id,community_id,link_name,phone,sex,zone_name from tyc_user_address where community_id = #{communityId} and user_id = #{userId}")
    @Result(column = "community_id",property = "community",one=@One( select = "com.chensq.admin.mapper.CommunityMapper.selectById"))
    List<UserAddressVo> listAddressVoByCommunityIdAndUserId(@Param("communityId") Long communityId,@Param("userId") Long userId);
}
