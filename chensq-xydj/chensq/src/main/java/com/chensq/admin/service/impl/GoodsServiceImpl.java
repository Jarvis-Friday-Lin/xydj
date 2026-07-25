package com.chensq.admin.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chensq.admin.domain.Goods;
import com.chensq.admin.domain.TycGoodsSku;
import com.chensq.admin.domain.TycSpec;
import com.chensq.admin.domain.TycSpecValue;
import com.chensq.admin.domain.bo.GoodsBo;
import com.chensq.admin.domain.co.SkuAndSpec;
import com.chensq.admin.domain.vo.GoodsVo;
import com.chensq.admin.mapper.GoodsMapper;
import com.chensq.admin.mapper.TycGoodsSkuMapper;
import com.chensq.admin.mapper.TycSpecMapper;
import com.chensq.admin.mapper.TycSpecValueMapper;
import com.chensq.admin.service.IGoodsService;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 商品Service业务层处理
 *
 * @author chensq
 * @date 2023-04-20
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class GoodsServiceImpl implements IGoodsService {

    private final GoodsMapper baseMapper;
    private final TycGoodsSkuMapper skuMapper;
    private final TycSpecMapper specMapper;
    private final TycSpecValueMapper specValueMapper;


    /**
     * 查询商品
     */
    @Override
    public GoodsVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询商品列表
     */
    @Override
    public TableDataInfo<GoodsVo> queryPageList(GoodsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Goods> lqw = buildQueryWrapper(bo);
        Page<GoodsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询商品列表
     */
    @Override
    public List<GoodsVo> queryList(GoodsBo bo) {
        LambdaQueryWrapper<Goods> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Goods> buildQueryWrapper(GoodsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Goods> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCId() != null, Goods::getCId, bo.getCId());
        lqw.eq(bo.getSId() != null, Goods::getSId, bo.getSId());
        lqw.like(StringUtils.isNotBlank(bo.getName()), Goods::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getGoodsImg()), Goods::getGoodsImg, bo.getGoodsImg());
        lqw.eq(StringUtils.isNotBlank(bo.getGoodsDescription()), Goods::getGoodsDescription, bo.getGoodsDescription());
        lqw.eq(StringUtils.isNotBlank(bo.getProduct()), Goods::getProduct, bo.getProduct());
        lqw.eq(StringUtils.isNotBlank(bo.getGoodsStatus()), Goods::getGoodsStatus, bo.getGoodsStatus());
        return lqw;
    }

    /**
     * 新增商品
     */
    @Override
    public Boolean insertByBo(GoodsBo bo) {
        Goods add = BeanUtil.toBean(bo, Goods.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改商品
     */
    @Override
    public Boolean updateByBo(GoodsBo bo) {
        Goods update = BeanUtil.toBean(bo, Goods.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Goods entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除商品
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            LambdaQueryWrapper<Goods> lqw = new LambdaQueryWrapper<>();
            lqw.in(Goods::getId, ids);
            List<Goods> goodsList = baseMapper.selectList(lqw);
            for (Goods goods : goodsList) {
                if (!"0".equals(goods.getGoodsStatus())) {
                    return false;
                }
            }
        }
        baseMapper.deleteBatchIds(ids);
        return  true;
    }


    /**
     * 新增商品 带规格和sku
     */
    @Override
    @Transactional(rollbackFor = {Exception.class})
    public Boolean insertOrUpdateGoodsByBo(GoodsBo bo) {
        Goods goods = new Goods();
        BeanUtil.copyProperties(bo, goods);
        Boolean flag = false;
        if ("0".equals(goods.getIsProduct())) {
            BigDecimal priceFalse = bo.getPriceFalse();
            priceFalse = priceFalse.multiply(BigDecimal.TEN).multiply(BigDecimal.TEN);
            goods.setPrice(priceFalse.longValue());
            flag = baseMapper.insertOrUpdate(goods);
        }
        else if ("1".equals(goods.getIsProduct())) {
            goods.setPrice(0L);
            flag = baseMapper.insertOrUpdate(goods);
            List<TycSpec> specs = bo.getSkuAndSpec().getSpecs();
            if (CollUtil.isNotEmpty(specs)) {
                specs.forEach(spec -> {
                    spec.setGoodsId(goods.getId());
                    spec.setStoreId(goods.getSId());
                });
                //规格组 批量更新或者插入
                flag = specMapper.insertOrUpdateBatch(specs);
                //删除脏数据
                List<Long> delSpecIds = specMapper.selectList(new LambdaQueryWrapper<TycSpec>().eq(TycSpec::getGoodsId, goods.getId())).stream().map(spec -> spec.getSpecId()).filter(spec -> !specs.stream().map(spec1 -> spec1.getSpecId()).collect(Collectors.toList()).contains(spec)).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(delSpecIds)){
                    specMapper.deleteBatchIds(delSpecIds);
                }
                List<TycSpecValue> insertList = new ArrayList<>();
                specs.forEach(spec -> {
                    List<TycSpecValue> specValues = spec.getSpecValues();
                    specValues.forEach(specValue -> {
                        specValue.setSpecId(spec.getSpecId());
                        specValue.setGoodsId(goods.getId());
                    });
                    insertList.addAll(specValues);
                });
                //规格值 批量更新或者插入
                flag = specValueMapper.insertOrUpdateBatch(insertList);
                //删除脏数据
                List<Long> delSpecValueIds = specValueMapper.selectList(new LambdaQueryWrapper<TycSpecValue>().eq(TycSpecValue::getGoodsId, goods.getId())).stream().map(specValue -> specValue.getSpecValueId()).filter(spec -> !insertList.stream().map(specValue -> specValue.getSpecValueId()).collect(Collectors.toList()).contains(spec)).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(delSpecValueIds)){
                    specValueMapper.deleteBatchIds(delSpecValueIds);
                }
                List<TycGoodsSku> goodsSkus = bo.getSkuAndSpec().getGoodsSkus();
                if (CollUtil.isEmpty(goodsSkus)) {
                    throw new BaseException("sku列表为空");
                }
                Map<String, Long> specValueCuidMap = insertList.stream().collect(Collectors.toMap(TycSpecValue::getSpecCuid, TycSpecValue::getSpecValueId));
                AtomicLong stockTotal = new AtomicLong(0);
                AtomicLong goodsPrice = new AtomicLong(100000000);
                goodsSkus.forEach(sku -> {
                    stockTotal.updateAndGet(sum -> sum+sku.getStockNum());
                    sku.setGoodsId(goods.getId());
                    sku.setStoreId(goods.getSId());
                    BigDecimal priceFalse = sku.getGoodsPriceFalse();
                    priceFalse = priceFalse.multiply(BigDecimal.TEN).multiply(BigDecimal.TEN);
                    sku.setGoodsPrice(priceFalse.longValue());
                    String[] split = sku.getSpecValueIds().split(",");
                    Set<String> goodsSkuIds = new TreeSet<>();
                    for (String s : split) {
                        Long cuid = specValueCuidMap.get(s);
                        if (ObjectUtil.isNull(cuid)) {
                            throw new BaseException("cuid找不到,{}", s);
                        }
                        goodsSkuIds.add(cuid.toString());
                    }
                    sku.setGoodsSkuId(CollUtil.join(goodsSkuIds, ","));
                    sku.setSpecValueIds(CollUtil.join(goodsSkuIds, ","));
                    if (sku.getGoodsPrice()< goodsPrice.get()){
                        goodsPrice.set(sku.getGoodsPrice());
                    }
                });
                //sku列表 批量更新或者插入
                flag = skuMapper.insertOrUpdateBatch(goodsSkus);
                //删除脏数据
                List<Long> delSkuIds = skuMapper.selectList(new LambdaQueryWrapper<TycGoodsSku>().eq(TycGoodsSku::getGoodsId, goods.getId())).stream().map(sku -> sku.getId()).filter(sku -> !goodsSkus.stream().map(sku1 -> sku1.getId()).collect(Collectors.toList()).contains(sku)).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(delSkuIds)){
                    skuMapper.deleteBatchIds(delSkuIds);
                }
                goods.setStockTotal(stockTotal.get());
                goods.setPrice(goodsPrice.get());
                baseMapper.updateById(goods);
            }

        }
        return flag;
    }

    @Override
    public GoodsVo queryGoodsById(Long id) {
        GoodsVo goodsVo = queryById(id);
        SkuAndSpec skuAndSpec = new SkuAndSpec();
        List<TycSpec> tycSpecs = specMapper.listSpecAndValueByGoodsId(goodsVo.getId());
        tycSpecs = Optional.ofNullable(tycSpecs).orElse(new ArrayList<>());
        tycSpecs.forEach(tycSpec -> {
            tycSpec.getSpecValues().forEach(specValue -> {
                specValue.setSpecCuid(specValue.getSpecValueId().toString());
            });
        });
        skuAndSpec.setSpecs(tycSpecs);
        LambdaQueryWrapper<TycGoodsSku> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TycGoodsSku::getGoodsId, goodsVo.getId());
        List<TycGoodsSku> tycGoodsSkus = skuMapper.selectList(lqw);
        tycGoodsSkus = Optional.of(tycGoodsSkus).orElse(new ArrayList<>());
        skuAndSpec.setGoodsSkus(tycGoodsSkus);
        goodsVo.setSkuAndSpec(skuAndSpec);
        return goodsVo;
    }
}
