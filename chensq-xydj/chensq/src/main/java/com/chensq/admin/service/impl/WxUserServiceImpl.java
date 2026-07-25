package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chensq.admin.domain.vo.WxUserVo;
import com.chensq.admin.mapper.WxUserMapper;
import com.chensq.admin.service.IWxUserService;
import com.chensq.admin.domain.WxUser;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.entity.SysDept;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.system.service.ISysDeptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
@Slf4j
public class WxUserServiceImpl implements IWxUserService {

    private final WxUserMapper wxUserMapper;
    private final ISysDeptService iSysDeptService;


    @Override
    public WxUser selectByOpenId(String openid) {
        LambdaQueryWrapper<WxUser> lqw = new LambdaQueryWrapper<>();
        lqw.eq(WxUser::getOpenId,openid);
        return wxUserMapper.selectOne(lqw);
    }

    @Override
    public int creatUser(WxUser user) {
        return wxUserMapper.insert(user);
    }

    @Override
    public int updatePhone(WxUser user) {
        LambdaUpdateWrapper<WxUser> luw = new LambdaUpdateWrapper();
        luw.set(WxUser::getPhonenumber,user.getPhonenumber())
            .eq(WxUser::getId,user.getId()).eq(WxUser::getOpenId,user.getOpenId());
        return wxUserMapper.update(user,luw);
    }

    @Override
    public TableDataInfo<WxUserVo> queryPage(WxUser bo, PageQuery pageQuery) {
        LambdaQueryWrapper<WxUser> lqw = new LambdaQueryWrapper<>();
        lqw.like(StrUtil.isNotBlank(bo.getNickName()), WxUser::getNickName, bo.getNickName());
        lqw.like(StrUtil.isNotBlank(bo.getPhonenumber()),WxUser::getPhonenumber, bo.getPhonenumber());
        lqw.eq(bo.getType() != null, WxUser::getType, bo.getType());
        lqw.orderByDesc(WxUser::getCreateTime);
        Page<WxUser> result = wxUserMapper.selectPage(pageQuery.build(), lqw);
        List<WxUser> records = result.getRecords();
        Map<Long, SysDept> deptMap = new HashMap<>();
        List<WxUserVo> wxUserVos = new ArrayList<>();
        if (CollUtil.isNotEmpty(records)){
            for (WxUser record : records) {
                Long deptId = record.getDeptId();
                WxUserVo wxUserVo = BeanUtil.copyProperties(record, WxUserVo.class);
                if (record.getType()!= null && record.getType() == 1 && deptId != null){
                    SysDept sysDept = deptMap.get(deptId);
                    if (sysDept == null){
                        sysDept = iSysDeptService.selectDeptById(deptId);
                        deptMap.put(deptId,sysDept);
                    }
                    if (sysDept != null){
                        wxUserVo.setDept(sysDept);
                    }
                }
                wxUserVos.add(wxUserVo);
            }
        }
        Page<WxUserVo> result1 = new Page<>();
        BeanUtil.copyProperties(result,result1);
        result1.setRecords(wxUserVos);
        return TableDataInfo.build(result1);
    }

    @Override
    public int updateByBo(WxUser bo) {
        WxUser wxUser = new WxUser();
        wxUser.setId(bo.getId());
        wxUser.setType(bo.getType());
        wxUser.setStatus(bo.getStatus());
        wxUser.setDeptId(bo.getDeptId());
        wxUser.setAvatarUrl(bo.getAvatarUrl());
        wxUser.setNickName(bo.getNickName());
        return wxUserMapper.updateById(wxUser);
    }
}
