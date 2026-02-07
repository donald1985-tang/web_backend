package com.example.web_backend.system.config;

import com.example.web_backend.system.entity.SysRole;
import com.example.web_backend.system.entity.SysUser;
import com.example.web_backend.system.entity.SysUserRole;
import com.example.web_backend.system.mapper.SysRoleMapper;
import com.example.web_backend.system.mapper.SysUserMapper;
import com.example.web_backend.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据初始化器
 * 在应用启动时插入初始用户和角色数据
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n=== 开始初始化用户和角色数据 ===");

        // 1. 检查是否已存在测试数据
        List<SysUser> existingUsers = userMapper.selectList(null);
        if (!existingUsers.isEmpty()) {
            System.out.println("✅ 数据已存在，跳过初始化");
            return;
        }

        // 2. 创建角色
        createRoles();

        // 3. 创建用户
        createUsers();

        // 4. 分配角色
        assignRoles();

        System.out.println("🎉 用户和角色数据初始化完成！");
        System.out.println("\n=== 初始化数据详情 ===");
        System.out.println("👤 用户列表：");
        userMapper.selectList(null).forEach(user -> 
            System.out.println("  - ID: " + user.getId() + ", 用户名: " + user.getUsername() + ", 昵称: " + user.getNickname())
        );
        System.out.println("\n👥 角色列表：");
        roleMapper.selectList(null).forEach(role -> 
            System.out.println("  - ID: " + role.getId() + ", 角色名称: " + role.getRoleName() + ", 角色编码: " + role.getRoleCode())
        );
    }

    private void createRoles() {
        // 检查角色是否已存在
        List<SysRole> existingRoles = roleMapper.selectList(null);
        if (!existingRoles.isEmpty()) {
            System.out.println("✅ 角色已存在，跳过创建");
            return;
        }

        // 超级管理员角色
        SysRole superAdminRole = new SysRole();
        superAdminRole.setRoleName("超级管理员");
        superAdminRole.setRoleCode("SUPER_ADMIN");
        superAdminRole.setRoleSort(1);
        superAdminRole.setDataScope(1); // 1-全部数据
        superAdminRole.setStatus(1);
        roleMapper.insert(superAdminRole);

        // 系统管理员角色
        SysRole adminRole = new SysRole();
        adminRole.setRoleName("系统管理员");
        adminRole.setRoleCode("ADMIN");
        adminRole.setRoleSort(2);
        adminRole.setDataScope(3); // 3-本部门
        adminRole.setStatus(1);
        roleMapper.insert(adminRole);

        // 普通用户角色
        SysRole userRole = new SysRole();
        userRole.setRoleName("普通用户");
        userRole.setRoleCode("USER");
        userRole.setRoleSort(3);
        userRole.setDataScope(5); // 5-仅本人
        userRole.setStatus(1);
        roleMapper.insert(userRole);

        System.out.println("✅ 角色创建完成");
    }

    private void createUsers() {
        // 检查用户是否已存在
        List<SysUser> existingUsers = userMapper.selectList(null);
        if (!existingUsers.isEmpty()) {
            System.out.println("✅ 用户已存在，跳过创建");
            return;
        }

        // 超级管理员用户（密码: admin123）
        SysUser superAdmin = new SysUser();
        superAdmin.setUsername("admin");
        superAdmin.setPassword("$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6");
        superAdmin.setNickname("超级管理员");
        superAdmin.setEmail("admin@example.com");
        superAdmin.setPhone("13800138000");
        superAdmin.setStatus(1);
        userMapper.insert(superAdmin);

        // 系统管理员用户（密码: admin123）
        SysUser admin = new SysUser();
        admin.setUsername("manager");
        admin.setPassword("$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU5XbDQL8I6");
        admin.setNickname("系统管理员");
        admin.setEmail("manager@example.com");
        admin.setPhone("13800138001");
        admin.setStatus(1);
        userMapper.insert(admin);

        // 普通用户（密码: user123）
        SysUser user = new SysUser();
        user.setUsername("user");
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAtN2");
        user.setNickname("普通用户");
        user.setEmail("user@example.com");
        user.setPhone("13800138002");
        user.setStatus(1);
        userMapper.insert(user);

        System.out.println("✅ 用户创建完成");
    }

    private void assignRoles() {
        // 检查角色分配是否已存在
        List<SysUserRole> existingRelations = userRoleMapper.selectList(null);
        if (!existingRelations.isEmpty()) {
            System.out.println("✅ 角色分配已存在，跳过分配");
            return;
        }

        // 获取用户和角色
        SysUser adminUser = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysUser>().eq("username", "admin"));
        SysUser managerUser = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysUser>().eq("username", "manager"));
        SysUser normalUser = userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysUser>().eq("username", "user"));

        SysRole superAdminRole = roleMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysRole>().eq("role_code", "SUPER_ADMIN"));
        SysRole adminRole = roleMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysRole>().eq("role_code", "ADMIN"));
        SysRole userRole = roleMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysRole>().eq("role_code", "USER"));

        if (adminUser != null && superAdminRole != null) {
            SysUserRole superAdminRelation = new SysUserRole();
            superAdminRelation.setUserId(adminUser.getId());
            superAdminRelation.setRoleId(superAdminRole.getId());
            userRoleMapper.insert(superAdminRelation);
        }

        if (managerUser != null && adminRole != null) {
            SysUserRole adminRelation = new SysUserRole();
            adminRelation.setUserId(managerUser.getId());
            adminRelation.setRoleId(adminRole.getId());
            userRoleMapper.insert(adminRelation);
        }

        if (normalUser != null && userRole != null) {
            SysUserRole userRelation = new SysUserRole();
            userRelation.setUserId(normalUser.getId());
            userRelation.setRoleId(userRole.getId());
            userRoleMapper.insert(userRelation);
        }

        System.out.println("✅ 角色分配完成");
    }
}
