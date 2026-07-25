package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.Community;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.domain.vo.RecycleOrderWxVo;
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
import com.chensq.admin.domain.vo.RecycleOrderVo;
import com.chensq.admin.domain.RecycleOrder;
import com.chensq.admin.mapper.RecycleOrderMapper;
import com.chensq.admin.service.IRecycleOrderService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 回收下单Service业务层处理
 *
 * @author zzx
 * @date 2023-04-19
 */
@RequiredArgsConstructor
@Service
public class RecycleOrderServiceImpl implements IRecycleOrderService {

    private final RecycleOrderMapper baseMapper;
    private final ICommunityService communityService;

    /**
     * 查询回收下单
     */
    @Override
    public RecycleOrderVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询回收下单列表
     */
    @Override
    public TableDataInfo<RecycleOrderVo> queryPageList(RecycleOrder bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RecycleOrder> lqw = buildQueryWrapper(bo);
        if(LoginHelper.isAdmin() || LoginHelper.getLoginUser().getRolePermission().contains("admin")){

        }else {
            Long deptId = LoginHelper.getLoginUser().getDeptId();
            List<CommunityVo> communityVos = communityService.queryByDeptId(deptId);
            if (CollUtil.isNotEmpty(communityVos)){
                List<Long> collect = communityVos.stream().map(CommunityVo::getCommunityId).collect(Collectors.toList());
                lqw.in(RecycleOrder::getCommunityId, collect);
            }else {
                return new TableDataInfo<>();
            }
        }
        lqw.orderByDesc(RecycleOrder::getCreateTime);
        Page<RecycleOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<RecycleOrderVo> wxPageList(RecycleOrder bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RecycleOrder> lqw = buildQueryWrapper(bo);
        lqw.eq(RecycleOrder::getWxUser,LoginHelper.getUserId());
        lqw.orderByDesc(RecycleOrder::getCreateTime);
        Page<RecycleOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<RecycleOrderWxVo> wxPageListByDeptId(RecycleOrder bo, Long deptId, PageQuery pageQuery) {
        LambdaQueryWrapper<RecycleOrder> lqw = buildQueryWrapper(bo);
        List<CommunityVo> communityVos = communityService.queryByDeptId(deptId, false);
        if (CollUtil.isNotEmpty(communityVos)){
            List<Long> collect = communityVos.stream().map(CommunityVo::getCommunityId).collect(Collectors.toList());
            lqw.in(RecycleOrder::getCommunityId, collect);
        }else {
            return new TableDataInfo<>();
        }
        lqw.orderByDesc(RecycleOrder::getCreateTime);
        Page<RecycleOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        Page<RecycleOrderWxVo> result2 = new Page<>();
        BeanUtil.copyProperties(result, result2);
        List<RecycleOrderVo> records = result.getRecords();
        List<RecycleOrderWxVo> records2 = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)) {
            Map<Long, CommunityVo> communityVoMap = communityVos.stream().collect(Collectors.toMap(CommunityVo::getCommunityId, a1 -> a1));
            for (RecycleOrderVo record : records) {
                RecycleOrderWxVo recycleOrderWxVo = BeanUtil.copyProperties(record, RecycleOrderWxVo.class);
                CommunityVo communityVo = communityVoMap.get(record.getCommunityId());
                if (communityVo == null) {
                    communityVo = communityService.queryById(record.getCommunityId());
                    communityVoMap.put(record.getCommunityId(), communityVo);
                }
                recycleOrderWxVo.setCommunity(communityVo);
                records2.add(recycleOrderWxVo);
            }
            result2.setRecords(records2);
        }
        return TableDataInfo.build(records2);
    }

    /**
     * 查询回收下单列表
     */
    @Override
    public List<RecycleOrderVo> queryList(RecycleOrder bo) {
        LambdaQueryWrapper<RecycleOrder> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<RecycleOrder> buildQueryWrapper(RecycleOrder bo) {
        LambdaQueryWrapper<RecycleOrder> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getPhone()), RecycleOrder::getPhone, bo.getPhone());
        lqw.like(StringUtils.isNotBlank(bo.getLinkName()), RecycleOrder::getLinkName, bo.getLinkName());
        lqw.eq(bo.getState() != null, RecycleOrder::getState, bo.getState());
        lqw.in(CollUtil.isNotEmpty(bo.getStates()) && bo.getState() == null,RecycleOrder::getState , bo.getStates());
        return lqw;
    }

    /**
     * 新增回收下单
     */
    @Override
    public Boolean insertByBo(RecycleOrder bo) {
        validEntityBeforeSave(bo);
        bo.setCreateTime(new Date());
        bo.setUpdateTime(new Date());
        bo.setState(0);
        return  baseMapper.insert(bo) > 0;
    }

    @Override
    public Boolean wxCreateOrder(RecycleOrder bo) {
        validEntityBeforeSave(bo);
        bo.setCreateTime(new Date());
        bo.setUpdateTime(new Date());
        bo.setState(0);
        bo.setWxUser(LoginHelper.getUserId());
        return  baseMapper.insert(bo) > 0;
    }

    /**
     * 修改回收下单
     */
    @Override
    public Boolean updateByBo(RecycleOrder bo) {
        validEntityBeforeSave(bo);
        Integer state = bo.getState();
        if (state != null && state == 1){
            bo.setUserId(LoginHelper.getUserId());
            bo.setUserName(LoginHelper.getUsername());
        }
        if (state != null && state == 2){
            Long id = bo.getId();
            bo = new RecycleOrder();
            bo.setId(id);
            bo.setState(2);
            bo.setOverTime(new Date());
        }
        return baseMapper.updateById(bo) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(RecycleOrder entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除回收下单
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public boolean overOrder(Long id) {
        RecycleOrder recycleOrder = baseMapper.selectById(id);
        if (recycleOrder == null){
            throw new RuntimeException("订单不存在");
        }
        if (recycleOrder.getState() != 1){
            throw new RuntimeException("订单状态有误");
        }
        if (StringUtils.isBlank(recycleOrder.getOverProve())){
            throw new RuntimeException("付款证明未上传");
        }
        recycleOrder.setState(2);
        recycleOrder.setOverTime(new Date());
        int i = baseMapper.updateById(recycleOrder);
        return i > 0;
    }
}
