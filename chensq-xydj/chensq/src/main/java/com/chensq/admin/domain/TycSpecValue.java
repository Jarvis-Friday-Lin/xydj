package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 商品规格值记录对象 tyc_spec_value
 *
 * @author chensq
 * @date 2023-04-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_spec_value")
public class TycSpecValue extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 规格值ID
     */
    @TableId(value = "spec_value_id",type = IdType.AUTO)
    private Long specValueId;
    /**
     * 规格值
     */
    private String specValue;
    /**
     * 规格组ID
     */
    private Long specId;

    private Long goodsId;

    @TableField(exist = false)
    private String specCuid;

}
