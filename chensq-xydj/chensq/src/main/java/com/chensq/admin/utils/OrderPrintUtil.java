package com.chensq.admin.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.TycOrderGoods;
import com.chensq.admin.domain.co.StorePrint;
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.service.IStoreService;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.common.utils.JsonUtils;
import com.chensq.common.utils.StringUtils;
import com.chensq.print.param.PrintParam;
import com.chensq.print.param.PrinterAddParam;
import com.chensq.print.result.PrintRequestResultData;
import com.chensq.print.result.PrinterAddResultData;
import com.chensq.print.result.ResponseResult;
import com.chensq.print.util.DaQuApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class OrderPrintUtil {

    @Resource
    private DaQuApi daQuApi;

    @Resource
    private IStoreService iStoreService;

    public List<ResponseResult<PrintRequestResultData>> print(TycOrderVo order){
        List<ResponseResult<PrintRequestResultData>> res = new ArrayList<>();
        if (order == null) return res;
        if (CollUtil.isEmpty(order.getStore().getPrintData())) return res;
        Charset utf8Charset = Charset.forName("UTF-8");
        String orderType = order.getOrderType();
        String title = "";
        if ("0".equals(orderType)) {
            title = "配送订单";
        }
        if ("1".equals(orderType)) {
            title = "到店订单";
        }
        if ("2".equals(orderType)) {
            title = "点餐订单";
        }

        PrintParam printParam = new PrintParam();
//        内容模板
        StringBuilder c = new StringBuilder("<C><font# bolder=1 height=2 width=2>" + title + "</font#></C><BR>\n" +
            "<C>*" + order.getStore().getStoreName() + "*</C><BR>\n");
        if (StringUtils.isNotBlank(order.getRemark())){
            c.append("<C>--------------备注--------------</C><BR>\n<LEFT><font# bolder=0 height=2 width=1>")
                .append(order.getRemark()).append("</font#></LEFT><BR>\n")
                .append("<C>-------------------------------</C><BR>\n");
        }
        c.append("<LEFT>商品                  数量  价格</LEFT><BR>\n");
        if (CollUtil.isNotEmpty(order.getOrderGoodsList())){
            for (TycOrderGoods goods : order.getOrderGoodsList()) {
                c.append(getRow(goods.getGoodsName(), "×" + goods.getTotalNum() + "  " + goods.getTotalPrice() / 100.0));
            }
        }
        c.append("<C>--------------------------------</C><BR>\n");
        c.append(getRow("总计", String.valueOf(order.getTotalAmount() / 100.0),1,1,1));
        c.append(getRow("实际付款", String.valueOf(order.getRealPayAmount() / 100.0) ,1,1,1));
        c.append("<C>--------------------------------</C><BR>\n");
        if ("0".equals(orderType)) {
            String zone = "(" + order.getLinkZoneName() + ")";
            c.append("<LEFT>").append(order.getLinkAddress()).append(zone).append("</LEFT><BR>\n");
            c.append("<LEFT>").append(order.getLinkName()).append(" ").append(order.getLinkPhone()).append("</LEFT><BR>\n");
        }
        if ("1".equals(orderType)) {
            c.append(getRow("预约时间", DateUtil.format(order.getReservationTime(),"MM-dd HH:mm:ss"),0,1,1));
            c.append(getRow("预约电话", order.getLinkPhone(),1,2,1));
        }
        if ("2".equals(orderType)) {
            c.append("<C><font# bolder=1 height=2 width=2>").append("桌号: ").append(order.getLinkZoneName()).append("</font#></C><BR>\n");
        }
        c.append("<C>--------------------------------</C><BR>\n");
        c.append(getRow("订单号", order.getId().toString(),0,1,1));
        c.append(getRow("下单时间", DateUtil.format(order.getCreateTime(),"MM-dd HH:mm:ss"),0,1,1));
        printParam.setContent(c.toString());
        String jsonString = JsonUtils.toJsonString(order.getStore().getPrintData());
        List<StorePrint> storePrint = JsonUtils.parseArray(jsonString, StorePrint.class);
        for (StorePrint print :storePrint) {
            if (print.getStatus() == 1){
                printParam.setSn(print.getSnNum());
                printParam.setVoicePlayTimes(1);
                printParam.setVoice("4");
                ResponseResult<PrintRequestResultData> responseResult = daQuApi.print(printParam);
                if (responseResult.getCode().equals("31414")){
                    List<PrinterAddParam> printerList = new ArrayList<PrinterAddParam>();
                    PrinterAddParam printer1 = new PrinterAddParam();
                    printer1.setSn(print.getSnNum());
                    printer1.setKey(print.getKey());
                    printer1.setName(UUID.fastUUID().toString(true));
                    printerList.add(printer1);
                    ResponseResult<PrinterAddResultData> responseResult2 = daQuApi.addPrinterBatch(printerList);
                    if (responseResult2.getCode().equals("0")){
                        responseResult = daQuApi.print(printParam);
                    }
                }
                res.add(responseResult);
                log.info("订单信息：{} \n 订单打印结果:{}",order,responseResult);
            }
        }
        return res;
    }

    private String getRow(String str1,String str2){
        return getRow(str1, str2, 0, 2, 1);
    }
    private String getRow(String str1,String str2, int b,int h, int w){
        int str1Length = getStrLength(str1);
        int str2Length = getStrLength(str2);

        if (str1Length+str2Length < 32){
            int spaceNum = 31-str1Length-str2Length;
            String space = "";
            for (int i = 0; i < spaceNum; i++) {
                space += " ";
            }
            return "<LEFT><font# bolder="+b+" height="+h+" width="+w+">"+str1+space+str2+"</font#></LEFT><BR>\n";
        }else {
            return "<LEFT>"+str1+str2+"</LEFT><BR>\n";
        }
    }

    private int getStrLength(String str){
        char[] charArray = str.toCharArray();
        int length = 0;
        for (char c : charArray) {
            if((c >= 0x0391 && c <= 0xFFE5))
                length += 2;
            else
                length +=1;
        }
        return length;
    }
}
