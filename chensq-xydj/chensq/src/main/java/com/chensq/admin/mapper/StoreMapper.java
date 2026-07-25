package com.chensq.admin.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.common.core.domain.entity.SysUser;
import com.chensq.common.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

/**
 * 商户Mapper接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface StoreMapper extends BaseMapperPlus<StoreMapper, Store, StoreVo> {

    Page<StoreVo> queryPageListAndDept(@Param("page")Page<StoreVo> page, @Param(Constants.WRAPPER) Wrapper<Store> queryWrapper);
}
