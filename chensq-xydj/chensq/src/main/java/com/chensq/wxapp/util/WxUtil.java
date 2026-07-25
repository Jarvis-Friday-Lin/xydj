package com.chensq.wxapp.util;

import cn.hutool.core.lang.Dict;
import cn.hutool.http.HttpUtil;
import com.chensq.admin.config.properties.WxPayProperties;
import com.chensq.admin.constant.WxConstant;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.utils.JsonUtils;
import com.chensq.common.utils.StringUtils;
import com.chensq.common.utils.http.HttpUtils;
import com.chensq.common.utils.redis.RedisUtils;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@Data
@RequiredArgsConstructor
public class WxUtil {

    private final WxPayProperties properties;
    private final Config wxPayConfig;


    public String getToken() {
        String accessToken = RedisUtils.getCacheObject("WX_ACCESS_TOKEN");
        if (StringUtils.isNotBlank(accessToken)) {
            return accessToken;
        }
        String res = null;
        try {
            HashMap<String, Object> params = new HashMap<>();
            params.put("grant_type", "client_credential");
            params.put("appid", properties.getAppid());
            params.put("secret", properties.getSecret());
            res = HttpUtil.get(WxConstant.WX_TOKEN_URL, params, properties.getTimeout());
            log.debug("获取token，接口返回数据:{}", res);
            Dict dict = JsonUtils.parseMap(res);
            accessToken = dict.get("access_token").toString();
            if (StringUtils.isBlank(accessToken)) {
                throw new BaseException(res);
            }
        } catch (Exception e) {
            throw new BaseException("系统错误", e.getMessage());
        }
        RedisUtils.setCacheObject("WX_ACCESS_TOKEN", accessToken, Duration.ofHours(2L));
        return accessToken;
    }

    @NotNull
    public String getPhone(String code) {
        String res = null;
        String phone = null;
        try {
            HashMap<String, Object> params = new HashMap<>();
            params.put("code", code);
            String codeStr = JsonUtils.toJsonString(params);
//            res = HttpUtil.post(WX_PHONE_URL+getToken(), params, timeout);
            res = HttpUtils.sendPost(WxConstant.WX_PHONE_URL + getToken(), codeStr);
            log.debug("获取phone，接口返回数据:{}", res);
            Dict dict = JsonUtils.parseMap(res);
            Map phoneInfo = (Map) dict.get("phone_info");
            phone = phoneInfo.get("phoneNumber").toString();
            if (StringUtils.isBlank(phone)) {
                throw new BaseException(res);
            }
        } catch (Exception e) {
            throw new BaseException("系统错误", e.getMessage());
        }

        return phone;
    }

    @NotNull
    public String getOpenId(String code) {
        String res = null;
        String openid = null;
        try {
            HashMap<String, Object> params = new HashMap<>();
            params.put("appid", properties.getAppid());
            params.put("secret", properties.getSecret());
            params.put("js_code", code);
            params.put("grant_type", "authorization_code");
            res = HttpUtil.get(WxConstant.WX_OPENID_URL, params, properties.getTimeout());
            log.debug("获取openid，接口返回数据:{}", res);
            Dict dict = JsonUtils.parseMap(res);
            openid = dict.get("openid").toString();
            if (StringUtils.isBlank(openid)) {
                throw new BaseException(res);
            }
        } catch (Exception e) {
            throw new BaseException("系统错误", e.getMessage());
        }

        return openid;
    }

    public void getQrCode(String id,Integer num) {
        HashMap<String, Object> params = new HashMap<>();
        String res = null;
//        params.put("scene", "id=1663188660872151042&num="+num);
        params.put("scene", "id="+id+"&num="+num);
        //默认是主页，页面 page，例如 pages/index/index，根路径前不要填加 /，不能携带参数
        params.put("page", "pages/mall/goods");
        //默认是true，检查page 是否存在，为 true 时 page 必须是已经发布的小程序存在的页面（否则报错）；为 false 时允许小程序未发布或者 page 不存在， 但page 有数量上限（60000个）请勿滥用。
        params.put("check_path", false);
        //要打开的小程序版本。正式版为 "release"，体验版为 "trial"，开发版为 "develop"。默认是正式版。
        params.put("env_version", "release");
        //默认430，二维码的宽度，单位 px，最小 280px，最大 1280px
        params.put("width", 430);
        //自动配置线条颜色，如果颜色依然是黑色，则说明不建议配置主色调，默认 false
        params.put("auto_color", true);
        HashMap<String, Object> color = new HashMap<>();
        color.put("r", 0);
        color.put("g", 0);
        color.put("b", 0);
        color.put("is_hyaline", false);
        //默认是false，是否需要透明底色，为 true 时，生成透明底色的小程序
//        params.put("line_color",color);
        try {
            String codeStr = JsonUtils.toJsonString(params);
            String s = HttpUtil.toParams(params);
            log.info("query:{}", s);
            System.out.print("query");
            System.out.println(s);
            System.out.println(codeStr);
//            String post = HttpUtil.post(WxConstant.WX_PHONE_URL + getToken(), codeStr);
            FileOutputStream fos = new FileOutputStream("D:/demo/file/qrcode/"+id+"_"+num+".jpg");
            HttpUtils.sendPostResFile(WxConstant.WX_QRCODE_URL + getToken(), codeStr,fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static byte[] hex2Bytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] bytes = new byte[length];
        String hexDigits = "0123456789abcdef";
        for (int i = 0; i < length; i++) {
            int pos = i * 2; // 两个字符对应一个byte
            int h = hexDigits.indexOf(hexChars[pos]) << 4; // 注1
            int l = hexDigits.indexOf(hexChars[pos + 1]); // 注2
            if (h == -1 || l == -1) { // 非16进制字符
                return null;
            }
            bytes[i] = (byte) (h | l);
        }
        return bytes;
    }

    public String getPrePayId(Map<String, String> map) {
        try {
            HashMap<String, Object> params = new HashMap<>();
            HashMap<String, Object> amount = new HashMap<>();
            HashMap<String, Object> payer = new HashMap<>();
            params.put("mchid", properties.getMchId());
            params.put("appid", properties.getAppid());
            params.put("out_trade_no", map.get("tradeNo"));
            params.put("description", "商品描述--随便写的");
            payer.put("notify_url", properties.getNotifyUrl());
            amount.put("total", 1);
            amount.put("currency", "CNY");
            payer.put("openid", map.get("openId"));
            params.put("amount", amount);
            params.put("payer", payer);
            String codeStr = JsonUtils.toJsonString(params);
            log.debug("支付参数信息,{}", codeStr);
//            res = HttpUtil.post(WX_PHONE_URL+getToken(), params, timeout);
            String res = HttpUtils.sendPost(WxConstant.WX_PREPAY_URL, codeStr);
            log.debug("预支付返回信息:{}", res);
            Dict dict = JsonUtils.parseMap(res);
            String prepayId = dict.get("prepay_id").toString();
            if (StringUtils.isBlank(prepayId)) {
                throw new BaseException("获取预支付id接口报错");
            }
            return prepayId;
        } catch (Exception e) {
            return null;
        }
    }

    public String getPrePayId() {
        JsapiService service = new JsapiService.Builder().config(wxPayConfig).build();
        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(100);
        request.setAmount(amount);
        request.setAppid("wxa9d9651ae******");
        request.setMchid("190000****");
        request.setDescription("测试商品标题");
        request.setNotifyUrl("https://notify_url");
        request.setOutTradeNo("out_trade_no_001");
        Payer payer = new Payer();
        payer.setOpenid("oLTPCuN5a-nBD4rAL_fa********");
        request.setPayer(payer);
        PrepayResponse response = service.prepay(request);
        System.out.println(response.getPrepayId());
        return response.getPrepayId();
    }
}



