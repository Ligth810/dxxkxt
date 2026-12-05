package com.dxxkxt.user.security;

import cn.dev33.satoken.stp.StpInterface;
import com.dxxkxt.user.mapper.UserRoleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限数据加载源：从 user_role/role 表读取角色
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 返回指定账号的角色标识集合（loginId 为用户名）
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roleKeys = userRoleMapper.selectRoleKeysByUsername(loginId.toString());
        return roleKeys == null ? Collections.emptyList() : roleKeys;
    }

    /**
     * 返回指定账号的权限集合，当前项目使用角色控制，暂无细粒度权限
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }
}
