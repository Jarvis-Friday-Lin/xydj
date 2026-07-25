package com.chensq.admin.mapper;

import com.chensq.admin.domain.TycSpec;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 商品规格组记录Mapper接口
 *
 * @author chensq
 * @date 2023-04-25
 */
public interface TycSpecMapper extends BaseMapperPlus<TycSpecMapper,TycSpec,TycSpec> {

    @Select("select * from tyc_spec where goods_id = #{goodsId}")
    @Result(column = "spec_id", property = "specId")
    @Result(column = "spec_id", property = "specValues",many = @Many(select = "com.chensq.admin.mapper.TycSpecValueMapper.listSpecValueBySpecId"))
    List<TycSpec> listSpecAndValueByGoodsId(@Param("goodsId") Long goodsId);
}
