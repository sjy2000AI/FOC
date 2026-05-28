package cn.wilmar.work.domain;

import lombok.Data;

@Data
public class DataBaseConfig {
    // 公共参数
    private String dbName;
    private String tableName;

    // 表字段操作专属参数 dynamic_alter_column_with_schema
    private String columnName;
    private String columnType;
    private String defaultValue;
    private String operType;
    private String afterColumn;
    private String oldColumnName;
    private String columnComment;
    private String isNull;

    // 表记录操作专属参数 dynamic_manage_table_records
    private String whereCondition;
    private String setValue;
    private Integer limitNum;
    private String remark;
}
