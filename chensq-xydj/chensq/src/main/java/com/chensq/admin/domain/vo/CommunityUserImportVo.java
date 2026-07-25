package com.chensq.admin.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class CommunityUserImportVo implements Serializable {
    private static final long serialVersionUID = 1L;
    @ExcelProperty(value = "小区名称")
    private String cmyName;
    @ExcelProperty(value = "楼栋号")
    private String ldNum;
    @ExcelProperty(value = "单元号")
    private String roomNum;
    @ExcelProperty(value = "客户名称")
    private String name;
    @ExcelProperty(value = "联系方式")
    private String phone;
    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelIgnore
    private Long cmyId;
}
