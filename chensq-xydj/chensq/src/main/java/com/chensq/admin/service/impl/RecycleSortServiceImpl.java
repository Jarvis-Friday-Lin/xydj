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
import com.chensq.admin.domain.bo.RecycleSortBo;
import com.chensq.admin.domain.vo.RecycleSortVo;
import com.chensq.admin.domain.RecycleSort;
import com.chensq.admin.mapper.RecycleSortMapper;
import com.chensq.admin.service.IRecycleSortService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 回收分类Service业务层处理
 *
 * @author zzx
 * @date 2023-04-19
 */
@RequiredArgsConstructor
@Service
public class RecycleSortServiceImpl implements IRecycleSortService {

    private final RecycleSortMapper baseMapper;

    /**
     * 查询回收分类
     */
    @Override
    public RecycleSortVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询回收分类列表
     */
    @Override
    public TableDataInfo<RecycleSortVo> queryPageList(RecycleSortBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RecycleSort> lqw = buildQueryWrapper(bo);
        Page<RecycleSortVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询回收分类列表
     */
    @Override
    public List<RecycleSortVo> queryList(RecycleSortBo bo) {
        LambdaQueryWrapper<RecycleSort> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<RecycleSort> buildQueryWrapper(RecycleSortBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<RecycleSort> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getClassifyName()), RecycleSort::getClassifyName, bo.getClassifyName());
        lqw.eq(StringUtils.isNotBlank(bo.getClassifyIcon()), RecycleSort::getClassifyIcon, bo.getClassifyIcon());
        lqw.eq(StringUtils.isNotBlank(bo.getCalssifySort()), RecycleSort::getCalssifySort, bo.getCalssifySort());
        lqw.eq(bo.getPrice() != null, RecycleSort::getPrice, bo.getPrice());
        lqw.eq(StringUtils.isNotBlank(bo.getUnit()), RecycleSort::getUnit, bo.getUnit());
        return lqw;
    }

    /**
     * 新增回收分类
     */
    @Override
    public Boolean insertByBo(RecycleSortBo bo) {
        RecycleSort add = BeanUtil.toBean(bo, RecycleSort.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改回收分类
     */
    @Override
    public Boolean updateByBo(RecycleSortBo bo) {
        RecycleSort update = BeanUtil.toBean(bo, RecycleSort.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(RecycleSort entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除回收分类
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
