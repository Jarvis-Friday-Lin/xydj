package com.chensq.admin.domain.bo;

import com.chensq.admin.domain.co.PercentageInfo;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户运营业务对象 tyc_store_operate
 *
 * @author chensq
 * @date 2023-06-04
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class TycStoreOperateBo extends BaseEntity {

    /**
     * ID
     */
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
    private List<PercentageInfo> percentageList;

    /**
     * 分成
     */
    private BigDecimal percentage;


}
