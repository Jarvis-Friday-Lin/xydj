package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chensq.admin.domain.co.PercentageInfo;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户运营对象 tyc_store_operate
 *
 * @author chensq
 * @date 2023-06-04
 */
@Data
@TableName(value = "tyc_store_operate",autoResultMap = true)
public class TycStoreOperate{

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 商户id
     */
    private Long storeId;

    private Long categoryId;
    private String matchRule;

    /**
     * 分成列表
     */
    @TableField(value = "percentage_list",typeHandler = JacksonTypeHandler.class)
    private List<PercentageInfo> percentageList;
    /**
     * 分成
     */
    private BigDecimal percentage;

}
