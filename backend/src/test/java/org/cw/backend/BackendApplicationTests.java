package org.cw.backend;

import java.sql.Connection;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BackendApplicationTests {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Test
    void contextLoads() {
        // 连接DB测试
        try (Connection connection = java.sql.DriverManager.getConnection(dbUrl, dbUsername, dbPassword)) {
            System.out.println("数据库连接成功！");
        } catch (Exception e) {
            e.printStackTrace();
            assert false : "数据库连接失败！";
        }
    }

}
