package com.chensq.print.constants;

/**
 * 小票请求处理结果
 */
public interface PrintRequestStatusConstants {

    /**
     * 待打印
     */
    int WAITING = 0;


    /**
     * 打印中
     */
    int BEGIN = 1;

    /**
     * 成功
     */
    int SUCCESS = 2;

    /**
     * 失败
     */
    int FAILURE = 3;

    /**
     * 已取消
     */
    int CANCELED = 4;

}
