package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.chensq.admin.config.properties.WxPayProperties;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.bo.TycOrderBo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.service.*;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.model.XcxLoginUser;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.utils.JsonUtils;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.redis.RedisUtils;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.exception.HttpException;
import com.wechat.pay.java.core.exception.MalformedMessageException;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.wechat.pay.java.core.notification.RequestParam;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/pay")
public class WxPayController extends BaseController {

    private final Config wxPayConfig;
    private final WxPayProperties properties;
    private final ITycOrderService orderService;


    @PostMapping
    public C<PrepayWithRequestPaymentResponse> wxPay(@RequestBody @NotNull Long tradeNo) {
        TycOrderVo orderVo = orderService.queryById(tradeNo);
        JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(wxPayConfig).build();
        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(Integer.valueOf(orderVo.getTotalAmount().toString()));
//        amount.setTotal(1);
        request.setAmount(amount);
        request.setAppid(properties.getAppid());
        request.setMchid(properties.getMchId());
        request.setDescription("订单号"+orderVo.getId());
        request.setNotifyUrl(properties.getNotifyUrl());
//        request.setNotifyUrl("https://4d51-112-49-182-33.ngrok-free.app/wx/pay/callBack");
        log.info("付款回调地址：=======》{}",properties.getNotifyUrl());
        request.setOutTradeNo(orderVo.getId().toString());
//        request.setOutTradeNo(IdUtil.simpleUUID());
        Payer payer = new Payer();
        XcxLoginUser loginUser = (XcxLoginUser) getLoginUser();
        if (ObjectUtil.isNull(loginUser) || StringUtils.isBlank(loginUser.getOpenid())) {
            throw new BaseException("openId获取失败");
        }
        log.debug("小程序openId：{}", loginUser);
        payer.setOpenid(loginUser.getOpenid());
        request.setPayer(payer);
        PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);
        log.debug("支付接口返回信息:{}", response);

        return C.ok(response);
    }

    @SaIgnore
    @PostMapping("/callBack")
    public Map<String,String > wxPayCallback(HttpServletRequest request) {

        Map<String,String> result = new HashMap<>();
        // 构造 RequestParam
        try {
//            request.setCharacterEncoding("UTF-8");
            ServletInputStream stream = request.getInputStream();;
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream,"UTF-8"));
            StringBuffer requestBody = new StringBuffer();
            String line = null;
            while ((line = reader.readLine()) != null){
                requestBody.append(line);
            }
            String body = requestBody.toString();
            body = URLDecoder.decode(body, StandardCharsets.UTF_8);
            log.info("回调请求体数据：{}",body);
            RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(request.getHeader("Wechatpay-Serial"))
                .nonce(request.getHeader("Wechatpay-Nonce"))
                .signature(request.getHeader("Wechatpay-Signature"))
                .timestamp(request.getHeader("Wechatpay-Timestamp"))
                .signType(request.getHeader("Wechatpay-Signature-Type"))
                .body(requestBody.toString())
                .build();
            NotificationParser parser = new NotificationParser((NotificationConfig)wxPayConfig);
//            Transaction transaction = parser.parse(requestParam, Transaction.class);
//            log.info("支付解析解构:{}",transaction);
            Map map = JsonUtils.parseObject(body, Map.class);
            String eventType = (String) map.get("event_type");
            if (eventType.contains("TRANSACTION")){
                callResolver(parser.parse(requestParam, Transaction.class));
            }else if(eventType.contains("REFUND")){
                callResolver(parser.parse(requestParam, RefundNotification.class));
            }
            result.put("code","SUCCESS");
//            callResolver(transaction);
        } catch (IOException e) {
            log.error("小程序支付通知============异常={}，{}",e.getCause(),e.getMessage());
            result.put("code","FAIL");
        }
        result.put("code","SUCCESS");
        return result;
    }

    //退款
    public void Refund(TycOrder order){
        // 初始化服务
        RefundService service = new RefundService.Builder().config(wxPayConfig).build();
        // ... 调用接口
        try {
//            Refund response = create();
            CreateRequest request = new CreateRequest();
            //子商户号 普通商户不允许传sub_mch_id
//            request.setSubMchid(properties.getMchId());
            //原因
            request.setReason(order.getRefundReason());
            //退款单号
            request.setOutRefundNo(order.getId().toString());
            //微信支付订单号
            request.setTransactionId(order.getTransactionId());
            //回调地址
            request.setNotifyUrl(properties.getNotifyUrl());
            //金额信息
            AmountReq amount = new AmountReq();
            Integer realPayAmount = order.getRealPayAmount();
            amount.setRefund(Long.valueOf(realPayAmount.toString()));
            //原支付交易的订单总金额
//            amount.setTotal(order.getTotalAmount());
            amount.setTotal(Long.valueOf(realPayAmount.toString()));
            amount.setCurrency("CNY");
            //退款金额.
            request.setAmount(amount);
            Refund response = service.create(request);
            RedisUtils.setCacheObject("tyc_refundOrder_"+order.getId(),1);
            log.debug("退款接口返回信息:{}", response);
        } catch (HttpException e) { // 发送HTTP请求失败
            // 调用e.getHttpRequest()获取请求打印日志或上报监控，更多方法见HttpException定义
            e.getHttpRequest();
            log.error("HttpException:{}",e.getHttpRequest());
        } catch (ServiceException e) { // 服务返回状态小于200或大于等于300，例如500
            // 调用e.getResponseBody()获取返回体打印日志或上报监控，更多方法见ServiceException定义
            e.getResponseBody();
            log.error("ServiceException:{}",e.getResponseBody());
        } catch (MalformedMessageException e) { // 服务返回成功，返回体类型不合法，或者解析返回体失败
            // 调用e.getMessage()获取信息打印日志或上报监控，更多方法见MalformedMessageException定义
            log.error("MalformedMessageException:{}",e.getMessage());
        }
    }

    private void callResolver(Transaction transaction){
        log.info("退款解析解构:{}",transaction);
        String state = transaction.getTradeState().toString();
        switch (state) {
            case "SUCCESS":
                //支付成功\
                TycOrder order = new TycOrder();
                order.setId(Long.valueOf(transaction.getOutTradeNo()));
                order.setOrderStatus("0");
                order.setRealPayAmount(transaction.getAmount().getPayerTotal());
                order.setTransactionId(transaction.getTransactionId());
                orderService.orderComplete(order);
                break;
            case "REFUND":
                //退款
                log.info("退款");
                break;
//                case "NOTPAY":
//                    //未支付
//                    break;
            case "CLOSED":
                //已关闭
                break;
            case "PAYERROR":
                //支付失败(其他原因，如银行返回失败)
                break;
            default:
        }
    }

    private void callResolver(RefundNotification refund){
        log.info("退款解析解构:{}",refund);
        String  status = refund.getRefundStatus().toString();
        switch (status) {
            case "SUCCESS":
                //退款成功
                orderService.refundOrder(Long.valueOf(refund.getOutRefundNo()),"7");
                break;
            case "CLOSE":
                //关闭
                log.info("退款关闭");
                break;
//                case "NOTPAY":
//                    //未支付
//                    break;
            case "ABNORMAL":
                orderService.refundOrder(Long.valueOf(refund.getOutRefundNo()),"6");
                //退款异常，退款到银行发现用户的卡作废或者冻结了，导致原路退款银行卡失败，可前往【服务商平台—>交易中心】，手动处理此笔退款
                break;
            default:
        }
    }
}
