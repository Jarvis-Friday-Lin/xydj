package com.chensq.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.UUID;
import com.chensq.admin.domain.co.PaymentRecords;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.chensq.admin.domain.TycPayment;
import com.chensq.admin.mapper.TycPaymentMapper;
import com.chensq.admin.service.ITycPaymentService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

/**
 * 物业缴费Service业务层处理
 *
 * @author chensq
 * @date 2024-01-25
 */
@RequiredArgsConstructor
@Service
public class TycPaymentServiceImpl implements ITycPaymentService {

    private final TycPaymentMapper baseMapper;

    /**
     * 查询物业缴费
     */
    @Override
    public TycPayment queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询物业缴费列表
     */
    @Override
    public TableDataInfo<TycPayment> queryPageList(TycPayment bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TycPayment> lqw = buildQueryWrapper(bo);
        Page<TycPayment> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询物业缴费列表
     */
    @Override
    public List<TycPayment> queryList(TycPayment bo) {
        LambdaQueryWrapper<TycPayment> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<TycPayment> buildQueryWrapper(TycPayment bo) {
        LambdaQueryWrapper<TycPayment> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getYear() != null, TycPayment::getYear, bo.getYear());
        lqw.eq(bo.getUserId() != null, TycPayment::getUserId, bo.getUserId());
        return lqw;
    }

    /**
     * 新增物业缴费
     */
    @Override
    public Boolean insertByBo(TycPayment bo) {
        validEntityBeforeSave(bo);
        boolean flag = baseMapper.insert(bo) > 0;
        if (flag) {
            bo.setId(bo.getId());
        }
        return flag;
    }

    /**
     * 修改物业缴费
     */
    @Override
    public Boolean updateByBo(TycPayment bo) {
        validEntityBeforeSave(bo);
        return baseMapper.updateById(bo) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(TycPayment entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除物业缴费
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public TycPayment byUserId(Long userId, int year) {
        LambdaQueryWrapper<TycPayment> lqw = new LambdaQueryWrapper<>();
        lqw.eq(TycPayment::getUserId, userId);
        lqw.eq(TycPayment::getYear,year);
        return baseMapper.selectOne(lqw);
    }

    @Override
    public int addRecord(TycPayment bo) {
        boolean insert = false;
        Integer year = bo.getYear();
        List<PaymentRecords> record = bo.getRecord();
        PaymentRecords paymentRecords = record.get(0);
        if (year == null){
            year = LocalDate.parse(paymentRecords.getPayDate()).getYear();
        }
        TycPayment tycPayments = byUserId(bo.getUserId(), year);
        if (tycPayments == null){
            insert = true;
            tycPayments = new TycPayment();
            tycPayments.setYear(year);
            tycPayments.setUserId(bo.getUserId());
        }
        List<PaymentRecords> record1 = tycPayments.getRecord();
        if (record1 == null){
           record1 = new ArrayList<>();
        }
        paymentRecords.setId(UUID.fastUUID().toString(true));
        record1.add(paymentRecords);
        tycPayments.setRecord(record1);
        if (insert){
            return baseMapper.insert(tycPayments);
        }else {
            return baseMapper.updateById(tycPayments);
        }
    }

    @Override
    public int delRecords(Long userId, String id, int year) {
        TycPayment tycPayment = byUserId(userId, year);
        int delIndex = -1;
        if (tycPayment != null){
            List<PaymentRecords> record = tycPayment.getRecord();
            if(CollUtil.isNotEmpty(record)){
                for (int i = 0; i < record.size(); i++) {
                    PaymentRecords paymentRecords = record.get(i);
                    if (id.equals(paymentRecords.getId())){
                        delIndex = i;
                    }
                }
                if (delIndex > -1){
                    record.remove(delIndex);
                    tycPayment.setRecord(record);
                    return baseMapper.updateById(tycPayment);
                }
            }
        }
        return 0;
    }
}
