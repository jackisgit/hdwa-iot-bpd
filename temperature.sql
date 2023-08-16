USE `zz_originaldata`;

CREATE TABLE `temperature` (
  `id` varchar(80) NOT NULL COMMENT '主键',
  `point` varchar(40) NOT NULL DEFAULT '' COMMENT '报警记录id',
  `type` varchar(10) NOT NULL DEFAULT '0' COMMENT '0:环境温度 1:温控点位',
  `time` varchar(50) DEFAULT '' COMMENT '时间',
  `data` varchar(50) DEFAULT NULL COMMENT '温度结果',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00' COMMENT '更新时间',
  `duration` int(11) DEFAULT '0' COMMENT '每次五分钟',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='环境温度数据表';
