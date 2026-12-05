package com.dxxkxt.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.dxxkxt.auth.bo.PasswordLoginBo;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.enums.*;
import com.dxxkxt.common.core.utils.DateUtils;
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
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Slf4j
@Service
@Transactional
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private UserMapper userMapper;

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
}