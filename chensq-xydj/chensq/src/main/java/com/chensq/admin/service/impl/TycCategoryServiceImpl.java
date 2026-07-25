package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.admin.constant.WxConstant;
import com.chensq.admin.domain.Goods;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.mapper.GoodsMapper;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.utils.StringUtils;
import com.chensq.web.vo.CategoryAndGoodsVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.bo.TycCategoryBo;
import com.chensq.admin.domain.vo.TycCategoryVo;
import com.chensq.admin.domain.TycCategory;
import com.chensq.admin.mapper.TycCategoryMapper;
import com.chensq.admin.service.ITycCategoryService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分类Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
public class TycCategoryServiceImpl implements ITycCategoryService {

    private final TycCategoryMapper baseMapper;
    private final GoodsMapper goodsMapper;

    /**
     * 查询分类
     */
    @Override
    public TycCategoryVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询分类列表
     */
    @Override
    public TableDataInfo<TycCategoryVo> queryPageList(TycCategoryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycCategory> lqw = buildQueryWrapper(bo);
        Page<TycCategoryVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询分类列表
     */
    @Override
    public List<TycCategoryVo> queryList(TycCategoryBo bo) {
        LambdaQueryWrapper<TycCategory> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TycCategory> buildQueryWrapper(TycCategoryBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TycCategory> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getKeyStr()), TycCategory::getKeyStr, bo.getKeyStr());
        lqw.eq(StringUtils.isNotBlank(bo.getValueStr()), TycCategory::getValueStr, bo.getValueStr());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), TycCategory::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getImg()), TycCategory::getImg, bo.getImg());
        return lqw;
    }

    /**
     * 新增分类
     */
    @Override
    public Boolean insertByBo(TycCategoryBo bo) {
        TycCategory add = BeanUtil.toBean(bo, TycCategory.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改分类
     */
    @Override
    public Boolean updateByBo(TycCategoryBo bo) {
        TycCategory update = BeanUtil.toBean(bo, TycCategory.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycCategory entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除分类
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<CategoryAndGoodsVo> listGoodsAndCategory(TycCategoryBo bo) {
        LambdaQueryWrapper<TycCategory> lqw = buildQueryWrapper(bo);
        lqw.orderBy(true,true,TycCategory::getSort);
        List<TycCategory> tycCategories = baseMapper.selectList(lqw);
        tycCategories = Optional.ofNullable(tycCategories).orElse(new ArrayList<>());

//        LambdaQueryWrapper<Goods> lqwG = new LambdaQueryWrapper<>();
        Long id = Long.valueOf(bo.getKeyStr().replace(WxConstant.GOODS_CATEGORY_KEY, ""));
//        lqwG.eq(Goods::getSId,id);
        if (ObjectUtil.isNull(id)){
            throw new BaseException("id为null");
        }
        LambdaQueryWrapper<Goods> lqwG = new LambdaQueryWrapper<>();
        lqwG.eq(Goods::getSId,id);
        lqwG.eq(Goods::getGoodsStatus,"1");

        List<GoodsVo> goods = goodsMapper.selectVoList(lqwG);
        Map<Long, List<GoodsVo>> goodsMap = goods.stream().collect(Collectors.groupingBy(GoodsVo::getCId));

        List<CategoryAndGoodsVo> res = tycCategories.stream().map(category -> {
            CategoryAndGoodsVo categoryAndGoodsVo = new CategoryAndGoodsVo();
            categoryAndGoodsVo.setId(category.getId());
            categoryAndGoodsVo.setName(category.getValueStr());
            categoryAndGoodsVo.setCartNumber(0);
            categoryAndGoodsVo.setGoodsList(goodsMap.get(category.getId()));
            return categoryAndGoodsVo;
        }).collect(Collectors.toList());

        return res;
    }
}
