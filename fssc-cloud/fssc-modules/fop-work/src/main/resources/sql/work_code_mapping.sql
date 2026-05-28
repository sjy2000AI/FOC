-- 编码映射字典表：用于把业务编码映射为外部系统ID等
-- 建议由 DBA 在对应环境执行

CREATE TABLE IF NOT EXISTS work_code_mapping (
  id              VARCHAR(64)  NOT NULL PRIMARY KEY,
  map_type         VARCHAR(128) NOT NULL,
  source_key       VARCHAR(256) NOT NULL,
  target_value     VARCHAR(256) NULL,
  remark           VARCHAR(512) NULL,
  sort_no          BIGINT       NULL,
  create_by        VARCHAR(64)  NULL,
  create_time      DATETIME     NULL,
  update_by        VARCHAR(64)  NULL,
  update_time      DATETIME     NULL,
  is_deleted       CHAR(1)      NOT NULL DEFAULT '0'
);

CREATE INDEX idx_work_code_mapping_type_key ON work_code_mapping (map_type, source_key);

-- SuggestionServiceImpl 映射初始化数据
-- 1) 提案类型编码 -> OA 主数据 ID
INSERT INTO work_code_mapping (id, map_type, source_key, target_value, remark, sort_no, is_deleted)
VALUES
('1217778762266861570', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02007', '1217778762266861570', 'proposalTypeCode 映射', 7, '0'),
('1217778740649418754', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02006', '1217778740649418754', 'proposalTypeCode 映射', 6, '0'),
('1217778723654098947', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02005', '1217778723654098947', 'proposalTypeCode 映射', 5, '0'),
('1217778702078599170', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02004', '1217778702078599170', 'proposalTypeCode 映射', 4, '0'),
('1207321010766053377', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02003', '1207321010766053377', 'proposalTypeCode 映射', 3, '0'),
('1207320985029804033', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02002', '1207320985029804033', 'proposalTypeCode 映射', 2, '0'),
('1207320963487858690', 'SUGGESTION_PROPOSAL_TYPE_CODE_TO_OA_ID', 'S02001', '1207320963487858690', 'proposalTypeCode 映射', 1, '0');

-- 2) 需求模块 -> OA 主数据 ID
INSERT INTO work_code_mapping (id, map_type, source_key, target_value, remark, sort_no, is_deleted)
VALUES
('1203686373210488855', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '生产', '1203686373210488855', 'demandCode 映射', 1, '0'),
('1203686373210488854', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '档案管理', '1203686373210488854', 'demandCode 映射', 2, '0'),
('1203686373210488853', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '工程资产', '1203686373210488853', 'demandCode 映射', 3, '0'),
('1203686373210488852', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '物流', '1203686373210488852', 'demandCode 映射', 4, '0'),
('1203686373210488851', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '共享运营', '1203686373210488851', 'demandCode 映射', 5, '0'),
('1203686373210488850', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '共享运维', '1203686373210488850', 'demandCode 映射', 6, '0'),
('1203686373210488849', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '订单共享', '1203686373210488849', 'demandCode 映射', 7, '0'),
('1203686373210488848', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '应收共享', '1203686373210488848', 'demandCode 映射', 8, '0'),
('1203686373210488847', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '主数据共享', '1203686373210488847', 'demandCode 映射', 9, '0'),
('1203686373210488846', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '支付共享', '1203686373210488846', 'demandCode 映射', 10, '0'),
('1203686373210488845', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '应付共享', '1203686373210488845', 'demandCode 映射', 11, '0'),
('1203686373210488844', 'SUGGESTION_DEMAND_CODE_TO_OA_ID', '费用共享', '1203686373210488844', 'demandCode 映射', 12, '0');

