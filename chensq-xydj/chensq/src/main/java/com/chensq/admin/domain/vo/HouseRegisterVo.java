package com.chensq.admin.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 房屋登记视图对象 tyc_house_register
 *
 * @author zzx
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class HouseRegisterVo {

    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Long id;

    private Long userId;

    private Long communityId;

    /**
     * 小区名称
     */
    @ExcelProperty(value = "小区名称")
    private String homeName;

    /**
     * 房间号
     */
    @ExcelProperty(value = "房间号")
    private String homeNum;

    /**
     * 业主姓名
     */
    @ExcelProperty(value = "业主姓名")
    private String ownerName;

    /**
     * 电话
     */
    @ExcelProperty(value = "电话")
    private String phone;

    /**
     * 日期
     */
    @ExcelProperty(value = "日期")
    private String date;

    /**
     * 状态
     */
    private Integer status;
    private String img;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 原因
     */
    @ExcelProperty(value = "原因")
    private String reason;

    private CommunityVo communityVo;

}
