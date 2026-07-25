package com.chensq.print.constants;

/**
 * 打印机工作状态常量
 */
public interface PrinterWorkStatusConstants {

    int INIT = -1;

    /**
     * 就绪
     */
    int READY = 0;

    /**
     * 打印中
     */
    int PRINTING = 1;

    /**
     * 缺纸
     */
    int LESS_PAPER = 2;

    /**
     * 过温
     */
    int HIGH_TEMP = 3;

    /**
     * 打印故障
     */
    int DEVICE_ERROR = 4;

}
