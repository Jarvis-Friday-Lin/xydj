package com.chensq.web.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class OrderWxVo {
    private Long id;
    @NotNull
    private Long storeId;
//    private String address;
    @NotNull
    private Long addressId;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd hh:mm")
    private Date date;
}
