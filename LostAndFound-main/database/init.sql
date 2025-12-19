-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS `lost_and_found` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `lost_and_found`;

-- 2. 创建用户表 (对应 Java 实体: com.lostfound.domain.po.User)
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` varchar(64) NOT NULL COMMENT '微信用户唯一标识',
  `name` varchar(32) DEFAULT NULL COMMENT '用户姓名',
  `phone` varchar(11) DEFAULT NULL COMMENT '手机号码',
  `sex` char(1) DEFAULT '0' COMMENT '性别：0-女，1-男',
  `avatar` varchar(255) DEFAULT NULL COMMENT '用户头像URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`) USING BTREE COMMENT 'openid唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领小程序用户表';

-- 3. 插入用户模拟数据
INSERT INTO `user` (`openid`, `name`, `phone`, `sex`, `avatar`, `create_time`) VALUES
('openid_test_001', '张三', '13800138001', '1', 'https://tdesign.gtimg.com/miniprogram/template/avatar1.png', NOW()),
('openid_test_002', '李四', '13900139002', '0', 'https://tdesign.gtimg.com/miniprogram/template/avatar2.png', NOW()),
('openid_test_003', '王五', '15000150003', '1', 'https://tdesign.gtimg.com/miniprogram/template/avatar3.png', NOW());

-- 4. 创建物品信息表 (对应 Java 实体: com.lostfound.domain.po.Post)
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '发布者ID',
  `type` int(11) NOT NULL COMMENT '类型：0-失物(寻物)，1-招领(捡到)',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `description` text NOT NULL COMMENT '详细描述',
  `images` varchar(1000) DEFAULT NULL COMMENT '图片URL，逗号分隔',
  `location` varchar(100) NOT NULL COMMENT '地点',
  `time` varchar(50) DEFAULT NULL COMMENT '发生时间',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系电话',
  `status` int(11) DEFAULT '0' COMMENT '状态：0-进行中，1-已完成',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物招领帖子表';

-- 5. 插入物品模拟数据
INSERT INTO `post` (`user_id`, `type`, `title`, `description`, `location`, `time`, `contact_name`, `contact_phone`, `status`, `create_time`) VALUES
(1, 0, '丢失黑色钱包', '在食堂二楼丢失一个黑色钱包，内有身份证', '第二食堂', '2023-10-20', '张三', '13800138001', 0, NOW()),
(2, 1, '捡到一串钥匙', '在图书馆门口捡到一串钥匙，有哆啦A梦挂件', '图书馆', '2023-10-21', '李四', '13900139002', 0, NOW());
