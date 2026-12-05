package com.dxxkxt.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.utils.DateUtils;
import com.dxxkxt.common.log.enums.LogRateEnum;
import com.dxxkxt.common.log.enums.LogTypeEnum;
import com.dxxkxt.common.log.util.LogUtil;
import com.dxxkxt.common.redis.bloomFilter.BloomFilterEnums;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.core.enums.FormatsType;
import com.dxxkxt.common.core.enums.KeysEnum;
import com.dxxkxt.common.core.enums.MsgEnum;
import com.dxxkxt.common.core.enums.SystemEnums;
import com.dxxkxt.common.mybatisPlus.page.PageParam;
import com.dxxkxt.common.redis.utils.RedisUtils;
import com.dxxkxt.common.satoken.domain.LoginUserDO;
import com.dxxkxt.common.satoken.utils.LoginHelper;
import com.dxxkxt.common.core.utils.BeanCopyUtils;
import com.dxxkxt.common.thread.utils.VirtualThreadUtils;
import com.dxxkxt.user.entity.UserEntity;
import com.dxxkxt.user.entity.UserRoleEntity;
import com.dxxkxt.user.mapper.UserMapper;
import com.dxxkxt.user.mapper.UserRoleMapper;
import com.dxxkxt.user.mapper.UserTypeMapper;
import com.dxxkxt.user.entity.UserTypeEntity;
import com.dxxkxt.user.bo.user.AdminAddUserBo;
import com.dxxkxt.user.bo.user.AdminUpdateUserBo;
import com.dxxkxt.user.bo.user.SelectUserListBo;
import com.dxxkxt.user.bo.user.UpdateInfoBo;
import com.dxxkxt.user.bo.user.UserRegisterBo;
import com.dxxkxt.user.vo.user.GetUserByIdVo;
import com.dxxkxt.user.service.UserService;
import jakarta.annotation.Resource;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    private final ReentrantLock lock = new ReentrantLock(); //传入true表示公平锁

    @Override
    public R<String> register(UserRegisterBo bo) {
        // 验证密码是否一致
        if (!bo.getPassword().equals(bo.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, bo.getUsername()));
        if (user != null) {
            return R.fail("用户名已存在");
        }
        lock.lock();
        try {
            Long userTypeDm = 1L;
            UserTypeEntity userType= userTypeMapper.selectById(userTypeDm);
            user = new UserEntity();
            Date now = new Date();
            BeanUtils.copyProperties(bo, user);
            user.setUserTypeName(userType.getTypeName());
            user.setUsername(bo.getUsername());
            user.setName(bo.getName());
            user.setStudentNo(bo.getStudentNo());
            user.setGrade(bo.getGrade());
            user.setMajorId(bo.getMajorId());
            user.setClazzId(bo.getClazzId());
            user.setPassword(BCrypt.hashpw(bo.getPassword(), BCrypt.gensalt()));
            user.setSex(2L);
            user.setCreateTime(now);
            user.setUpdateTime(now);
            user.setUserTypeDm(userTypeDm);
            userMapper.insert(user);
            // 分配默认角色（角色ID与用户类型代码保持一致：1学生 2教师 3管理员）
            userRoleMapper.insert(new UserRoleEntity(null, user.getId(), userTypeDm));
        } finally {
            lock.unlock();
        }
        return R.ok("注册成功");
    }


    @Override
    public R<LoginUserDO> getUserInfo() {
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        return R.ok(loginUser);
    }

    @Override
    public R<List<String>> getRoles() {
        return R.ok(StpUtil.getRoleList());
    }

    @Override
    public R<String> disableUser(Long id) {
        // 在发送消息时获取操作人信息
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long adminId = loginUser.getId();
        UserEntity admin = userMapper.selectById(adminId);
        UserEntity user = userMapper.selectById(id);
        if (admin.getUserTypeDm() <= user.getUserTypeDm()) {
            return R.fail("权限不足，无法禁用用户: " + id);
        }
        if (user.getDisable() == 1L) {
            return R.fail("用户已禁用");
        }
        user.setDisable(1L);
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "禁用用户" + user.getUsername()+"["+id+"]";
            LogUtil.eventLog(loginUser, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        });
        return R.ok(SystemEnums.DISABLE_USER_SUCCESS.getMsg());
    }

    @Override
    public R<String> cancelDisableUser(Long id) {
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        Long AdminId= loginUser.getId();
        UserEntity admin = userMapper.selectById(AdminId);
        UserEntity user = userMapper.selectById(id);
        if(admin.getUserTypeDm()<= user.getUserTypeDm()){
            return R.fail(SystemEnums.NO_PERMISSION_ERROR.getMsg());
        }
        if (user.getDisable() == 0L) {
            return R.fail("用户未禁用,无需启用");
        }
        synchronized (user){
            user.setDisable(0L);
            userMapper.updateById(user);
        }
        VirtualThreadUtils.virtualThreadExecutors().execute(() -> {
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + loginUser.getUsername() + "启用用户" + user.getUsername()+"["+id+"]";
            LogUtil.eventLog(loginUser, LogTypeEnum.SYSTEM.getType(), logStr, LogRateEnum.WARN.getRate());
        });
        return R.ok(SystemEnums.ENABLE_USER_SUCCESS.getMsg());
    }

    @Override
    public R<String> updatePassword(String oldPassword, String newPassword, String confirmPassword) {
        // 使用Sa-Token验证登录状态（不再依赖传入的token参数）
        if (!StpUtil.isLogin()) {
            return R.fail(MsgEnum.NOLOGIN_ERROR.getMsg());
        }
        // 验证新密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            return R.fail(SystemEnums.PASSWORD_NOT_SAME_ERROR.getMsg());
        }
        // 从Sa-Token获取登录用户ID
        LoginUserDO loginUser = LoginHelper.getLoginUser();
        UserEntity user = new UserEntity();
        BeanCopyUtils.copy(loginUser,user);
        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return R.fail(SystemEnums.OLD_PASSWORD_ERROR.getMsg());
        }
        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        // 密码修改成功后，使当前token失效（登出当前用户）
        StpUtil.logout();
        return R.ok(MsgEnum.UPDATEPASSWORD_SUCCESS.getMsg());
    }

    @Override
    public Page<UserEntity> selectUserList(PageParam pageParam, SelectUserListBo bo) {
        if(pageParam == null){
            List<UserEntity> list = userMapper.selectUserList(bo);
            Page<UserEntity> page = new Page<>();
            page.setRecords(list);
            return page;
        }
        return userMapper.selectUserPageList(pageParam.build(),bo);
    }

    @Override
    public R<GetUserByIdVo> getUserById(Long id) {
        RBloomFilter<Long> bloomFilter = redissonClient.getBloomFilter(BloomFilterEnums.USER.getKey());
        // 步骤1：检查布隆过滤器
        if (!bloomFilter.contains(id)) {
            return R.fail(SystemEnums.NOUSER_ERROR.getMsg()); // 直接拦截不存在的数据
        }
        // 步骤2：查询缓存
        GetUserByIdVo user = RedisUtils.getCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id);
        if (user != null) {
            return R.ok(user);
        }
        // 步骤3：查询数据库
        user = userMapper.selectVoById(id, GetUserByIdVo.class);
        if (user != null) {
            RedisUtils.setCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id, user, Duration.ofMinutes(30));
        } else {
            // 缓存空值，防止重复查询数据库
            RedisUtils.setCacheObject(KeysEnum.USER_BLOOM_FILTER.getKey() + id, null, Duration.ofMinutes(5));
        }
        return R.ok(user);
    }

    @Override
    public R<String> addUserToRedis() {
        List<UserEntity> list = userMapper.selectList();
        RedisUtils.setCacheList("userList",list);
        return R.ok("添加成功");
    }

    @Override
    public R<List<UserEntity>> getUserListFromRedis() {
        List<UserEntity> list = RedisUtils.getCacheList("userList");
        return R.ok(list);
    }

    @Override
    public R<UserEntity> getUserByIdFromRedis(Long id) {
        List<UserEntity> list = RedisUtils.getCacheList("userList");
        return R.ok(list.stream().filter(user -> user.getId().equals(id)).findFirst().orElse(null));
    }

    @Override
    public R<String> updateUserInfo(UpdateInfoBo bo) {
        RLock lock = redissonClient.getLock("myLock");
        try {
            // 尝试加锁，等待最多 10 秒，锁定时间为 30 秒（推荐大家去了解一下源码）
//            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {  //无看门狗机制，若要使用看门狗机制，可以删除30
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                try {
                    // 执行业务逻辑
                    System.out.println("获取锁成功，执行任务...");
                    LoginUserDO loginUser = LoginHelper.getLoginUser();
                    UserEntity user = userMapper.selectById(loginUser.getId());
                    BeanUtils.copyProperties(bo, user);
                    if (bo.getBirthday() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat(FormatsType.YYYY_MM_DD.getTimeFormat());
                        String birthdayStr = sdf.format(bo.getBirthday());
                        user.setBirthday(birthdayStr);
                    }
                    user.setUpdateTime(new Date());
                    userMapper.updateById(user);
                    RedisUtils.deleteObject(KeysEnum.USER_BLOOM_FILTER.getKey() + loginUser.getId());
                } finally {
                    lock.unlock();
                }
            }else {
                return R.fail(SystemEnums.GET_LOCK_FAIL.getMsg());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return R.ok(SystemEnums.UPDATE_USERINFO_SUCCESS.getMsg());
    }

    @Override
    public R<String> adminAddUser(AdminAddUserBo bo) {
        if (!bo.getPassword().equals(bo.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }
        // 检查用户名是否已存在
        UserEntity exist = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, bo.getUsername()));
        if (exist != null) {
            return R.fail("用户名已存在");
        }
        Long userTypeDm = bo.getUserTypeDm();
        UserTypeEntity userType = userTypeMapper.selectById(userTypeDm);
        if (userType == null) {
            return R.fail("用户类型不存在");
        }
        // 学生必须提供学号
        if (userTypeDm == 1L && (bo.getStudentNo() == null || bo.getStudentNo().isBlank())) {
            return R.fail("学生用户必须填写学号");
        }
        UserEntity user = new UserEntity();
        Date now = new Date();
        user.setUsername(bo.getUsername());
        user.setName(bo.getName());
        user.setPassword(BCrypt.hashpw(bo.getPassword(), BCrypt.gensalt()));
        user.setSex(2L);
        user.setPhone(bo.getPhone());
        user.setEmail(bo.getEmail());
        user.setStudentNo(bo.getStudentNo());
        user.setMajorId(bo.getMajorId());
        user.setClazzId(bo.getClazzId());
        user.setGrade(bo.getGrade());
        user.setUserTypeDm(userTypeDm);
        user.setUserTypeName(userType.getTypeName());
        user.setDisable(0L);
        user.setDeleted(0L);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userMapper.insert(user);
        // 分配角色（角色ID与用户类型代码一致：1学生 2教师 3管理员）
        userRoleMapper.insert(new UserRoleEntity(null, user.getId(), userTypeDm));
        return R.ok("新增用户成功");
    }

    @Override
    public R<String> adminUpdateUser(AdminUpdateUserBo bo) {
        UserEntity user = userMapper.selectById(bo.getId());
        if (user == null) {
            return R.fail("用户不存在");
        }
        if (bo.getName() != null) {
            user.setName(bo.getName());
        }
        if (bo.getPhone() != null) {
            user.setPhone(bo.getPhone());
        }
        if (bo.getEmail() != null) {
            user.setEmail(bo.getEmail());
        }
        if (bo.getStudentNo() != null) {
            user.setStudentNo(bo.getStudentNo());
        }
        if (bo.getMajorId() != null) {
            user.setMajorId(bo.getMajorId());
        }
        if (bo.getClazzId() != null) {
            user.setClazzId(bo.getClazzId());
        }
        if (bo.getGrade() != null) {
            user.setGrade(bo.getGrade());
        }
        // 调整用户类型时同步角色
        if (bo.getUserTypeDm() != null && !bo.getUserTypeDm().equals(user.getUserTypeDm())) {
            UserTypeEntity userType = userTypeMapper.selectById(bo.getUserTypeDm());
            if (userType == null) {
                return R.fail("用户类型不存在");
            }
            user.setUserTypeDm(bo.getUserTypeDm());
            user.setUserTypeName(userType.getTypeName());
            // 删除旧角色再绑定新角色
            userRoleMapper.delete(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, user.getId()));
            userRoleMapper.insert(new UserRoleEntity(null, user.getId(), bo.getUserTypeDm()));
            // 踢下线使其重新登录刷新权限
            StpUtil.logout(user.getUsername());
        }
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        return R.ok("修改成功");
    }

    @Override
    public R<String> resetPassword(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            return R.fail("用户不存在");
        }
        user.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        return R.ok("密码已重置为 123456");
    }

    @Override
    public R<String> assignRole(Long id, Long roleId) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            return R.fail("用户不存在");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<UserRoleEntity>().eq(UserRoleEntity::getUserId, id));
        userRoleMapper.insert(new UserRoleEntity(null, id, roleId));
        // 踢下线使其重新登录刷新权限
        StpUtil.logout(user.getUsername());
        return R.ok("角色分配成功");
    }
}