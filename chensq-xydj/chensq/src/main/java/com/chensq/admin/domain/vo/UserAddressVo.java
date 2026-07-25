package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.admin.domain.Community;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;


/**
 * 用户地址视图对象 tyc_user_address
 *
 * @author chensq
 * @date 2023-04-20
 */
@Data
@ExcelIgnoreUnannotated
public class UserAddressVo {

    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "")
    private Long id;

    /**
     * 用户_id
     */
    @ExcelProperty(value = "用户_id")
    private Long userId;

    private Long communityId;
    /**
     * 联系人
     */
    @ExcelProperty(value = "联系人")
    private String linkName;

    /**
     * 手机号
     */
    @ExcelProperty(value = "手机号")
    private String phone;

    /**
     * 性别
     */
    @ExcelProperty(value = "性别")
    private String sex;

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
     * 门牌号
     */
    @ExcelProperty(value = "门牌号")
    private String zoneName;

    /**
     * 地址标签
     */
    @ExcelProperty(value = "地址标签")
    private String type;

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


    private Community community;
}
