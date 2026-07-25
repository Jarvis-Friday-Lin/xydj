package com.chensq.admin.constant;

/**
 * 微信常量信息
 *
 * @author chensq
 */
public interface WxConstant {

      String WX_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
      String WX_PHONE_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=";
      String WX_OPENID_URL = "https://api.weixin.qq.com/sns/jscode2session";
      String WX_QRCODE_URL = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=";
      String WX_PREPAY_URL = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";

    /**
     * 微信新老用户标识
     */
    Integer NEW_USER = 1;
    Integer OLD_USER = 0;

    /**
     * 微信用户信息返回名称
     */
    String WX_USER_INFO = "userInfo";
    String IS_NEW = "isNew";

    /**
     *  分类key标识
     */
    String STORE_CATEGORY_KEY = "store";
    String GOODS_CATEGORY_KEY = "goods_";
}
