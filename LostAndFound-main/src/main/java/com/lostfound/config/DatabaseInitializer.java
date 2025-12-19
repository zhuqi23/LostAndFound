package com.lostfound.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        log.info("Checking database tables...");
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Comment Table
            String createCommentTable = "CREATE TABLE IF NOT EXISTS `comment` (" +
                    "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                    "`post_id` bigint(20) NOT NULL COMMENT '帖子ID'," +
                    "`user_id` bigint(20) NOT NULL COMMENT '评论者ID'," +
                    "`content` varchar(500) NOT NULL COMMENT '评论内容'," +
                    "`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间'," +
                    "PRIMARY KEY (`id`)," +
                    "KEY `idx_post_id` (`post_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';";
            stmt.execute(createCommentTable);

            // 2. Subscription Table
            String createSubTable = "CREATE TABLE IF NOT EXISTS `subscription` (" +
                    "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                    "`user_id` bigint(20) NOT NULL COMMENT '订阅者ID'," +
                    "`keyword` varchar(50) NOT NULL COMMENT '订阅关键词'," +
                    "`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '订阅时间'," +
                    "PRIMARY KEY (`id`)," +
                    "KEY `idx_user_id` (`user_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订阅表';";
            stmt.execute(createSubTable);

            // 3. Notification Table
            String createNotiTable = "CREATE TABLE IF NOT EXISTS `notification` (" +
                    "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID'," +
                    "`user_id` bigint(20) NOT NULL COMMENT '接收者ID'," +
                    "`type` int(11) NOT NULL COMMENT '类型：1-新评论，2-关键词匹配'," +
                    "`title` varchar(100) DEFAULT NULL COMMENT '消息标题'," +
                    "`content` varchar(500) DEFAULT NULL COMMENT '消息内容'," +
                    "`related_id` bigint(20) DEFAULT NULL COMMENT '关联ID（帖子ID）'," +
                    "`is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读'," +
                    "`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "PRIMARY KEY (`id`)," +
                    "KEY `idx_user_id` (`user_id`)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';";
            stmt.execute(createNotiTable);
            
            log.info("Database tables check/init completed.");
        } catch (Exception e) {
            log.error("Database initialization failed", e);
        }
    }
}
