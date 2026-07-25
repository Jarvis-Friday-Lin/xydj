package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.chensq.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 房屋登记对象 tyc_house_register
 *
 * @author zzx
 * @date 2023-04-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_house_register")
public class HouseRegister extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     *
     */
    @TableId(value = "id")
    private Long id;

    private Long userId;

    private Long communityId;
    /**
     * 小区名称
     */
    private String homeName;
    /**
     * 房间号
     */
    private String homeNum;
    /**
     * 业主姓名
     */
    private String ownerName;
    /**
     * 电话
     */
    private String phone;
    /**
     * 日期
     */
    private String date;
    /**
     * 状态
     */
    private Integer status;
    private String img;
    /**
     * 备注
     */
    private String remark;
    /**
     * 原因
     */
    private String reason;

}
