package com.chensq.print.util;


import com.chensq.print.param.PrintParam;
import com.chensq.print.param.PrintStatusQueryParam;
import com.chensq.print.param.PrinterAddParam;
import com.chensq.print.param.SnParam;
import com.chensq.print.result.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class DaQuApi {

    @Resource
    private DaQuRequestUtils daQuRequestUtils;

    private static String API_PREFIX = "https://printer.juhesaas.com/openapi";

    /**
     * 4、批量添加打印机
     */
    public ResponseResult<PrinterAddResultData> addPrinterBatch(List<PrinterAddParam> printerList) {
        String url = API_PREFIX + "/addPrinter";
        return daQuRequestUtils.post(url, printerList, new ParameterizedTypeReference<ResponseResult<PrinterAddResultData>>() {
        });
    }

    /**
     * 9、查询设备状态
     */
    public ResponseResult<PrinterStatusResultData> getDeviceStatus(String sn) {
        return daQuRequestUtils.post(API_PREFIX + "/getDeviceStatus", new SnParam(sn), new ParameterizedTypeReference<ResponseResult<PrinterStatusResultData>>() {
        });
    }

    /**
     * 1、请求打印
     */
    public ResponseResult<PrintRequestResultData> print(PrintParam printParam) {
        return daQuRequestUtils.post(API_PREFIX + "/print", printParam, new ParameterizedTypeReference<ResponseResult<PrintRequestResultData>>() {
        });
    }

    /**
     * 查询小票打印结果
     */
    public ResponseResult<PrintStatusData> getPrintStatus(PrintStatusQueryParam printStatusQueryParam) {
        return daQuRequestUtils.post(API_PREFIX + "/getPrintStatus", printStatusQueryParam, new ParameterizedTypeReference<ResponseResult<PrintStatusData>>() {
        });
    }

    /**
     * 6、解绑打印机
     */
    public ResponseResult<PrinterUnbindResultData> unbind(List<String> snList) {
        return daQuRequestUtils.post(API_PREFIX + "/delPrinter", snList, new ParameterizedTypeReference<ResponseResult<PrinterUnbindResultData>>() {
        });
    }

}
