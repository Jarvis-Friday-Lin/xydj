package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 广告视图对象 tyc_advert
 *
 * @author chensq
 * @date 2023-05-30
 */
@Data
@ExcelIgnoreUnannotated
public class TycAdvertVo {

    private static final long serialVersionUID = 1L;

    /**
     * 广告id
     */
    @ExcelProperty(value = "广告id")
    private Long id;

    /**
     * 广告key
     */
    @ExcelProperty(value = "广告key")
    private String keyStr;

    /**
     * 图片名称
     */
    @ExcelProperty(value = "图片名称")
    private String imgName;

    /**
     * 图片地址
     */
    @ExcelProperty(value = "图片地址")
    private String imgUrl;

    /**
     * 链接地址
     */
    @ExcelProperty(value = "链接地址")
    private String link;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_yes_no")
    private String status;

    /**
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Long sort;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


}
