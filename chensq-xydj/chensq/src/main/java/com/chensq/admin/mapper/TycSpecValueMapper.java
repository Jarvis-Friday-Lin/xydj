package com.chensq.admin.mapper;

import com.chensq.admin.domain.TycSpecValue;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品规格值记录Mapper接口
 *
 * @author chensq
 * @date 2023-04-25
 */
public interface TycSpecValueMapper extends BaseMapperPlus<TycSpecValueMapper,TycSpecValue,TycSpecValue> {

    @Select("select spec_value_id,spec_value,spec_id from tyc_spec_value where spec_id = #{specId}")
    List<TycSpecValue> listSpecValueBySpecId(@Param("specId") Long specId);
}
