package com.dxxkxt.user.mapper;

import com.dxxkxt.common.mybatisPlus.mapper.BaseMapperPlus;
import com.dxxkxt.user.entity.UserRoleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserRoleMapper extends BaseMapperPlus<UserRoleMapper, UserRoleEntity> {

    /**
     * 按用户ID查询角色标识列表
     */
    @Select("SELECT r.role_key FROM user_role ur JOIN role r ON ur.role_id = r.id WHERE ur.user_id = #{userId}")
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 按用户名查询角色标识列表（Sa-Token 的 loginId 为用户名）
     */
    @Select("SELECT r.role_key FROM user_role ur JOIN role r ON ur.role_id = r.id JOIN user u ON ur.user_id = u.id WHERE u.username = #{username}")
    List<String> selectRoleKeysByUsername(@Param("username") String username);
}
