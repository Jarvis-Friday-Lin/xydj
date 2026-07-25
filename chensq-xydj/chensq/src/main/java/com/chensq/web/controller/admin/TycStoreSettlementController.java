package com.chensq.web.controller.admin;

import java.util.Date;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.chensq.admin.domain.TycOrder;
import com.chensq.admin.service.ITycOrderService;
import com.chensq.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.chensq.common.annotation.RepeatSubmit;
import com.chensq.common.annotation.Log;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import com.chensq.common.enums.BusinessType;
import com.chensq.common.utils.poi.ExcelUtil;
import com.chensq.admin.domain.vo.TycStoreSettlementVo;
import com.chensq.admin.domain.bo.TycStoreSettlementBo;
import com.chensq.admin.service.ITycStoreSettlementService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 商家结算记录
 *
 * @author chensq
 * @date 2023-06-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/storeSettlement")
public class TycStoreSettlementController extends BaseController {

    private final ITycStoreSettlementService iTycStoreSettlementService;
    private final ITycOrderService orderService;
    /**
     * 查询商家结算记录列表
     */
    @SaCheckPermission("admin:storeSettlement:list")
    @GetMapping("/list")
    public TableDataInfo<TycStoreSettlementVo> list(TycStoreSettlementBo bo, PageQuery pageQuery) {
        return iTycStoreSettlementService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出商家结算记录列表
     */
    @SaCheckPermission("admin:storeSettlement:export")
    @Log(title = "商家结算记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(TycStoreSettlementBo bo, HttpServletResponse response) {
        List<TycStoreSettlementVo> list = iTycStoreSettlementService.queryList(bo);
        ExcelUtil.exportExcel(list, "商家结算记录", TycStoreSettlementVo.class, response);
    }

    /**
     * 获取商家结算记录详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:storeSettlement:query")
    @GetMapping("/{id}")
    public C<TycStoreSettlementVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iTycStoreSettlementService.queryById(id));
    }

    /**
     * 新增商家结算记录
     */
    @SaCheckPermission("admin:storeSettlement:add")
    @Log(title = "商家结算记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody TycStoreSettlementBo bo) {
        bo.setSettlementName(getUsername());
        if(StringUtils.isBlank(bo.getOrderIds())){
            return C.fail("订单列表为空");
        }
        List<Long> ids = Arrays.stream(bo.getOrderIds().split(",")).map(Long::valueOf).collect(Collectors.toList());
        List<TycOrder> tycOrders = orderService.queryByIds(ids);
        tycOrders = tycOrders.stream().filter(order -> "2".equals(order.getOrderStatus())).collect(Collectors.toList());
        if (tycOrders.size() != ids.size()){
            return C.fail();
        }
        return toAjax(iTycStoreSettlementService.insertByBo(bo));
    }

    /**
     * 修改商家结算记录
     */
    @SaCheckPermission("admin:storeSettlement:edit")
    @Log(title = "商家结算记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody TycStoreSettlementBo bo) {
        return toAjax(iTycStoreSettlementService.updateByBo(bo));
    }

    /**
     * 删除商家结算记录
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:storeSettlement:remove")
    @Log(title = "商家结算记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iTycStoreSettlementService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 结算
     *
     */
    @Log(title = "商家结算记录", businessType = BusinessType.DELETE)
    @PostMapping("/close")
    public C<Void> remove(@RequestBody TycStoreSettlementBo bo) {
        if(StringUtils.isBlank(bo.getOrderIds())){
            return C.fail("订单列表为空");
        }
        List<Long> ids = Arrays.stream(bo.getOrderIds().split(",")).map(Long::valueOf).collect(Collectors.toList());
        List<TycOrder> tycOrders = orderService.queryByIds(ids);
        tycOrders = tycOrders.stream().filter(order -> "2".equals(order.getOrderStatus())).collect(Collectors.toList());
        if (tycOrders.size() != ids.size()){
            return C.fail();
        }
        orderService.changeOrderStatusByIds( ids,"8");
        TycStoreSettlementBo b = new TycStoreSettlementBo();

        b.setId(bo.getId());
        b.setAuditStatus(bo.getAuditStatus());
        b.setSettlementProof(bo.getSettlementProof());
        b.setRefusalReason(bo.getRefusalReason());
        b.setPlatformMark(bo.getPlatformMark());
        b.setAuditTime(new Date());
        b.setAuditId(getUserId());
        if (b.getAuditStatus() == 1 && StringUtils.isNoneBlank(b.getSettlementProof())){
            iTycStoreSettlementService.updateByBo(b);
        }else if(b.getAuditStatus() == 2 && StringUtils.isNotBlank(b.getRefusalReason())){
            iTycStoreSettlementService.updateByBo(b);
        }
        return C.ok();
    }
}
