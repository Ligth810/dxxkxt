package com.dxxkxt.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.captcha.AbstractCaptcha;
import cn.hutool.captcha.generator.CodeGenerator;
import com.dxxkxt.auth.bo.PasswordLoginBo;
import com.dxxkxt.common.captcha.enums.CaptchaType;
import com.dxxkxt.common.captcha.properties.CaptchaProperties;
import com.dxxkxt.common.core.constant.Constants;
import com.dxxkxt.common.core.constant.GlobalConstants;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.enums.*;
import com.dxxkxt.common.core.utils.DateUtils;
import com.dxxkxt.common.core.utils.SpringUtils;
import com.dxxkxt.common.core.utils.StringUtils;
import com.dxxkxt.common.core.utils.reflect.ReflectUtils;
import com.dxxkxt.common.log.enums.LogRateEnum;
import com.dxxkxt.common.log.enums.LogTypeEnum;
import com.dxxkxt.common.log.util.LogUtil;
import com.dxxkxt.common.redis.utils.RedisUtils;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.auth.service.PasswordLoginService;
import com.dxxkxt.auth.utils.PasswordLoginUtil;
import com.dxxkxt.common.thread.utils.VirtualThreadUtils;
import com.dxxkxt.user.entity.UserEntity;
import com.dxxkxt.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private CaptchaProperties captchaProperties;

    @Override
    public R<String> simpleLogin(String username, String password) {

        // 检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + username;
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 查询用户
        UserEntity user = userMapper.findByPropertyVoOne(UserEntity::getUsername,username,UserEntity.class);
        if (user == null) {
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        // 检查是否禁用
        if (user.getDisable() != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return PasswordLoginUtil.handleFailedLogin(username);
        }
//        if (!password.equals(user.getPassword())) {
//            return PasswordLoginUtil.handleFailedLogin(username);
//        }
        // 密码正确，清除错误计数
        PasswordLoginUtil.clearLoginFailureCount(username);
        // 创建登录用户信息
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        // 登录成功，设置登录用户信息
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "通过账密登录系统";
            LogUtil.eventLog(loginUser, LogTypeEnum.LOGIN.getType(), logStr, LogRateEnum.INFO.getRate());
        });
        // 返回 Token 信息
        return R.ok(StpUtil.getTokenInfo());
    }

    @Override
    public R<String> passwordLogin(PasswordLoginBo bo) {

        // 先检查是否被锁定
        String lockKey = KeysEnum.LOGIN_LOCK_KEY.getKey() + bo.getUsername();
        // 检查用户是否被锁定
        String lockValue = RedisUtils.getCacheObject(lockKey);
        if (lockValue != null) {
            long expireTime = RedisUtils.getTimeToLive(lockKey);
            return R.fail("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        String storedCaptcha = RedisUtils.getCacheObject(KeysEnum.CAPTCHA.getKey() + bo.getCaptchaKey());
        if (storedCaptcha == null) {
            return R.fail(CaptchaEnums.EXPIRED.getMsg());
        }
        if (!bo.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return R.fail(CaptchaEnums.ERROR.getMsg());
        }
        RedisUtils.deleteObject(KeysEnum.CAPTCHA.getKey() + bo.getCaptchaKey());
        // 查询用户
        UserEntity user = userMapper.findByPropertyVoOne(UserEntity::getUsername,bo.getUsername(),UserEntity.class);
        if(user == null){
            return R.fail(MsgEnum.NOUSER_ERROR.getMsg());
        }
        Long disable = user.getDisable();
        if (disable != 0) {
            return R.fail(SystemEnums.ACCOUNT_EXCEPTION_ERROR.getMsg());
        }
        // 验证密码
        if (!BCrypt.checkpw(bo.getPassword(), user.getPassword())) {
            return PasswordLoginUtil.handleFailedLogin(bo.getUsername());
        }
//        if (!bo.getPassword().equals(user.getPassword())) {
//            return PasswordLoginUtil.handleFailedLogin(bo.getUsername());
//        }
        // 创建登录用户信息
        LoginUserDO loginUser = new LoginUserDO();
        BeanCopyUtils.copy(user, loginUser);
        loginUser.setLoginDeviceType(DeviceType.PC);
        // 密码正确，清除错误计数
        PasswordLoginUtil.clearLoginFailureCount(bo.getUsername());
        LoginHelper.loginByDevice(loginUser, DeviceType.PC);
        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "通过账密登录系统";
            LogUtil.eventLog(loginUser, LogTypeEnum.LOGIN.getType(), logStr, LogRateEnum.INFO.getRate());
        });
        return R.ok(StpUtil.getTokenInfo());    //  StpUtil.getTokenValue();//只返回token，不返回其他信息
    }

    @Override
    public void picCodeStream(HttpServletResponse response) {
        try {
            boolean captchaEnabled = captchaProperties.getEnable();
            if (!captchaEnabled) {
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                response.getWriter().write("验证码功能已关闭");
                return;
            }

            String captchaKey = GlobalConstants.GLOBAL_REDIS_KEY + UUID.randomUUID();
            CaptchaType captchaType = captchaProperties.getType();
            boolean isMath = CaptchaType.MATH == captchaType;
            Integer length = isMath ? captchaProperties.getNumberLength() : captchaProperties.getCharLength();
            CodeGenerator codeGenerator = ReflectUtils.newInstance(captchaType.getClazz(), length);
            AbstractCaptcha captcha = SpringUtils.getBean(captchaProperties.getCategory().getClazz());
            captcha.setGenerator(codeGenerator);
            captcha.createCode();

            String code = captcha.getCode();
            if (isMath) {
                ExpressionParser parser = new SpelExpressionParser();
                Expression exp = parser.parseExpression(StringUtils.remove(code, "="));
                code = exp.getValue(String.class);
            }

            RedisUtils.setCacheObject("captcha:" + captchaKey, code, Duration.ofMinutes(Constants.CAPTCHA_EXPIRATION));

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey);
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

            // 输出图片
            ServletOutputStream out = response.getOutputStream();
            out.write(captcha.getImageBytes());
            out.flush();
            out.close();
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成验证码失败");
            } catch (IOException ex) {
                log.error("验证码错误响应发送失败", ex);
            }
        }
    }
}