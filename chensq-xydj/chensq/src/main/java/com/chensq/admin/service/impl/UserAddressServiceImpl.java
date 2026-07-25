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
import com.chensq.admin.domain.bo.UserAddressBo;
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.admin.domain.UserAddress;
import com.chensq.admin.mapper.UserAddressMapper;
import com.chensq.admin.service.IUserAddressService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 用户地址Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class UserAddressServiceImpl implements IUserAddressService {

    private final UserAddressMapper baseMapper;

    /**
     * 查询用户地址
     */
    @Override
    public UserAddressVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询用户地址列表
     */
    @Override
    public TableDataInfo<UserAddressVo> queryPageList(UserAddressBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<UserAddress> lqw = buildQueryWrapper(bo);
        Page<UserAddressVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询用户地址列表
     */
    @Override
    public List<UserAddressVo> queryList(UserAddressBo bo) {
        LambdaQueryWrapper<UserAddress> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<UserAddress> buildQueryWrapper(UserAddressBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<UserAddress> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, UserAddress::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getLinkName()), UserAddress::getLinkName, bo.getLinkName());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), UserAddress::getPhone, bo.getPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getSex()), UserAddress::getSex, bo.getSex());
        lqw.eq(StringUtils.isNotBlank(bo.getAddress()), UserAddress::getAddress, bo.getAddress());
        lqw.like(StringUtils.isNotBlank(bo.getAddressName()), UserAddress::getAddressName, bo.getAddressName());
        lqw.like(StringUtils.isNotBlank(bo.getZoneName()), UserAddress::getZoneName, bo.getZoneName());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), UserAddress::getType, bo.getType());
        lqw.eq(bo.getLatitude() != null, UserAddress::getLatitude, bo.getLatitude());
        lqw.eq(bo.getLonitude() != null, UserAddress::getLonitude, bo.getLonitude());
        return lqw;
    }

    /**
     * 新增用户地址
     */
    @Override
    public Boolean insertByBo(UserAddressBo bo) {
        UserAddress add = BeanUtil.toBean(bo, UserAddress.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改用户地址
     */
    @Override
    public Boolean updateByBo(UserAddressBo bo) {
        UserAddress update = BeanUtil.toBean(bo, UserAddress.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(UserAddress entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除用户地址
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
