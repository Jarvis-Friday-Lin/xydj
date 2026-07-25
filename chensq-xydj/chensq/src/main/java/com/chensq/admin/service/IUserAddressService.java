package com.chensq.admin.service;

import com.chensq.admin.domain.UserAddress;
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.admin.domain.bo.UserAddressBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 用户地址Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface IUserAddressService {

    /**
     * 查询用户地址
     */
    UserAddressVo queryById(Long id);

    /**
     * 查询用户地址列表
     */
    TableDataInfo<UserAddressVo> queryPageList(UserAddressBo bo, PageQuery pageQuery);

    /**
     * 查询用户地址列表
     */
    List<UserAddressVo> queryList(UserAddressBo bo);

    /**
     * 新增用户地址
     */
    Boolean insertByBo(UserAddressBo bo);

    /**
     * 修改用户地址
     */
    Boolean updateByBo(UserAddressBo bo);

    /**
     * 校验并批量删除用户地址信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
