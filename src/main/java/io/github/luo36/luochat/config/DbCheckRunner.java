// 数据库连通测试类
package io.github.luo36.luochat.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class DbCheckRunner implements ApplicationRunner {
    private final DataSource dataSource;
    public DbCheckRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        try (Connection conn = dataSource.getConnection()) {
//            System.out.println("OK");
//            System.out.println("数据库："+conn.getMetaData().getDatabaseProductName());
//            System.out.println("版本："+conn.getMetaData().getDatabaseProductVersion());
//            System.out.println("Url："+conn.getMetaData().getURL());
//        }
    }
}
