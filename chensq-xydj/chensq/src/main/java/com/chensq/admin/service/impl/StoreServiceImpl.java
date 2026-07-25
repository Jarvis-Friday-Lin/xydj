package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chensq.common.constant.UserConstants;
import com.chensq.common.core.domain.entity.SysDept;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.helper.DataBaseHelper;
import com.chensq.common.utils.StreamUtils;
import com.chensq.common.utils.StringUtils;
import com.chensq.system.mapper.SysDeptMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.StoreBo;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.Store;
import com.chensq.admin.mapper.StoreMapper;
import com.chensq.admin.service.IStoreService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 商户Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class StoreServiceImpl implements IStoreService {

    private final StoreMapper baseMapper;
    private final SysDeptMapper deptMapper;
    /**
     * 查询商户
     */
    @Override
    public StoreVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询商户列表
     */
    @Override
    public TableDataInfo<StoreVo> queryPageList(StoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        Page<StoreVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<StoreVo> queryPageListIgnore(StoreBo bo, PageQuery pageQuery, List<Long> categoryIds) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        lqw.notIn(CollUtil.isNotEmpty(categoryIds),Store::getCategoryId,categoryIds);
        Page<StoreVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询商户带部门列表
     */
    @Override
    public TableDataInfo<StoreVo> queryPageListAndDept(StoreBo bo, PageQuery pageQuery) {
        QueryWrapper<Store> wrapper = Wrappers.query();
        wrapper.eq(bo.getCategoryId() != null, "s.category_id", bo.getCategoryId());
        wrapper.like(StringUtils.isNotBlank(bo.getStoreName()), "s.store_name", bo.getStoreName());
        wrapper.and(ObjectUtil.isNotNull(bo.getDeptId()), w -> {
            SysDept deptList = deptMapper.selectVoById(bo.getDeptId());
            List<Long> ids = Arrays.stream(deptList.getAncestors().split(",")).map(Long::valueOf).collect(Collectors.toList());
            ids.add(bo.getDeptId());
            w.in("s.dept_id", ids);
        });
        Page<StoreVo> result = baseMapper.queryPageListAndDept(pageQuery.build(), wrapper);
        return TableDataInfo.build(result);
    }

    /**
     * 查询商户列表
     */
    @Override
    public List<StoreVo> queryList(StoreBo bo) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        if (bo.getDeptId()!= null){
            SysDept deptList = deptMapper.selectVoById(bo.getDeptId());
            List<Long> ids = Arrays.stream(deptList.getAncestors().split(",")).map(Long::valueOf).collect(Collectors.toList());
            ids.add(bo.getDeptId());
            lqw.in(Store::getDeptId, ids);
        }
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public List<StoreVo> queryListIgnore(StoreBo bo, List<Long> categoryIds) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        lqw.notIn(CollUtil.isNotEmpty(categoryIds),Store::getCategoryId,categoryIds);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Store> buildQueryWrapper(StoreBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Store> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCategoryId() != null, Store::getCategoryId, bo.getCategoryId());
        lqw.like(StringUtils.isNotBlank(bo.getStoreName()), Store::getStoreName, bo.getStoreName());
        lqw.eq(StringUtils.isNotBlank(bo.getStoreImg()), Store::getStoreImg, bo.getStoreImg());
        lqw.eq(StringUtils.isNotBlank(bo.getStoreDescription()), Store::getStoreDescription, bo.getStoreDescription());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), Store::getPhone, bo.getPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getAddress()), Store::getAddress, bo.getAddress());
        lqw.like(StringUtils.isNotBlank(bo.getAddressName()), Store::getAddressName, bo.getAddressName());
        lqw.eq(bo.getLatitude() != null, Store::getLatitude, bo.getLatitude());
        lqw.eq(bo.getLonitude() != null, Store::getLonitude, bo.getLonitude());
        return lqw;
    }

    /**
     * 新增商户
     */
    @Override
    public Boolean insertByBo(StoreBo bo) {
        Store add = BeanUtil.toBean(bo, Store.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改商户
     */
    @Override
    public Boolean updateByBo(StoreBo bo) {
        Store update = BeanUtil.toBean(bo, Store.class);
        validEntityBeforeSave(update);
        update.setCommunityId(null);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Store entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除商户
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
