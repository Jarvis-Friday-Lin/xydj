package com.chensq.admin.domain.vo;

import com.chensq.common.core.domain.entity.SysDept;
import lombok.Data;

import java.util.Date;

@Data
public class WxUserVo {
    private Long id;

    private String nickName;

    private String avatarUrl;

    private String sex;
    private String phonenumber;

    private String openId;

    private String status;

    private Integer type;
    private Long deptId;
    private SysDept dept;

    private Date createTime;
}
