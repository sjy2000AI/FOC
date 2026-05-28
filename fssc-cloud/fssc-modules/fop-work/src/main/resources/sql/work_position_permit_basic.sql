-- 基本权限信息表：用于维护员工在不同岗位类型下的基础权限、成熟期起算与失效信息
-- 建议由 DBA 在对应环境执行

CREATE TABLE IF NOT EXISTS work_position_permit_basic (
  id                       VARCHAR(64)  NOT NULL PRIMARY KEY,
  user_code                VARCHAR(64)  NOT NULL,
  post_code                CHAR(1)      NOT NULL COMMENT '岗位类型：1主岗 2跨岗 3兼岗',
  bill_type                VARCHAR(128) NOT NULL COMMENT '单据类型',
  first_get_date           DATE         NULL COMMENT '首次获得日期',
  last_update_date         DATE         NULL COMMENT '最近更新日期',
  maturity_calc_start_date DATE         NULL COMMENT '成熟期计算启始日期',
  invalid_date             DATE         NULL COMMENT '失效日期',
  create_by                VARCHAR(64)  NULL,
  create_time              DATETIME     NULL,
  update_by                VARCHAR(64)  NULL,
  update_time              DATETIME     NULL,
  is_deleted               CHAR(1)      NOT NULL DEFAULT '0'
);

CREATE INDEX idx_wppb_user_code ON work_position_permit_basic (user_code);
CREATE INDEX idx_wppb_user_post_bill ON work_position_permit_basic (user_code, post_code, bill_type);

