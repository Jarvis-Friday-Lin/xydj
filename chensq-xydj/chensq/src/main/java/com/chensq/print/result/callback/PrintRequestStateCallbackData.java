package com.chensq.print.result.callback;

import lombok.Data;

/**
 * 回调打印结果
 */
@Data
public class PrintRequestStateCallbackData {

    /**
     * 打印ID
     */
    private long printId;

    /**
     * 状态 {@linkplain com.chensq.print.constants.PrintRequestStatusConstants}
     */
    private String status;

}
