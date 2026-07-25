package com.chensq.admin.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.chensq.admin.convert.Price2ExcelConvert;
import com.chensq.admin.convert.PriceExcelConvert;
import com.chensq.admin.convert.StoreExcelConvert;
import com.chensq.admin.domain.TycOrderGoods;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.chensq.common.annotation.ExcelDictFormat;
import com.chensq.common.convert.ExcelDictConvert;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;


/**
 * 订单视图对象 tyc_order
 *
 * @author chensq
 * @date 2023-04-28
 */
@Data
@ExcelIgnoreUnannotated
@HeadStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)//表头样式
@ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)//内容样式
public class TycOrderVo {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelProperty(value = "订单号")
    private Long id;


    @ExcelProperty(value = "商店名称",converter = StoreExcelConvert.class)
    private StoreVo store;

    /**
     * 商店id
     */
    @ExcelIgnore
    private Long storeId;

    /**
     * 用户id
     */
    @ExcelProperty(value = "用户id")
    private Long userId;

    /**
     * 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败
     */
    @ExcelProperty(value = "订单状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "0=待支付,1=已支付,2=已完成,3=已取消,4=退款申请,5=退款失败,6=退款异常,7=已退款")
    private String orderStatus;

    /**
     * 收货人姓名
     */
    private String linkName;

    /**
     * 收货人手机号
     */
    private String linkPhone;

    /**
     * 收货人地址
     */
    private String linkAddress;

    /**
     * 收货人详细楼栋门牌号
     */
    private String linkZoneName;

    @ExcelProperty(value = "订单类型",converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "0=外卖,1=到店,2=点餐")
    private String orderType;
    /**
     * 支付方式(1微信)
     */
    @ExcelProperty(value = "支付方式", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "1=微信,2=未知")
    private String payType;

    /**
     * 商品总价
     */
    @ExcelProperty(value = "商品总价",converter = PriceExcelConvert.class)
    private Long totalAmount;

    /**
     * 商品总数量
     */
    private Long totalGoods;

    /**
     * 实付金额
     */
    @ExcelProperty(value = "实付金额",converter = Price2ExcelConvert.class)
    private Integer realPayAmount;

    /**
     * 微信支付交易号
     */
    @ExcelProperty(value = "微信支付交易号")
    private String transactionId;

    /**
     * 是否已评价(0否 1是)
     */
    private String isComment;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 预约时间
     */
    private Date reservationTime;

    /**
     * 付款时间
     */
    @ExcelProperty(value = "付款时间")
    private Date payTime;

    /**
     * 买家备注
     */
    @ExcelProperty(value = "买家备注")
    private String remark;
    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 取消时间
     */
    private Date cancelTime;

    //退款理由
    private String refundReason;


    @ExcelIgnore
    List<TycOrderGoods> orderGoodsList;

}
