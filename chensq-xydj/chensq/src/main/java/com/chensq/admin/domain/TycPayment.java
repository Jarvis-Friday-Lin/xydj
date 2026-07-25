package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.co.PaymentRecords;
import com.chensq.admin.handle.PaymentTypeHandle;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;


/**
 * 物业缴费对象 tyc_payment
 *
 * @author chensq
 * @date 2024-01-25
 */
@Data
@TableName(value = "tyc_payment",autoResultMap = true)
public class TycPayment{

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 年份
     */
    private Integer year;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 缴费流水记录
     */
    @TableField(typeHandler = PaymentTypeHandle.class)
    private List<PaymentRecords> record;
    /**
     * 每月缴费金额记录
     */
    private String payMonth;
}
