package com.chensq.print.constants;

import lombok.Data;

/**
 * 回调业务类型
 */
@Data
public class CallbackBizTypes {

    /**
     * 打印请求状态发生改变
     */
    int printRequestStateChanged = 5;

    /**
     * 打印机打印发生改变
     */
    int printerStatusChanged = 6;

}
