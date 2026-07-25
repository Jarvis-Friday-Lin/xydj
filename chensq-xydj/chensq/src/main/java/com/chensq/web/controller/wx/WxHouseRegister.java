package com.chensq.web.controller.wx;

import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.bo.HouseRegisterBo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.admin.domain.vo.HouseRegisterVo;
import com.chensq.admin.service.ICommunityService;
import com.chensq.admin.service.IHouseRegisterService;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/houseRegister")
public class WxHouseRegister extends BaseController {

    private final IHouseRegisterService houseRegisterService;
    private final ICommunityService communityService;

    @GetMapping
    public  C<Map<String, Object>> list(PageQuery pageQuery){
        HouseRegisterBo bo = new HouseRegisterBo();
        bo.setUserId(getLoginUser().getUserId());
        TableDataInfo<HouseRegisterVo> tableDataInfo = houseRegisterService.queryPageList2(bo,pageQuery);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", tableDataInfo.getRows());
        result.put("total", tableDataInfo.getTotal());
        return C.ok(result);
    }

    @PostMapping
    public C<Void> add(@RequestBody HouseRegisterBo bo){
        bo.setStatus(0);
        bo.setUserId(getUserId());
//        bo.setDate();
        return toAjax(houseRegisterService.insertByBo(bo));
    }


}
