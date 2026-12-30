package com.mall.config;

import cn.dev33.satoken.stp.StpInterface;
import com.mall.entity.User;
import com.mall.mapper.UserMapper;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限/角色数据源：从数据库读取当前登录用户角色
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    private final UserMapper userMapper;

    public StpInterfaceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        User user = userMapper.findById(Long.valueOf(loginId.toString()));
        if (user == null) return Collections.emptyList();
        return Collections.singletonList(user.getRole());
    }
}
