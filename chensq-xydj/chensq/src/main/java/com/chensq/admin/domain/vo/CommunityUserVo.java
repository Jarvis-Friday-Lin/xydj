package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.TycPayment;
import lombok.Data;

@Data
public class CommunityUserVo {
    @ExcelIgnore
    private Long id;
    @ExcelIgnore
    private Long cmyId;
    @ExcelProperty(value = "小区名称")
    private String cmyName;
    @ExcelIgnore
    private String ldNum;
    @ExcelProperty(value = "楼栋号")
    private String ldName;
    @ExcelProperty(value = "单元号")
    private String roomNum;
    @ExcelProperty(value = "客户名称")
    private String name;
    @ExcelProperty(value = "联系电话")
    private String phone;
    @ExcelProperty(value = "备注")
    private String remark;
    @ExcelIgnore
    private CommunityVo obj;

    @ExcelIgnore
    private TycPayment payment;
}
