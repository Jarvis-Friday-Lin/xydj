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
import com.chensq.admin.domain.bo.TycStoreSettlementBo;
import com.chensq.admin.domain.vo.TycStoreSettlementVo;
import com.chensq.admin.domain.TycStoreSettlement;
import com.chensq.admin.mapper.TycStoreSettlementMapper;
import com.chensq.admin.service.ITycStoreSettlementService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 商家结算记录Service业务层处理
 *
 * @author chensq
 * @date 2023-06-04
 */
@RequiredArgsConstructor
@Service
public class TycStoreSettlementServiceImpl implements ITycStoreSettlementService {

    private final TycStoreSettlementMapper baseMapper;

    /**
     * 查询商家结算记录
     */
    @Override
    public TycStoreSettlementVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询商家结算记录列表
     */
    @Override
    public TableDataInfo<TycStoreSettlementVo> queryPageList(TycStoreSettlementBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycStoreSettlement> lqw = buildQueryWrapper(bo);
        Page<TycStoreSettlementVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询商家结算记录列表
     */
    @Override
    public List<TycStoreSettlementVo> queryList(TycStoreSettlementBo bo) {
        LambdaQueryWrapper<TycStoreSettlement> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TycStoreSettlement> buildQueryWrapper(TycStoreSettlementBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<TycStoreSettlement> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, TycStoreSettlement::getStoreId, bo.getStoreId());
        lqw.eq(StringUtils.isNotBlank(bo.getOrderIds()), TycStoreSettlement::getOrderIds, bo.getOrderIds());
        lqw.eq(bo.getAmount() != null, TycStoreSettlement::getAmount, bo.getAmount());
        lqw.eq(StringUtils.isNotBlank(bo.getSettlementType()), TycStoreSettlement::getSettlementType, bo.getSettlementType());
        lqw.like(StringUtils.isNotBlank(bo.getSettlementName()), TycStoreSettlement::getSettlementName, bo.getSettlementName());
        lqw.eq(StringUtils.isNotBlank(bo.getSettlementBank()), TycStoreSettlement::getSettlementBank, bo.getSettlementBank());
        lqw.eq(StringUtils.isNotBlank(bo.getSettlementBankCard()), TycStoreSettlement::getSettlementBankCard, bo.getSettlementBankCard());
        lqw.eq(StringUtils.isNotBlank(bo.getAlipayAccount()), TycStoreSettlement::getAlipayAccount, bo.getAlipayAccount());
        lqw.eq(StringUtils.isNotBlank(bo.getWechatNo()), TycStoreSettlement::getWechatNo, bo.getWechatNo());
        lqw.eq(StringUtils.isNotBlank(bo.getPaymentCode()), TycStoreSettlement::getPaymentCode, bo.getPaymentCode());
        lqw.eq(StringUtils.isNotBlank(bo.getAccountStatus()), TycStoreSettlement::getAccountStatus, bo.getAccountStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getSettlementProof()), TycStoreSettlement::getSettlementProof, bo.getSettlementProof());
        lqw.eq(bo.getSettlementTime() != null, TycStoreSettlement::getSettlementTime, bo.getSettlementTime());
        lqw.eq(bo.getAuditStatus() != null, TycStoreSettlement::getAuditStatus, bo.getAuditStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getRefusalReason()), TycStoreSettlement::getRefusalReason, bo.getRefusalReason());
        lqw.eq(bo.getAuditId() != null, TycStoreSettlement::getAuditId, bo.getAuditId());
        lqw.eq(bo.getAuditTime() != null, TycStoreSettlement::getAuditTime, bo.getAuditTime());
        lqw.eq(StringUtils.isNotBlank(bo.getMark()), TycStoreSettlement::getMark, bo.getMark());
        lqw.eq(StringUtils.isNotBlank(bo.getPlatformMark()), TycStoreSettlement::getPlatformMark, bo.getPlatformMark());
        return lqw;
    }

    /**
     * 新增商家结算记录
     */
    @Override
    public Boolean insertByBo(TycStoreSettlementBo bo) {
        TycStoreSettlement add = BeanUtil.toBean(bo, TycStoreSettlement.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改商家结算记录
     */
    @Override
    public Boolean updateByBo(TycStoreSettlementBo bo) {
        TycStoreSettlement update = BeanUtil.toBean(bo, TycStoreSettlement.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycStoreSettlement entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除商家结算记录
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
