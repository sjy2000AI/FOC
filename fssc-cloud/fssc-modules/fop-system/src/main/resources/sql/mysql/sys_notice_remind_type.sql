-- MySQL：sys_notice 增加线下培训提醒类型字段（用于前端展示区分）
ALTER TABLE sys_notice
    ADD COLUMN remind_type VARCHAR(32) NULL COMMENT '提醒类型：SEND/BEFORE_10_MIN' AFTER notice_state;

