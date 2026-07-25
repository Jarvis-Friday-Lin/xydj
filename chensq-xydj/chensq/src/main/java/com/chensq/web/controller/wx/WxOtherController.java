package com.chensq.web.controller.wx;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.chensq.admin.domain.bo.CommunityBo;
import com.chensq.admin.domain.vo.CommunityVo;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.system.domain.SysNotice;
import com.chensq.system.service.ISysNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/other")
public class WxOtherController {

    private final WxZoneController wxZoneController;
    private final ISysNoticeService iSysNoticeService;

    @SaIgnore
    @GetMapping("/notice")
    public C<Map<String,Object>> listNotice(CommunityBo bo, PageQuery pageQuery) {
        Double lat = StrUtil.isBlank(bo.getCommunityLat()) ? null : Double.parseDouble(bo.getCommunityLat());
        Double lng = StrUtil.isBlank(bo.getCommunityLng()) ? null : Double.parseDouble(bo.getCommunityLng());
        List<Long> ids = null;
        List<CommunityVo> commList = null;
        Map<Long,String> comMap = null;
        if (lat != null && lng != null){
            List<CommunityVo> list = wxZoneController.getRangZoneDistance(lng, lat, 10000, 10000000);
            if (CollUtil.isNotEmpty(list)){
                commList = list.stream().filter(item -> item.getDistance() <= 10).collect(Collectors.toList());
                comMap = list.stream().collect(Collectors.toMap(CommunityVo::getCommunityId,CommunityVo::getCommunityName));
                ids = commList.stream().map(CommunityVo::getCommunityId).collect(Collectors.toList());
            }
        }
        TableDataInfo<SysNotice> res = iSysNoticeService.pageByCommunity(ids, pageQuery);
        Map<String,Object> result = new HashMap<>();
        List<SysNotice> rows = res.getRows();
        for (SysNotice item : rows) {
            assert comMap != null;
            item.setCommunityName(comMap.get(item.getCommunityId()));
        }
        result.put("total",res.getTotal());
        result.put("rows",res.getRows());
        return C.ok(result);
    }
}
