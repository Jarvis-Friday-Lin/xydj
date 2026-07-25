package com.chensq.admin.mapper;

import com.chensq.admin.domain.Goods;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.common.core.mapper.BaseMapperPlus;
import com.chensq.web.vo.CartQueryVo;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品Mapper接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface GoodsMapper extends BaseMapperPlus<GoodsMapper, Goods, GoodsVo> {

}
