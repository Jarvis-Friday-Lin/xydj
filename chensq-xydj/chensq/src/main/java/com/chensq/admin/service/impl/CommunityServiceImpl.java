package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.chensq.common.core.domain.entity.SysDept;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.helper.LoginHelper;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.redis.RedisUtils;
import com.chensq.system.mapper.SysDeptMapper;
import com.chensq.system.service.ISysDeptService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RGeo;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.domain.Community;
import com.chensq.admin.mapper.CommunityMapper;
import com.chensq.admin.service.ICommunityService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 小区Service业务层处理
 *
 * @author zzx
 * @date 2023-04-25
 */
@RequiredArgsConstructor
@Service
public class CommunityServiceImpl implements ICommunityService {

    private final CommunityMapper baseMapper;
    private final SysDeptMapper deptMapper;
    /**
     * 查询小区
     */
    @Override
    public CommunityVo queryById(Long communityId){
        return baseMapper.selectVoById(communityId);
    }

    @Override
    public List<CommunityVo> queryByDeptId(Long deptId) {
        return queryByDeptId(deptId,true);
    }

    @Override
    public List<CommunityVo> queryByDeptId(Long deptId,boolean permission) {
        List<SysDept> sysDept = new ArrayList<>();
        if (permission){
            sysDept = deptMapper.selectDeptListByDeptId(deptId);
        }else {
            sysDept = deptMapper.selectDeptListByDeptIdNoP(deptId);
        }
        List<Long> ids = new ArrayList<>();
        if (CollUtil.isNotEmpty(sysDept)){
            List<Long> collect = sysDept.stream().map(SysDept::getDeptId).collect(Collectors.toList());
            ids.addAll(collect);
        }
        ids.add(deptId);
        LambdaQueryWrapper<Community> lqw = new LambdaQueryWrapper<Community>();
        lqw.in(Community::getDeptId, ids);
        lqw.eq(Community::getCommunityState, 0);
        return baseMapper.selectVoList(lqw);
    }

    /**
     * 查询小区列表
     */
    @Override
    public TableDataInfo<CommunityVo> queryPageList(CommunityBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Community> lqw = buildQueryWrapper(bo);
        if (!LoginHelper.isAdmin()){
            Long deptId = LoginHelper.getDeptId();
            List<SysDept> sysDept = deptMapper.selectDeptListByDeptIdNoP(deptId);
            List<Long> ids = new ArrayList<>();
            if (CollUtil.isNotEmpty(sysDept)){
                List<Long> collect = sysDept.stream().map(SysDept::getDeptId).collect(Collectors.toList());
                ids.addAll(collect);
            }
            ids.add(deptId);
            lqw.in(Community::getDeptId, ids);
        }
        lqw.orderByAsc(Community::getSort);
        Page<CommunityVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<CommunityVo> wxQueryPageList(CommunityBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Community> lqw = buildQueryWrapper(bo);
        lqw.orderByAsc(Community::getSort);
        Page<CommunityVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询小区列表
     */
    @Override
    public List<CommunityVo> queryList(CommunityBo bo) {
        LambdaQueryWrapper<Community> lqw = buildQueryWrapper(bo);
        lqw.orderByAsc(Community::getSort);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public List<CommunityVo> queryListByIds(List<Long> ids) {
        LambdaQueryWrapper<Community> lqw = new LambdaQueryWrapper<>();
        lqw.in(Community::getCommunityId,ids);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Community> buildQueryWrapper(CommunityBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Community> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCommunityName()), Community::getCommunityName, bo.getCommunityName());
        lqw.eq(bo.getCommunityState() != null, Community::getCommunityState, bo.getCommunityState());
        lqw.eq(StringUtils.isNotBlank(bo.getCommunityAddress()), Community::getCommunityAddress, bo.getCommunityAddress());
        return lqw;
    }

    /**
     * 新增小区
     */
    @Override
    public Boolean insertByBo(CommunityBo bo) {
        Community add = BeanUtil.toBean(bo, Community.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCommunityId(add.getCommunityId());
        }
        return flag;
    }

    /**
     * 修改小区
     */
    @Override
    public Boolean updateByBo(CommunityBo bo) {
        Community update = BeanUtil.toBean(bo, Community.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Community queryByName(String cmyName) {
        return baseMapper.selectOne(new LambdaQueryWrapper<Community>().eq(Community::getCommunityName, cmyName));
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Community entity){
        //TODO 做一些数据校验,如唯一约束
        redisClear();
    }

    /**
     * 批量删除小区
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        redisClear();
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    private void redisClear(){
        RedissonClient client = RedisUtils.getClient();
        RGeo<CommunityVo> zoneBucket = client.getGeo("zone");
        zoneBucket.delete();
    }
}
