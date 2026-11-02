package com.anttu.user.controller;

import com.anttu.user.bean.UserVo;
import com.anttu.user.service.TestQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 描述
 *
 * @ClassName：TestController
 * @Description：
 * @author：Anttu
 * @Date：23/8/2021 13:51
 */
@Tag(name = "用户管理", description = "用户基础 CRUD 示例，包含正常登录与 SQL 注入演示接口")
@RestController
@RequestMapping("/test")
public class TestController {

    @Resource
    private TestQuery testQuery;

    @Operation(summary = "查询所有用户")
    @GetMapping("/demo")
    public List<UserVo> test(){
        return testQuery.queryAll();
    }

    @Operation(summary = "按 ID 查询用户")
    @GetMapping("/demo1")
    public UserVo test1 (@Parameter(description = "用户 ID") @RequestParam("userId") Long userId) {
        return testQuery.selectByPrimaryKey(userId);
    }

    @Operation(summary = "按性别查询用户列表")
    @GetMapping("/demo2")
    public List<UserVo> test2(@Parameter(description = "性别，0=女 1=男") @RequestParam("sex") Integer sex){
        return testQuery.selectBySex(sex);
    }

    @Operation(summary = "按账号查询用户")
    @GetMapping("/demo3")
    public UserVo test3(@Parameter(description = "账号") @RequestParam("account") String account) {
        return testQuery.selectByAccount(account);
    }

    @Operation(summary = "更新用户名称")
    @GetMapping("/demo4")
    public boolean test4 (@Parameter(description = "新名称") @RequestParam("name") String name,
                          @Parameter(description = "用户 ID") @RequestParam("id") Long id) {
        return testQuery.updateName(name, id);
    }

    @Operation(summary = "新增用户")
    @PostMapping("/demo5")
    public boolean test5(@RequestBody UserVo userVo) {
        return testQuery.insert(userVo);
    }

    @Operation(summary = "登录（SQL 注入演示）", description = "⚠️ 存在 SQL 注入漏洞，仅用于安全教学演示，禁止在生产环境使用")
    @GetMapping("/attacklogin")
    public UserVo attackLogin (@Parameter(description = "账号") @RequestParam("account") String account,
                               @Parameter(description = "密码") @RequestParam("password") String password) {
        return testQuery.attackLogin(account, password);
    }

    @Operation(summary = "安全登录", description = "使用参数化查询，防止 SQL 注入")
    @GetMapping("/login")
    public UserVo login (@Parameter(description = "账号") @RequestParam("account") String account,
                         @Parameter(description = "密码") @RequestParam("password") String password) {
        return testQuery.login(account, password);
    }
}
