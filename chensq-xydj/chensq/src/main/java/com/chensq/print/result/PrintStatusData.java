package com.chensq.print.result;

import lombok.Data;

/**
 * 打印请求状态
 */
@Data
public class PrintStatusData {

    /**
     * 状态 {@linkplain com.chensq.print.constants.PrintRequestStatusConstants}
     */
    private String status;

}
