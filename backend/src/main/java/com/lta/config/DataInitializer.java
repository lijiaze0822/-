package com.lta.config;

import com.lta.entity.SysUser;
import com.lta.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userService.count() == 0) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setPhone("13800000001");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            userService.save(admin);

            SysUser dispatcher = new SysUser();
            dispatcher.setUsername("dispatcher1");
            dispatcher.setPassword(passwordEncoder.encode("123456"));
            dispatcher.setRealName("调度员张三");
            dispatcher.setPhone("13800000002");
            dispatcher.setRole("DISPATCHER");
            dispatcher.setStatus(1);
            userService.save(dispatcher);

            SysUser driver = new SysUser();
            driver.setUsername("driver1");
            driver.setPassword(passwordEncoder.encode("123456"));
            driver.setRealName("司机李四");
            driver.setPhone("13800000003");
            driver.setRole("DRIVER");
            driver.setStatus(1);
            userService.save(driver);

            log.info("已初始化默认用户: admin/admin123, dispatcher1/123456, driver1/123456");
        }
    }
}
