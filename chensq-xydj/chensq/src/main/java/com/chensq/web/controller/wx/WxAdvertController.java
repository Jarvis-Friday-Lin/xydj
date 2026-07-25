package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import com.chensq.admin.domain.bo.TycAdvertBo;
import com.chensq.admin.domain.vo.TycAdvertVo;
import com.chensq.admin.service.ITycAdvertService;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/advert")
public class WxAdvertController {

    private final ITycAdvertService iTycAdvertService;

    @SaIgnore
    @GetMapping
    public TableDataInfo<TycAdvertVo> list(TycAdvertBo bo, PageQuery pageQuery) {
        return iTycAdvertService.queryPageList(bo, pageQuery);
    }
}
