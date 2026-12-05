package com.dxxkxt.auth.service;

import com.dxxkxt.auth.bo.PasswordLoginBo;
import com.dxxkxt.common.core.domain.R;
import jakarta.servlet.http.HttpServletResponse;

public interface PasswordLoginService {

    /**
     * @description 用户登录（带验证码）
     * @author 黄家力
     * @date 2025/12/29 下午9:15
     * @param bo
     */
    R<String> passwordLogin(PasswordLoginBo bo);

    /**
     * @description 用户登录（简单模式，无验证码）
     * @author 黄家力
     * @date 2026/3/11
     * @param username 用户名
     * @param password 密码
     */
    R<String> simpleLogin(String username, String password);

    /**
     * 生成图形验证码（流式输出），Captcha-Key 通过响应头返回
     *
     * @param response 响应
     */
    void picCodeStream(HttpServletResponse response);
}