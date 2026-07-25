package com.chensq.print.result.callback;

import lombok.Data;

/**
 * 回调结果
 */
@Data
public class CallbackResult {

    /**
     * 回调业务类型
     * {@linkplain com.chensq.print.constants.CallbackBizTypes}
     */
    private int type;

    /**
     * 回调时间(unix timestamp 秒)
     */
    private long rtime;


    /**
     * 业务json string
     */
    private String data;

}
