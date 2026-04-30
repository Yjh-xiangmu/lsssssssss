CREATE TABLE IF NOT EXISTS certificate (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '证书ID',
    cert_no         VARCHAR(30)  NOT NULL UNIQUE COMMENT '证书编号（格式：CERT-20260427-0001）',
    volunteer_id    BIGINT       NOT NULL COMMENT '志愿者ID',
    enrollment_id   BIGINT       NOT NULL COMMENT '报名记录ID',
    activity_id     BIGINT       NOT NULL COMMENT '活动ID',
    activity_title  VARCHAR(200) NOT NULL COMMENT '活动名称',
    volunteer_name  VARCHAR(50)  NOT NULL COMMENT '志愿者姓名',
    organizer_name  VARCHAR(50)  NOT NULL COMMENT '组织者姓名',
    issuer_community VARCHAR(100) NOT NULL COMMENT '颁布方（志愿者所在社区）',
    service_hours   DECIMAL(6,1) NOT NULL COMMENT '服务时长',
    service_date    DATE         NOT NULL COMMENT '服务日期',
    issue_date      DATETIME     NOT NULL COMMENT '发证日期',
    file_path       VARCHAR(500) NULL     COMMENT 'PDF文件存储路径',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '0未生成 1已生成',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_enrollment (enrollment_id),
    INDEX idx_volunteer (volunteer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者服务证书表';
