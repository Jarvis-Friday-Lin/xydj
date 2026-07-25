package com.chensq.admin.mapper;

import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

/**
 * 订单Mapper接口
 *
 * @author chensq
 * @date 2023-04-28
 */
public interface TycOrderMapper extends BaseMapperPlus<TycOrderMapper, TycOrder, TycOrderVo> {

    @Update("<script>" +
        "update tyc_order set order_status = #{status} where id in" +
        "<foreach item='id' collection ='ids' open='(' separator=',' close=')'>" +
        "#{id}" +
        "</foreach>" +
        "</script>")
    int changeOrderStatusByIds(@Param("ids") List<Long> ids,@Param("status") String status);

    @Select("<script>" +
        "select * from tyc_order where id in" +
        "<foreach item='id' collection ='ids' open='(' separator=',' close=')'>" +
        "#{id}" +
        "</foreach>" +
        "</script>")
    List<TycOrder> queryByIds(@Param("ids")Collection<Long> ids);
}
