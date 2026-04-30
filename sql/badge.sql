-- 勋章定义表
CREATE TABLE IF NOT EXISTS badge (
    id              INT AUTO_INCREMENT PRIMARY KEY COMMENT '勋章ID',
    name            VARCHAR(50)  NOT NULL COMMENT '勋章名称',
    description     VARCHAR(200) NOT NULL COMMENT '勋章描述',
    icon            VARCHAR(20)  NOT NULL COMMENT '勋章图标（Emoji）',
    condition_type  VARCHAR(30)  NOT NULL COMMENT '解锁条件类型: FIRST_SERVICE/HOURS_100/ACTIVITY_10/CONTINUOUS_3M/ALL_TYPE',
    condition_value INT          NOT NULL DEFAULT 1 COMMENT '条件阈值',
    level           INT          NOT NULL DEFAULT 1 COMMENT '勋章等级：1普通 2稀有 3传说',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序序号',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='勋章定义表';

-- 用户勋章关联表
CREATE TABLE IF NOT EXISTS user_badge (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    badge_id    INT      NOT NULL COMMENT '勋章ID',
    earn_time   DATETIME NOT NULL COMMENT '获得时间',
    UNIQUE KEY uk_user_badge (user_id, badge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户已获得勋章表';

-- 预置勋章数据
INSERT INTO badge (id, name, description, icon, condition_type, condition_value, level, sort_order) VALUES
(1, '初心勋章',   '完成首次志愿服务，开启公益之旅',           '🌱', 'FIRST_SERVICE',  1,   1, 1),
(2, '百小时勋章', '累计服务时长达到100小时，用行动诠释奉献',   '🔥', 'HOURS_100',      100, 2, 2),
(3, '活动达人',   '参与10次以上志愿活动，活跃在公益第一线',     '🏆', 'ACTIVITY_10',    10,  2, 3),
(4, '坚持不懈',   '连续3个月每月至少参加1次活动，持之以恒',     '🎖️', 'CONTINUOUS_3M',  3,   3, 4),
(5, '全能志愿者', '参与3种以上不同类型的活动，全面发展',       '🌍', 'ALL_TYPE',       3,   3, 5);
