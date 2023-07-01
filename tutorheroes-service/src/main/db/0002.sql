DROP TABLE IF EXISTS tutorheroes_service.`undo_log`;

CREATE TABLE tutorheroes_service.`undo_log` (
                                                `id` bigint NOT NULL AUTO_INCREMENT,
                                                `branch_id` bigint NOT NULL,
                                                `xid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                                                `context` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                                                `rollback_info` longblob NOT NULL,
                                                `log_status` int NOT NULL,
                                                `log_created` datetime NOT NULL,
                                                `log_modified` datetime NOT NULL,
                                                PRIMARY KEY (`id`) USING BTREE,
                                                UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=397 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;