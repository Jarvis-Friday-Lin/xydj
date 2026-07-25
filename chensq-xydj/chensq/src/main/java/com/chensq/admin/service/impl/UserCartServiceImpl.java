package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.UserCartBo;
import com.chensq.admin.domain.vo.UserCartVo;
import com.chensq.admin.domain.UserCart;
import com.chensq.admin.mapper.UserCartMapper;
import com.chensq.admin.service.IUserCartService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 用户购物车Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class UserCartServiceImpl implements IUserCartService {

    private final UserCartMapper baseMapper;

    /**
     * 查询用户购物车
     */
    @Override
    public UserCartVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询用户购物车列表
     */
    @Override
    public TableDataInfo<UserCartVo> queryPageList(UserCartBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<UserCart> lqw = buildQueryWrapper(bo);
        Page<UserCartVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询用户购物车列表
     */
    @Override
    public List<UserCartVo> queryList(UserCartBo bo) {
        LambdaQueryWrapper<UserCart> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<UserCart> buildQueryWrapper(UserCartBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<UserCart> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, UserCart::getStoreId, bo.getStoreId());
        lqw.eq(bo.getUserId() != null, UserCart::getUserId, bo.getUserId());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), UserCart::getStatus, bo.getStatus());
        return lqw;
    }

    /**
     * 新增用户购物车
     */
    @Override
    public Boolean insertByBo(UserCartBo bo) {
        UserCart add = BeanUtil.toBean(bo, UserCart.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改用户购物车
     */
    @Override
    public Boolean updateByBo(UserCartBo bo) {
        UserCart update = BeanUtil.toBean(bo, UserCart.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(UserCart entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除用户购物车
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public UserCart queryOne(UserCartBo userCartBo) {
        LambdaQueryWrapper<UserCart> lqw = buildQueryWrapper(userCartBo);
        return baseMapper.selectOne(lqw);
    }
}
