package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.RecycleOrder;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.service.ICommunityService;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.helper.LoginHelper;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.HouseRegisterBo;
import com.chensq.admin.domain.vo.HouseRegisterVo;
import com.chensq.admin.domain.HouseRegister;
import com.chensq.admin.mapper.HouseRegisterMapper;
import com.chensq.admin.service.IHouseRegisterService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 房屋登记Service业务层处理
 *
 * @author zzx
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class HouseRegisterServiceImpl implements IHouseRegisterService {

    private final HouseRegisterMapper baseMapper;
    private final ICommunityService communityService;
    /**
     * 查询房屋登记
     */
    @Override
    public HouseRegisterVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询房屋登记列表
     */
    @Override
    public TableDataInfo<HouseRegisterVo> queryPageList(HouseRegisterBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<HouseRegister> lqw = buildQueryWrapper(bo);
        if(LoginHelper.isAdmin() || LoginHelper.getLoginUser().getRolePermission().contains("admin")){

        }else {
            Long deptId = LoginHelper.getLoginUser().getDeptId();
            List<CommunityVo> communityVos = communityService.queryByDeptId(deptId);
            if (CollUtil.isNotEmpty(communityVos)){
                List<Long> collect = communityVos.stream().map(CommunityVo::getCommunityId).collect(Collectors.toList());
                lqw.in(HouseRegister::getCommunityId, collect);
            }else {
                return new TableDataInfo<>();
            }
        }
        lqw.orderByDesc(HouseRegister::getCreateTime);
        Page<HouseRegisterVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);

        return TableDataInfo.build(result);
    }

    /**
     * 查询房屋登记列表
     */
    @Override
    public List<HouseRegisterVo> queryList(HouseRegisterBo bo) {
        LambdaQueryWrapper<HouseRegister> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public TableDataInfo<HouseRegisterVo> queryPageList2(HouseRegisterBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<HouseRegister> lqw = buildQueryWrapper(bo);
        Page<HouseRegisterVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        List<HouseRegisterVo> houseRegisterVos = result.getRecords();
        if (CollUtil.isNotEmpty(houseRegisterVos)){
            Map<Long, CommunityVo> communityVoMap = new HashMap<>();
            for (HouseRegisterVo houseRegisterVo : houseRegisterVos) {
                CommunityVo communityVo = communityVoMap.get(houseRegisterVo.getCommunityId());
                if (communityVo == null){
                    communityVo = communityService.queryById(houseRegisterVo.getCommunityId());
                    communityVoMap.put(houseRegisterVo.getCommunityId(), communityVo);
                }
                houseRegisterVo.setCommunityVo(communityVo);
            }
        }
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<HouseRegister> buildQueryWrapper(HouseRegisterBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<HouseRegister> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getHomeName()), HouseRegister::getHomeName, bo.getHomeName());
        lqw.eq(bo.getHomeNum() != null, HouseRegister::getHomeNum, bo.getHomeNum());
        lqw.eq(bo.getUserId() != null, HouseRegister::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getOwnerName()), HouseRegister::getOwnerName, bo.getOwnerName());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), HouseRegister::getPhone, bo.getPhone());
        lqw.eq(bo.getDate() != null, HouseRegister::getDate, bo.getDate());
        lqw.eq(bo.getStatus()!= null, HouseRegister::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getReason()), HouseRegister::getReason, bo.getReason());
        return lqw;
    }

    /**
     * 新增房屋登记
     */
    @Override
    public Boolean insertByBo(HouseRegisterBo bo) {
        HouseRegister add = BeanUtil.toBean(bo, HouseRegister.class);
        validEntityBeforeSave(add);
        return baseMapper.insert(add) > 0;
    }

    /**
     * 修改房屋登记
     */
    @Override
    public Boolean updateByBo(HouseRegisterBo bo) {
        HouseRegister update = BeanUtil.toBean(bo, HouseRegister.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(HouseRegister entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除房屋登记
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
