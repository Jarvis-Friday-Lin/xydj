package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import java.util.List;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.co.PercentageInfo;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 商户运营视图对象 tyc_store_operate
 *
 * @author chensq
 * @date 2023-06-04
 */
@Data
@ExcelIgnoreUnannotated
public class TycStoreOperateVo {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    private Long categoryId;
    private String matchRule;
    /**
     * 商户id
     */
    @ExcelProperty(value = "商户id")
    private Long storeId;

    /**
     * 分成列表
     */
    @ExcelProperty(value = "分成列表")
    private List<PercentageInfo> percentageList;

    /**
     * 分成
     */
    @ExcelProperty(value = "分成")
    private BigDecimal percentage;

    private StoreVo store;
    private TycCategoryVo category;
}
