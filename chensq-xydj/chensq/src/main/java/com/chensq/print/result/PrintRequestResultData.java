package com.chensq.print.result;

import lombok.Data;

/**
 * 请求打印结果
 */
@Data
public class PrintRequestResultData {

    /**
     * 打印请求ID
     */
    private long printId;


    /**
     * 当前打印机队列长度
     */
    private Integer queueSize;


}
