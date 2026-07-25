package com.chensq.common.core.domain.model;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class XcxLoginBody {

    private String appid;

    private String code;

    @NotBlank(message = "{user.code.not.blank}")
    private String openCode;

    private String nickName;

    private String avatarUrl;

    private String gender;
}
