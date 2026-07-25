package com.chensq.web.controller.wx;

import cn.hutool.core.collection.CollectionUtil;
import com.chensq.admin.domain.bo.UserAddressBo;
import com.chensq.admin.domain.vo.UserAddressVo;
import com.chensq.admin.mapper.UserAddressMapper;
import com.chensq.admin.service.IUserAddressService;
import com.chensq.common.core.controller.BaseController;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.page.TableDataInfo;
import com.chensq.common.core.validate.AddGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/wx/address")
public class WxAddressController extends BaseController {

    private final UserAddressMapper userAddressMapper;
    private final IUserAddressService userAddressService;

    /**
     * 用户地址列表
     *
     * @return
     */
    @GetMapping
    public TableDataInfo<UserAddressVo> getAddress(Long communityId) {
        List<UserAddressVo> userAddressVos = new ArrayList<>();
        if (communityId !=null){
            userAddressVos = userAddressMapper.listAddressVoByCommunityIdAndUserId(communityId,getUserId());
        }else {
            userAddressVos = userAddressMapper.listAddressVoByUserId(getUserId());
        }
        return TableDataInfo.build(userAddressVos);
    }

    /**
     * 用户默认地址
     *
     * @return
     */
    @GetMapping("/default")
    public C<UserAddressVo> selectDefaultAddress() {
        UserAddressBo bo = new UserAddressBo();
        bo.setUserId(getUserId());
        List<UserAddressVo> userAddressVos = userAddressService.queryList(bo);
        if (CollectionUtil.isEmpty(userAddressVos)) {
            return C.ok();
        }
        //暂时伪造默认地址，需要增加字段确定用户默认地址
        return C.ok(userAddressVos.get(0));
    }

    /**
     * 查询指定id地址
     *
     * @return
     */
    @GetMapping("/{id}")
    public C<UserAddressVo> selectAddress(@PathVariable Long id) {
        log.debug("查询地址：{}", id);
        return C.ok(userAddressMapper.getAddressVoById(id));
    }

    /**
     * 新增用户地址
     *
     * @param address
     * @return
     */
    @PostMapping
    public C<Void> addAddress(@Validated(AddGroup.class) @RequestBody UserAddressBo address) {
        log.debug("添加地址：{}", address);
        address.setUserId(getUserId());
        return toAjax(userAddressService.insertByBo(address));
    }

    /**
     * 修改
     *
     * @param address
     * @return
     */
    @PutMapping
    public C<Void> editAddress(@RequestBody UserAddressBo address) {
        log.debug("修改地址：{}", address);
        if (address.getId() == null) {
            return C.fail("错误");
        }
        return toAjax(userAddressService.updateByBo(address));
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public C<Void> deleteAddress(@PathVariable("id") Long id) {
        log.debug("删除地址：{}", id);
        List<Long> ids = new ArrayList<>();
        ids.add(id);
        return toAjax(userAddressService.deleteWithValidByIds(ids, false));
    }

}
