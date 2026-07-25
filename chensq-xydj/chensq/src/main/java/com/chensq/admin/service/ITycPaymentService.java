package com.chensq.admin.service;

import com.chensq.admin.domain.TycPayment;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 物业缴费Service接口
 *
 * @author chensq
 * @date 2024-01-25
 */
public interface ITycPaymentService {

    /**
     * 查询物业缴费
     */
    TycPayment queryById(Long id);

    /**
     * 查询物业缴费列表
     */
    TableDataInfo<TycPayment> queryPageList(TycPayment bo, PageQuery pageQuery);

    /**
     * 查询物业缴费列表
     */
    List<TycPayment> queryList(TycPayment bo);

    /**
     * 新增物业缴费
     */
    Boolean insertByBo(TycPayment bo);

    /**
     * 修改物业缴费
     */
    Boolean updateByBo(TycPayment bo);

    /**
     * 校验并批量删除物业缴费信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    TycPayment byUserId(Long userId, int year);

    int addRecord(TycPayment bo);

    int delRecords(Long userId, String  id, int year);
}
