package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;


/**
 * 商品规格组记录对象 tyc_spec
 *
 * @author chensq
 * @date 2023-04-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_spec")
public class TycSpec extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 规格组ID
     */
    @TableId(value = "spec_id")
    private Long specId;
    /**
     * 规格组名称
     */
    private String specName;
    /**
     * 商城ID
     */
    private Long storeId;
    /**
     * 商品ID
     */
    private Long goodsId;

    @TableField(exist = false)
    private List<TycSpecValue> specValues;
}
