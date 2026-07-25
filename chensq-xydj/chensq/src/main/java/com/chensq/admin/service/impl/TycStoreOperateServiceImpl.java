package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.vo.TycCategoryVo;
import com.chensq.admin.mapper.StoreMapper;
import com.chensq.admin.mapper.TycCategoryMapper;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.TycStoreOperateBo;
import com.chensq.admin.domain.vo.TycStoreOperateVo;
import com.chensq.admin.domain.TycStoreOperate;
import com.chensq.admin.mapper.TycStoreOperateMapper;
import com.chensq.admin.service.ITycStoreOperateService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 商户运营Service业务层处理
 *
 * @author chensq
 * @date 2023-06-04
 */
@RequiredArgsConstructor
@Service
public class TycStoreOperateServiceImpl implements ITycStoreOperateService {

    private final TycStoreOperateMapper baseMapper;
    private final TycCategoryMapper categoryMapper;
    private final StoreMapper storeMapper;

    /**
     * 查询商户运营
     */
    @Override
    public TycStoreOperateVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询商户运营列表
     */
    @Override
    public TableDataInfo<TycStoreOperateVo> queryPageList(TycStoreOperateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycStoreOperate> lqw = buildQueryWrapper(bo);
        Page<TycStoreOperateVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<TycStoreOperateVo> queryPageListAndMatch(TycStoreOperateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycStoreOperate> lqw = buildQueryWrapper(bo);
        Page<TycStoreOperateVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        List<TycStoreOperateVo> records = result.getRecords();
        for (TycStoreOperateVo record : records) {
            String[] split = record.getMatchRule().split(",");
            if (split.length == 2){
                TycCategoryVo tycCategoryVo = categoryMapper.selectVoById(Long.valueOf(split[1]));
                record.setCategory(tycCategoryVo);
            }else if (split.length == 3){
                StoreVo storeVo = storeMapper.selectVoById(Long.valueOf(split[2]));
                record.setStore(storeVo);
            }
        }
        result.setRecords(records);
        return TableDataInfo.build(result);
    }

    /**
     * 查询商户运营列表
     */
    @Override
    public List<TycStoreOperateVo> queryList(TycStoreOperateBo bo) {
        LambdaQueryWrapper<TycStoreOperate> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TycStoreOperate> buildQueryWrapper(TycStoreOperateBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TycStoreOperate> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, TycStoreOperate::getStoreId, bo.getStoreId());
        lqw.eq(CollUtil.isNotEmpty(bo.getPercentageList()), TycStoreOperate::getPercentageList, bo.getPercentageList());
        lqw.eq(bo.getPercentage() != null, TycStoreOperate::getPercentage, bo.getPercentage());
        return lqw;
    }

    /**
     * 新增商户运营
     */
    @Override
    public Boolean insertByBo(TycStoreOperateBo bo) {
        TycStoreOperate add = BeanUtil.toBean(bo, TycStoreOperate.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改商户运营
     */
    @Override
    public Boolean updateByBo(TycStoreOperateBo bo) {
        TycStoreOperate update = BeanUtil.toBean(bo, TycStoreOperate.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycStoreOperate entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除商户运营
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<TycStoreOperateVo> queryByStoreId(Long id) {
        LambdaQueryWrapper<TycStoreOperate> lqw = new LambdaQueryWrapper<>();
        Store store = storeMapper.selectById(id);

        lqw.eq(TycStoreOperate::getMatchRule,"all").or()
        .eq(TycStoreOperate::getMatchRule,"all,"+store.getCategoryId()).or()
        .eq(TycStoreOperate::getMatchRule,"all,"+store.getCategoryId()+","+store.getId());
        return baseMapper.selectVoList(lqw);
    }
}
