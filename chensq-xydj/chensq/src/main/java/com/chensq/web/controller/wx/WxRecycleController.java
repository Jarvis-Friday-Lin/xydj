package com.chensq.web.controller.wx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.chensq.admin.domain.RecycleOrder;
import com.chensq.admin.domain.bo.RecycleSortBo;
import com.chensq.admin.domain.vo.*;
import com.chensq.admin.service.ICommunityService;
import com.chensq.admin.service.IRecycleOrderService;
import com.chensq.admin.service.IRecycleSortService;
import com.chensq.common.annotation.RepeatSubmit;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.PageQuery;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.validate.AddGroup;
import com.chensq.common.core.validate.EditGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/recycle")
public class WxRecycleController {

    private final IRecycleOrderService iRecycleOrderService;
    private final IRecycleSortService iRecycleSortService;
    private final ICommunityService iCommunityService;


    @GetMapping
    public  C<Map<String, Object>> list(RecycleOrder bo, PageQuery pageQuery) {
        Map<String, Object> result = new HashMap<>();
        Map<Long, CommunityVo> cMap = new HashMap<>();
        TableDataInfo<RecycleOrderVo> storeTable = iRecycleOrderService.wxPageList(bo, pageQuery);
        List<RecycleOrderVo> rows = storeTable.getRows();
        List<RecycleOrderWxVo> res = BeanUtil.copyToList(rows, RecycleOrderWxVo.class);
        if (CollUtil.isNotEmpty(res)){
            res.forEach(item -> {
                Long communityId = item.getCommunityId();
                CommunityVo communityVo = cMap.get(communityId);
                if (communityVo == null){
                    communityVo = iCommunityService.queryById(communityId);
                    cMap.put(communityId,communityVo);
                }
                item.setCommunity(communityVo);
            });
        }
        result.put("rows", res);
        result.put("total", storeTable.getTotal());
        return C.ok(result);
    }

    /**
     * 后台管理用户 根据部门查询对应的列表
     */
    @GetMapping("/admin")
    public  C<Map<String, Object>> list2(Long deptId, PageQuery pageQuery) {
        if (deptId == null){
            return C.fail("用户所属部门有误");
        }
        RecycleOrder bo = new RecycleOrder();
        List<Integer> states = new ArrayList<>();
        states.add(0);
        states.add(1);
        bo.setStates(states);
        Map<String, Object> result = new HashMap<>();
        TableDataInfo<RecycleOrderWxVo> res = iRecycleOrderService.wxPageListByDeptId(bo, deptId, pageQuery);
        result.put("rows", res.getRows());
        result.put("total", res.getTotal());
        return C.ok(result);
    }

    @GetMapping("/over")
    public  C<Boolean> overOrder(Long id) {
        boolean result = iRecycleOrderService.overOrder(id);
        return C.ok(result);
    }

    @GetMapping("/category")
    public TableDataInfo<RecycleSortVo> listCategory() {
        RecycleSortBo recycleSort = new RecycleSortBo();
        List<RecycleSortVo> res =  iRecycleSortService.queryList(recycleSort);
        return TableDataInfo.build(res);
    }


    @GetMapping("/{id}")
    public C<RecycleOrderWxVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        RecycleOrderVo recycleOrderVo = iRecycleOrderService.queryById(id);
        RecycleOrderWxVo res = BeanUtil.copyProperties(recycleOrderVo, RecycleOrderWxVo.class);
        Long communityId = res.getCommunityId();
        if (communityId != null){
            res.setCommunity(iCommunityService.queryById(communityId));
        }
        return C.ok(res);
    }
    @RepeatSubmit()
    @PostMapping
    public C<Boolean> add(@Validated(AddGroup.class) @RequestBody RecycleOrder bo) {
        return C.ok(iRecycleOrderService.wxCreateOrder(bo));
    }

    @RepeatSubmit()
    @PutMapping
    public C<Boolean> edit(@Validated(EditGroup.class) @RequestBody RecycleOrder bo) {
        return C.ok(iRecycleOrderService.updateByBo(bo));
    }
}
