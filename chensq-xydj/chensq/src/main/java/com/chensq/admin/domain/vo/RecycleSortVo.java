package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 回收分类视图对象 tyc_recycle_sort
 *
 * @author zzx
 * @date 2023-04-19
 */
@Data
@ExcelIgnoreUnannotated
public class RecycleSortVo {

    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    @ExcelProperty(value = "序号")
    private Long id;

    /**
     * 分类名称
     */
    @ExcelProperty(value = "分类名称")
    private String classifyName;

    /**
     * 分类图标
     */
    @ExcelProperty(value = "分类图标")
    private String classifyIcon;

    /**
     * 分类排序
     */
    @ExcelProperty(value = "分类排序")
    private String calssifySort;

    /**
     * 分类价格
     */
    @ExcelProperty(value = "分类价格")
    private BigDecimal price;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


}
