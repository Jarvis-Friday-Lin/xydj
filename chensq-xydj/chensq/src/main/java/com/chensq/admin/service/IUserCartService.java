package com.chensq.admin.service;

import com.chensq.admin.domain.UserCart;
import com.chensq.admin.domain.vo.UserCartVo;
import com.chensq.admin.domain.bo.UserCartBo;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 用户购物车Service接口
 *
 * @author chensq
 * @date 2023-04-20
 */
public interface IUserCartService {

    /**
     * 查询用户购物车
     */
    UserCartVo queryById(Long id);

    /**
     * 查询用户购物车列表
     */
    TableDataInfo<UserCartVo> queryPageList(UserCartBo bo, PageQuery pageQuery);

    /**
     * 查询用户购物车列表
     */
    List<UserCartVo> queryList(UserCartBo bo);

    /**
     * 新增用户购物车
     */
    Boolean insertByBo(UserCartBo bo);

    /**
     * 修改用户购物车
     */
    Boolean updateByBo(UserCartBo bo);

    /**
     * 校验并批量删除用户购物车信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 查询用户购物车
     */
    UserCart queryOne(UserCartBo userCartBo);
}
