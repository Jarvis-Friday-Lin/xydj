package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.co.FileList;
import com.chensq.admin.domain.co.StorePrint;
import com.chensq.common.core.domain.entity.SysDept;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 商户视图对象 tyc_store
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class StoreVo {

    private static final long serialVersionUID = 1L;

    /**
     * 商户id
     */
    @ExcelProperty(value = "商户id")
    private Long id;

    /**
     * 分类id
     */
    @ExcelProperty(value = "分类id")
    private Long categoryId;

    private Long deptId;

    private Long communityId;
    /**
     * 商户名称
     */
    @ExcelProperty(value = "商户名称")
    private String storeName;

    /**
     * 商户照片
     */
    @ExcelProperty(value = "商户照片")
    private String storeImg;

    /**
     * 商户概述
     */
    @ExcelProperty(value = "商户概述")
    private String storeDescription;

    /**
     * 商户电话
     */
    @ExcelProperty(value = "商户电话")
    private String phone;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 详细地址
     */
    @ExcelProperty(value = "详细地址")
    private String address;

    /**
     * 地址名称
     */
    @ExcelProperty(value = "地址名称")
    private String addressName;

    /**
     * 纬度
     */
    @ExcelProperty(value = "纬度")
    private BigDecimal latitude;

    /**
     * 经度
     */
    @ExcelProperty(value = "经度")
    private BigDecimal lonitude;

    private List<FileList> file;
    private List<StorePrint> printData;

    private SysDept dept;
}
