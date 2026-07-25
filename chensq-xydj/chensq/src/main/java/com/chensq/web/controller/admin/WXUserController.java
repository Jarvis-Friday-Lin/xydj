package com.chensq.web.controller.admin;

import com.chensq.admin.domain.WxUser;
import com.chensq.admin.domain.vo.WxUserVo;
import com.chensq.admin.service.IWxUserService;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/wxUser")
public class WXUserController {

    private final IWxUserService wxUserService;

    @GetMapping("/list")
    public TableDataInfo<WxUserVo> list(WxUser bo, PageQuery pageQuery) {
        return wxUserService.queryPage(bo, pageQuery);
    }

    @PutMapping
    public C<Void> update(@RequestBody WxUser bo){
        if (bo.getId() == null){
            return C.fail("id不能为空");
        }
        return wxUserService.updateByBo(bo) > 0 ? C.ok() : C.fail();
    }
}
