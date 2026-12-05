package com.dxxkxt.captcha.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.dxxkxt.captcha.service.CaptchaService;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.ratelimiter.annotation.RateLimiter;
import com.dxxkxt.common.ratelimiter.enums.LimitType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@SaIgnore
@Validated
@RestController
@Tag(name = "综合验证码接口")
@RequestMapping("/captchaPlus")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    @PostMapping("/picCode")
    @Operation(summary = "图形验证码")
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    public R<Map<String, String>> getCode() {
        return captchaService.generateCaptcha();
    }

    @PostMapping(value = "/picCodeStream")
    @Operation(summary = "图形验证码(流式)")
    @RateLimiter(time = 1, count = 2, limitType = LimitType.IP)
    public void getCodeStream(HttpServletResponse response) {
        captchaService.picCodeStream(response);
    }
}
