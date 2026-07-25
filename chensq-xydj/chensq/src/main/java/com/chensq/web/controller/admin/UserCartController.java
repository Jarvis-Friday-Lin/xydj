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
import com.chensq.admin.domain.vo.UserCartVo;
import com.chensq.admin.domain.bo.UserCartBo;
import com.chensq.admin.service.IUserCartService;
import com.chensq.common.core.page.TableDataInfo;

/**
 * 用户购物车
 *
 * @author chensq
 * @date 2023-04-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/userCart")
public class UserCartController extends BaseController {

    private final IUserCartService iUserCartService;

    /**
     * 查询用户购物车列表
     */
    @SaCheckPermission("admin:userCart:list")
    @GetMapping("/list")
    public TableDataInfo<UserCartVo> list(UserCartBo bo, PageQuery pageQuery) {
        return iUserCartService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出用户购物车列表
     */
    @SaCheckPermission("admin:userCart:export")
    @Log(title = "用户购物车", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(UserCartBo bo, HttpServletResponse response) {
        List<UserCartVo> list = iUserCartService.queryList(bo);
        ExcelUtil.exportExcel(list, "用户购物车", UserCartVo.class, response);
    }

    /**
     * 获取用户购物车详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("admin:userCart:query")
    @GetMapping("/{id}")
    public C<UserCartVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return C.ok(iUserCartService.queryById(id));
    }

    /**
     * 新增用户购物车
     */
    @SaCheckPermission("admin:userCart:add")
    @Log(title = "用户购物车", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public C<Void> add(@Validated(AddGroup.class) @RequestBody UserCartBo bo) {
        return toAjax(iUserCartService.insertByBo(bo));
    }

    /**
     * 修改用户购物车
     */
    @SaCheckPermission("admin:userCart:edit")
    @Log(title = "用户购物车", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public C<Void> edit(@Validated(EditGroup.class) @RequestBody UserCartBo bo) {
        return toAjax(iUserCartService.updateByBo(bo));
    }

    /**
     * 删除用户购物车
     *
     * @param ids 主键串
     */
    @SaCheckPermission("admin:userCart:remove")
    @Log(title = "用户购物车", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public C<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iUserCartService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
