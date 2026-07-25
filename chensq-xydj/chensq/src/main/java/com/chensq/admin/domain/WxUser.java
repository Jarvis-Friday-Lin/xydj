package com.chensq.admin.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chensq.common.annotation.Sensitive;
import com.chensq.common.core.domain.BaseEntity;
import com.chensq.common.enums.SensitiveStrategy;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("tyc_wx_user")
public class WxUser extends BaseEntity {

    /**
     * 用户ID
     */
    @TableId(value = "id")
    private Long id;

    private String nickName;

    private String avatarUrl;

    @TableField("gender")
    private String sex;

    /**
     * 手机号码
     */
    @Sensitive(strategy = SensitiveStrategy.PHONE)
    private String phonenumber;

    private String openId;

    private String status;

    private Integer type;
    private Long deptId;
}
