package com.chensq.web.controller.system;

import cn.dev33.satoken.annotation.SaIgnore;
import com.chensq.admin.service.IWxUserService;
import com.chensq.common.constant.Constants;
import com.chensq.common.core.domain.C;
import com.chensq.common.core.domain.entity.SysMenu;
import com.chensq.common.core.domain.entity.SysUser;
import com.chensq.common.core.domain.model.LoginBody;
import com.chensq.common.core.domain.model.LoginUser;
import com.chensq.common.core.domain.model.SmsLoginBody;
import com.chensq.common.core.domain.model.XcxLoginBody;
import com.chensq.common.helper.LoginHelper;
import com.chensq.system.domain.vo.RouterVo;
import com.chensq.system.service.ISysMenuService;
import com.chensq.system.service.ISysUserService;
import com.chensq.system.service.SysLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录验证
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
public class SysLoginController {

    private final SysLoginService loginService;
    private final ISysMenuService menuService;
    private final ISysUserService userService;
    private final IWxUserService wxUserService;


    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @SaIgnore
    @PostMapping("/login")
    public C<Map<String, Object>> login(@Validated @RequestBody LoginBody loginBody) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
            loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return C.ok(ajax);
    }

    /**
     * 短信登录(示例)
     *
     * @param smsLoginBody 登录信息
     * @return 结果
     */
//    @SaIgnore
//    @PostMapping("/smsLogin")
    public C<Map<String, Object>> smsLogin(@Validated @RequestBody SmsLoginBody smsLoginBody) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.smsLogin(smsLoginBody.getPhonenumber(), smsLoginBody.getSmsCode());
        ajax.put(Constants.TOKEN, token);
        return C.ok(ajax);
    }

    /**
     * 小程序登录(示例)
     *
     * @param xcxLoginBody 小程序登录信息
     * @return 结果
     */
    @SaIgnore
    @PostMapping("/wx/xcxLogin")
    public C<Map<String, Object>> xcxLogin(@Validated @RequestBody XcxLoginBody xcxLoginBody) {
        return C.ok(loginService.xcxLogin(xcxLoginBody));
    }

    /**
     * 退出登录
     */
    @SaIgnore
    @PostMapping("/logout")
    public C<Void> logout() {
        loginService.logout();
        return C.ok("退出成功");
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public C<Map<String, Object>> getInfo() {
        LoginUser loginUser = LoginHelper.getLoginUser();
        SysUser user = userService.selectUserById(loginUser.getUserId());
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("user", user);
        ajax.put("roles", loginUser.getRolePermission());
        ajax.put("permissions", loginUser.getMenuPermission());
        return C.ok(ajax);
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public C<List<RouterVo>> getRouters() {
        Long userId = LoginHelper.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return C.ok(menuService.buildMenus(menus));
    }
}
