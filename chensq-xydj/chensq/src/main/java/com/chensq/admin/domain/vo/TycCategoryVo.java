package com.chensq.admin.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 分类视图对象 tyc_category
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class TycCategoryVo {

    private static final long serialVersionUID = 1L;

    /**
     * 分类id
     */
    @ExcelProperty(value = "分类id")
    private Long id;

    /**
     * key
     */
    @ExcelProperty(value = "key")
    private String keyStr;

    /**
     * value
     */
    @ExcelProperty(value = "value")
    private String valueStr;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;



    /**
     * 图片
     */
    @ExcelProperty(value = "图片")
    private String img;

    private Integer sort;
}
