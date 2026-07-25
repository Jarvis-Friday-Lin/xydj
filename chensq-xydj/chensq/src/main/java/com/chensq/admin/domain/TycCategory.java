package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 分类对象 tyc_category
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_category")
public class TycCategory extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 分类id
     */
    @TableId(value = "id")
    private Long id;
    /**
     * key
     */
    private String keyStr;
    /**
     * value
     */
    private String valueStr;
    /**
     * 状态
     */
    private String status;
    /**
     * 备注
     */
    private String remark;
    /**
     * 图片
     */
    private String img;

    private Integer sort;

}
