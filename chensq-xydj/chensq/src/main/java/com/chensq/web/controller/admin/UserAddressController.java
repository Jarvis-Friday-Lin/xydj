package com.chensq.web.controller.admin;

import java.util.List;
import java.util.Arrays;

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
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.admin.domain.bo.UserAddressBo;
import com.chensq.admin.service.IUserAddressService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 用户地址
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/userAddress")
public class UserAddressController extends BaseController {

    private final IUserAddressService iUserAddressService;

    /**
     * 查询用户地址列表
     */
    @SaCheckPermission("admin:userAddress:list")
    @GetMapping("/list")
    public TableDataInfo<UserAddressVo> list(UserAddressBo bo, PageQuery pageQuery) {
        return iUserAddressService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出用户地址列表
     */
    @SaCheckPermission("admin:userAddress:export")
    @Log(title = "用户地址", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(UserAddressBo bo, HttpServletResponse response) {
        List<UserAddressVo> list = iUserAddressService.queryList(bo);
        ExcelUtil.exportExcel(list, "用户地址", UserAddressVo.class, response);
    }

    /**
     * 获取用户地址详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:userAddress:query")
    @GetMapping("/{id}")
    public C<UserAddressVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iUserAddressService.queryById(id));
    }

    /**
     * 新增用户地址
     */
    @SaCheckPermission("admin:userAddress:add")
    @Log(title = "用户地址", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody UserAddressBo bo) {
        return toAjax(iUserAddressService.insertByBo(bo));
    }

    /**
     * 修改用户地址
     */
    @SaCheckPermission("admin:userAddress:edit")
    @Log(title = "用户地址", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody UserAddressBo bo) {
        return toAjax(iUserAddressService.updateByBo(bo));
    }

    /**
     * 删除用户地址
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:userAddress:remove")
    @Log(title = "用户地址", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iUserAddressService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
