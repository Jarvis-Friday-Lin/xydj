package com.chensq.admin.domain;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("tyc_community_user")
public class CommunityUser {
    private Long id;
    private Long cmyId;
    private String ldNum;
    private String roomNum;
    private String name;
    private String phone;
    private String remark;
}
