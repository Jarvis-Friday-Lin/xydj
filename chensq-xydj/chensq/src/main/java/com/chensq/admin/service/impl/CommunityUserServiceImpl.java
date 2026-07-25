package com.chensq.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chensq.admin.domain.Community;
import com.chensq.admin.domain.CommunityUser;
import com.chensq.admin.domain.TycPayment;
import com.chensq.admin.domain.vo.CommunityUserImportVo;
import com.chensq.admin.domain.vo.CommunityUserVo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.mapper.CommunityMapper;
import com.chensq.admin.mapper.CommunityUserMapper;
import com.chensq.admin.service.ICommunityUserService;
import com.chensq.admin.service.ITycPaymentService;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CommunityUserServiceImpl implements ICommunityUserService {

    private final CommunityUserMapper baseMapper;
    private final CommunityMapper communityMapper;
    private final ITycPaymentService tycPaymentService;

    @Override
    public TableDataInfo<CommunityUserVo> queryPageList(CommunityUser bo, PageQuery pageQuery) {
        LambdaQueryWrapper<CommunityUser> lqw = buildQueryWrapper(bo);
        Page<CommunityUserVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        List<CommunityUserVo> records = result.getRecords();
        Map<Long,CommunityVo> comMap = new HashMap<>();
        if (CollUtil.isNotEmpty(records)){
            records.forEach(item -> {
                Long cmyId = item.getCmyId();
                item.setPayment(tycPaymentService.byUserId(item.getId(), LocalDateTime.now().getYear()));
                if ( cmyId != null){
                    CommunityVo community = comMap.get(cmyId);
                    if (community == null){
                        community = communityMapper.selectVoById(cmyId);
                        comMap.put(cmyId,community);
                    }
                    item.setObj(community);
                    item.setLdName(community.getNumObjs().get(item.getLdNum()));
                    item.setCmyName(community.getCommunityName());
                }
            });
        }
        return TableDataInfo.build(result);
    }

    @Override
    public CommunityUser getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public boolean insert(CommunityUser bo) {
        int insert = baseMapper.insert(bo);
        return insert > 0;
    }

    @Override
    public boolean update(CommunityUser bo) {
        int insert = baseMapper.updateById(bo);
        return insert > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        int i = baseMapper.deleteById(id);
        return i>0;
    }

    @Override
    public boolean deleteBatchIds(Collection<Long> ids) {
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public CommunityUser selectUser(CommunityUserImportVo bo) {
        LambdaQueryWrapper<CommunityUser> lqw = Wrappers.lambdaQuery();
        lqw.eq(CommunityUser::getLdNum, bo.getLdNum());
        lqw.eq(CommunityUser::getRoomNum, bo.getRoomNum());
        lqw.eq(CommunityUser::getCmyId, bo.getCmyId());
        return baseMapper.selectOne(lqw);
    }

    @Override
    public List<CommunityUserVo> queryList(CommunityUser bo) {
        Long cmyId = bo.getCmyId();
        if (cmyId == null){
            return new ArrayList<>();
        }
        CommunityVo community = communityMapper.selectVoById(cmyId);
        LambdaQueryWrapper<CommunityUser> lqw = Wrappers.lambdaQuery();
        lqw.eq(CommunityUser::getCmyId, cmyId);
        List<CommunityUserVo> res = baseMapper.selectVoList(lqw);
        if (CollUtil.isNotEmpty(res)){
            res.forEach(item -> {
                item.setObj(community);
                item.setLdName(community.getNumObjs().get(item.getLdNum()));
                item.setCmyName(community.getCommunityName());
            });
        }
        return res;
    }

    private LambdaQueryWrapper<CommunityUser> buildQueryWrapper(CommunityUser bo) {
        LambdaQueryWrapper<CommunityUser> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), CommunityUser::getName, bo.getName());
        lqw.like(StringUtils.isNotBlank(bo.getPhone()), CommunityUser::getPhone, bo.getPhone());
        lqw.eq(bo.getCmyId() != null, CommunityUser::getCmyId, bo.getCmyId());
        return lqw;
    }
}
