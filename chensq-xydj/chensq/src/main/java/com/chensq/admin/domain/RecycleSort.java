package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 回收分类对象 tyc_recycle_sort
 *
 * @author zzx
 * @date 2023-04-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_recycle_sort")
public class RecycleSort extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 序号
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 分类名称
     */
    private String classifyName;
    /**
     * 分类图标
     */
    private String classifyIcon;
    /**
     * 分类排序
     */
    private String calssifySort;
    /**
     * 分类价格
     */
    private BigDecimal price;
    /**
     * 单位
     */
    private String unit;
    /**
     * 备注
     */
    private String remark;

}
