package com.chensq.web.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.stream.CollectorUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.domain.TycOrderGoods;
import com.chensq.admin.domain.bo.TycOrderBo;
import com.chensq.admin.domain.bo.TycStoreSettlementBo;
import com.chensq.admin.domain.vo.TycOrderVo;
import com.chensq.admin.domain.vo.TycStoreSettlementVo;
import com.chensq.admin.mapper.TycOrderGoodsMapper;
import com.chensq.admin.service.IStoreService;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.admin.service.ITycStoreSettlementService;
import com.chensq.admin.utils.OrderPrintUtil;
import com.chensq.common.annotation.Log;
import com.chensq.common.annotation.RepeatSubmit;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.model.LoginUser;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import com.chensq.common.enums.BusinessType;
import com.chensq.common.helper.LoginHelper;
import com.chensq.common.utils.poi.ExcelUtil;
import com.chensq.common.utils.redis.RedisUtils;
import com.chensq.print.result.PrintRequestResultData;
import com.chensq.print.result.ResponseResult;
import com.chensq.web.controller.wx.WxPayController;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/order")
public class OrderController extends BaseController {

    private final ITycOrderService iOrderService;
    private final IStoreService storeService;
    private final TycOrderGoodsMapper orderGoodsMapper;

    private final WxPayController wxPay;

    private final ITycStoreSettlementService tycStoreSettlementService;

    private final OrderPrintUtil orderPrintUtil;
    /**
     * 查询订单列表
     */
    @GetMapping("/list")
    public TableDataInfo<TycOrderVo> listOrder(TycOrderBo bo, PageQuery pageQuery) {
//        return iOrderService.queryPageList(bo, pageQuery);
        TableDataInfo<TycOrderVo> orderPage = new TableDataInfo<>();
        if(LoginHelper.isAdmin() || LoginHelper.getLoginUser().getRolePermission().contains("admin")){
            orderPage = iOrderService.queryPageList(bo, pageQuery);
            List<TycOrderVo> orderList = orderPage.getRows();
            orderList.forEach(order -> {
                order.setStore(storeService.queryById(order.getStoreId()));
                order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
            });
            orderPage.setRows(orderList);
        }else {
            Long deptId = getLoginUser().getDeptId();
            assert deptId != null;
            bo.setId(deptId);
            orderPage = iOrderService.queryPageListAndStoreAndGoods(bo, pageQuery);
            if(CollUtil.isNotEmpty(orderPage.getRows())){
                List<TycOrderVo> orderList = orderPage.getRows();
                orderList.forEach(order -> {
                    order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
                });
                orderPage.setRows(orderList);
            }
        }

        return orderPage;
    }

    /**
     * 查询订单可结算列表
     */
    @GetMapping("/listOver")
    public TableDataInfo<TycOrderVo> listOrderOver(TycOrderBo bo, PageQuery pageQuery) {
//        return iOrderService.queryPageList(bo, pageQuery);
        TableDataInfo<TycOrderVo> orderPage = list(bo, pageQuery);
        List<TycOrderVo> rows = orderPage.getRows();
        if (CollUtil.isNotEmpty(rows)){
            TycStoreSettlementBo settlementBo = new TycStoreSettlementBo();
            settlementBo.setStoreId(bo.getStoreId());
            List<TycStoreSettlementVo> settlementVoList = tycStoreSettlementService.queryList(settlementBo);
            List<Long> orderIds = new ArrayList<>();
            for (TycStoreSettlementVo vo : settlementVoList) {
                List<Long> ids = Arrays.stream(vo.getOrderIds().split(",")).map(Long::valueOf).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(ids)){
                    orderIds.addAll(ids);
                }
            }
            List<TycOrderVo> collect = rows.stream().filter(row -> !orderIds.contains(row.getId())).collect(Collectors.toList());
            orderPage.setRows(collect);
        }
        return orderPage;
    }

    /**
     * 查询订单列表
     */
    @GetMapping
    public TableDataInfo<TycOrderVo> list(TycOrderBo bo, PageQuery pageQuery) {
        return iOrderService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出订单列表
     */
    @SaCheckPermission("admin:order:export")
    @Log(title = "订单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycOrderBo bo, HttpServletResponse response) {
        if(!LoginHelper.isAdmin()){
            bo.setId(getDeptId());
        }
        List<TycOrderVo> list = iOrderService.queryList(bo);
        ExcelUtil.exportExcel(list, "订单", TycOrderVo.class, response);
    }

    /**
     * 获取订单详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:order:query")
    @GetMapping("/{id}")
    public C<TycOrderVo> getInfo(@NotNull(message = "主键不能为空")
                                 @PathVariable Long id) {
        return C.ok(iOrderService.queryById(id));
    }

    /**
     * 获取订单详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:order:query")
    @GetMapping("/print/{id}")
    public C<List<ResponseResult<PrintRequestResultData>>> orderPrint(@NotNull(message = "主键不能为空")
                                 @PathVariable Long id) {
        TycOrderVo order = iOrderService.queryAndInfoById(id);
        return C.ok(orderPrintUtil.print(order));
    }

    /**
     * 新增订单
     */
    @SaCheckPermission("admin:order:add")
    @Log(title = "订单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody TycOrderBo bo) {
        return toAjax(iOrderService.insertByBo(bo));
    }

    /**
     * 修改订单
     */
    @SaCheckPermission("admin:order:edit")
    @Log(title = "订单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycOrderBo bo) {
        return toAjax(iOrderService.updateByBo(bo));
    }

    /**
     * 删除订单
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:order:remove")
    @Log(title = "订单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iOrderService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 获取订单详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("admin:order:query")
    @GetMapping("/storeAndGoods/{id}")
    public C<TycOrderVo> getInfoAndStore(@NotNull(message = "主键不能为空")
                                         @PathVariable Long id) {
        TycOrderVo order = iOrderService.queryById(id);
        order.setStore(storeService.queryById(order.getStoreId()));
        order.setOrderGoodsList(orderGoodsMapper.selectList(new QueryWrapper<TycOrderGoods>().lambda().eq(TycOrderGoods::getOrderId, order.getId())));
        return C.ok(order);
    }

    /**
     * 退款是否同意
     *
     * @param id 主键
     */
//    @SaCheckPermission("admin:order:query")
    @GetMapping("/refund")
    public C<Void> refundOrder(@NotNull(message = "主键不能为空") Long id,@NotNull String flag) {
        TycOrderVo orderVo = iOrderService.queryById(id);
        assert orderVo != null;
        TycOrder order = new TycOrder();
        BeanUtil.copyProperties(orderVo,order);
        if("success".equals(flag)){
            if(RedisUtils.hasKey("tyc_refundOrder_" + order.getId())){
                return C.ok("正在退款...");
            }
            wxPay.Refund(order);
        }else if("fail".equals(flag)){
            iOrderService.refundOrder(id,"5");
        }else {
            return C.fail();
        }
        return C.ok();
    }
}
