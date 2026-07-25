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
import com.chensq.admin.domain.bo.TycAdvertBo;
import com.chensq.admin.domain.vo.TycAdvertVo;
import com.chensq.admin.domain.TycAdvert;
import com.chensq.admin.mapper.TycAdvertMapper;
import com.chensq.admin.service.ITycAdvertService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 广告Service业务层处理
 *
 * @author chensq
 * @date 2023-05-30
 */
@RequiredArgsConstructor
@Service
public class TycAdvertServiceImpl implements ITycAdvertService {

    private final TycAdvertMapper baseMapper;

    /**
     * 查询广告
     */
    @Override
    public TycAdvertVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询广告列表
     */
    @Override
    public TableDataInfo<TycAdvertVo> queryPageList(TycAdvertBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycAdvert> lqw = buildQueryWrapper(bo);
        Page<TycAdvertVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询广告列表
     */
    @Override
    public List<TycAdvertVo> queryList(TycAdvertBo bo) {
        LambdaQueryWrapper<TycAdvert> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TycAdvert> buildQueryWrapper(TycAdvertBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TycAdvert> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getKeyStr()), TycAdvert::getKeyStr, bo.getKeyStr());
        lqw.like(StringUtils.isNotBlank(bo.getImgName()), TycAdvert::getImgName, bo.getImgName());
        lqw.eq(StringUtils.isNotBlank(bo.getImgUrl()), TycAdvert::getImgUrl, bo.getImgUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), TycAdvert::getStatus, bo.getStatus());
        lqw.eq(bo.getSort() != null, TycAdvert::getSort, bo.getSort());
        return lqw;
    }

    /**
     * 新增广告
     */
    @Override
    public Boolean insertByBo(TycAdvertBo bo) {
        TycAdvert add = BeanUtil.toBean(bo, TycAdvert.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改广告
     */
    @Override
    public Boolean updateByBo(TycAdvertBo bo) {
        TycAdvert update = BeanUtil.toBean(bo, TycAdvert.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycAdvert entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除广告
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
