package com.chensq.web.controller.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

import cn.hutool.core.lang.UUID;
import com.chensq.admin.domain.Store;
import com.chensq.admin.domain.co.StorePrint;
import com.chensq.common.exception.base.BaseException;
import com.chensq.common.helper.LoginHelper;
import com.chensq.print.param.PrinterAddParam;
import com.chensq.print.result.PrinterAddResultData;
import com.chensq.print.result.PrinterStatusResultData;
import com.chensq.print.result.ResponseResult;
import com.chensq.print.util.DaQuApi;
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
import com.chensq.admin.domain.vo.StoreVo;
import com.chensq.admin.domain.bo.StoreBo;
import com.chensq.admin.service.IStoreService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 商户
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/store")
public class StoreController extends BaseController {

    private final IStoreService iStoreService;
    private final DaQuApi daQuApi;

    /**
     * 查询商户列表
     */
//    @SaCheckPermission("admin:store:list")
    @GetMapping("/list")
    public TableDataInfo<StoreVo> list(StoreBo bo, PageQuery pageQuery) {
        bo.setDeptId(getLoginUser().getDeptId());
        if (bo.getDeptId() == null){
            throw new BaseException("用户部门不存在");
        }
        if (LoginHelper.isAdmin()){
            bo.setDeptId(null);
        }
        return iStoreService.queryPageListAndDept(bo, pageQuery);
    }

    @GetMapping("/list2")
    public List<StoreVo> list2(StoreBo bo) {
        bo.setDeptId(getLoginUser().getDeptId());
        if (bo.getDeptId() == null){
            throw new BaseException("用户部门不存在");
        }
        if (LoginHelper.isAdmin()){
            bo.setDeptId(null);
        }
        return iStoreService.queryList(bo);
    }

    /**
     * 导出商户列表
     */
    @SaCheckPermission("admin:store:export")
    @Log(title = "商户", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreBo bo, HttpServletResponse response) {
        List<StoreVo> list = iStoreService.queryList(bo);
        ExcelUtil.exportExcel(list, "商户", StoreVo.class, response);
    }

    /**
     * 获取商户详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:store:query")
    @GetMapping("/{id}")
    public C<StoreVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iStoreService.queryById(id));
    }

    /**
     * 新增商户
     */
    @SaCheckPermission("admin:store:add")
    @Log(title = "商户", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody StoreBo bo) {
        return toAjax(iStoreService.insertByBo(bo));
    }

    /**
     * 修改商户
     */
    @SaCheckPermission("admin:store:edit")
    @Log(title = "商户", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody StoreBo bo) {
        return toAjax(iStoreService.updateByBo(bo));
    }

    @SaCheckPermission("admin:store:edit")
    @Log(title = "商户", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/printData")
    public C<Void> editPrintData(@RequestBody StoreBo bo) {
        return toAjax(iStoreService.updateByBo(bo));
    }

    /**
     * 删除商户
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:store:remove")
    @Log(title = "商户", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iStoreService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    @PostMapping("/print/status")
    public C<ResponseResult<PrinterStatusResultData>> getPrintStatus(@RequestBody StorePrint print){
        String sn = print.getSnNum();
        String key = print.getKey();
        List<PrinterAddParam> printerList = new ArrayList<PrinterAddParam>();
        PrinterAddParam printer1 = new PrinterAddParam();
        printer1.setSn(sn);
        printer1.setKey(key);
        printer1.setName(UUID.fastUUID().toString(true));
        printerList.add(printer1);

        ResponseResult<PrinterAddResultData> responseResult = daQuApi.addPrinterBatch(printerList);
        ResponseResult<PrinterStatusResultData> deviceStatus = daQuApi.getDeviceStatus(sn);
        return C.ok(deviceStatus);
    }
}
