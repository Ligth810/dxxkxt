package com.dxxkxt.auth.controller;

import com.dxxkxt.auth.bo.PasswordLoginBo;
import com.dxxkxt.auth.service.PasswordLoginService;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.common.log.enums.LogRateEnum;
import com.dxxkxt.common.ratelimiter.annotation.RateLimiter;
import com.dxxkxt.common.ratelimiter.enums.LimitType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/passwordLogin")
@Tag(name = "账密登录接口")
public class PasswordLoginController {

    @Autowired
    private PasswordLoginService passwordLoginService;

     @PostMapping("/login")
     @Operation(summary = "用户登录")
     @Log(title = "用户登录", businessType = BusinessType.LOGIN, logRate = LogRateEnum.INFO)
     public R<String> passwordLogin(@Valid @RequestBody PasswordLoginBo bo) {
         return passwordLoginService.passwordLogin(bo);
     }

    @PostMapping("/simpleLogin")
    @Operation(summary = "用户登录（简单模式）")
    @Log(title = "用户登录", businessType = BusinessType.LOGIN, logRate = LogRateEnum.INFO)
    public R<String> simpleLogin(String username, String password) {
        return passwordLoginService.simpleLogin(username, password);
    }

    @PostMapping(value = "/picCodeStream")
    @Operation(summary = "图形验证码(流式)")
    @RateLimiter(time = 1, count = 3, limitType = LimitType.IP)
    public void getCodeStream(HttpServletResponse response) {
        passwordLoginService.picCodeStream(response);
    }
}