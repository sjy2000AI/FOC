-- MySQL 索引优化：定时任务按 send_status + remind_type + plan_send_time 查询
-- 建议在低峰执行
CREATE INDEX idx_train_notice_task_send_remind_time
    ON train_notice_task (send_status, remind_type, plan_send_time);

