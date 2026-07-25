package com.chensq.print.result;

import lombok.Data;

@Data
public class PrinterStatusResultData {

    /**
     * 在线状态 0/1
     */
    int onlineStatus;

    /**
     * 设备状态
     *
     * {@linkplain com.chensq.print.constants.PrinterWorkStatusConstants}
     */
    int workStatus;

    /**
     * 设备状态说明
     */
    String workStatusDesc;

}
