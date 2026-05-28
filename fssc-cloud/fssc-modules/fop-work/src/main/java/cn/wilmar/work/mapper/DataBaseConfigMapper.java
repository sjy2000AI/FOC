package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.DataBaseConfig;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

public interface DataBaseConfigMapper {
    /**
     * 调用存储过程：dynamic_alter_column_with_schema
     */
    @Select("CALL dynamic_alter_column_with_schema(" +
            "#{entity.dbName,jdbcType=VARCHAR}," +
            "#{entity.tableName,jdbcType=VARCHAR}," +
            "#{entity.columnName,jdbcType=VARCHAR}," +
            "#{entity.columnType,jdbcType=VARCHAR}," +
            "#{entity.defaultValue,jdbcType=VARCHAR}," +
            "#{entity.operType,jdbcType=VARCHAR}," +
            "#{entity.afterColumn,jdbcType=VARCHAR}," +
            "#{entity.oldColumnName,jdbcType=VARCHAR}," +
            "#{entity.columnComment,jdbcType=VARCHAR}," +
            "#{entity.isNull,jdbcType=VARCHAR}" +
            ")")
    @Options(statementType = StatementType.CALLABLE)
    void callAlterColumnProc(@Param("entity") DataBaseConfig dataBaseConfig);

    /**
     * 调用存储过程：dynamic_manage_table_records
     */
    @Select("CALL dynamic_manage_table_records(" +
            "#{entity.dbName,jdbcType=VARCHAR}," +
            "#{entity.tableName,jdbcType=VARCHAR}," +
            "#{entity.operType,jdbcType=VARCHAR}," +
            "#{entity.whereCondition,jdbcType=VARCHAR}," +
            "#{entity.setValue,jdbcType=VARCHAR}," +
            "#{entity.limitNum,jdbcType=INTEGER}," +
            "#{entity.remark,jdbcType=VARCHAR}" +
            ")")
    @Options(statementType = StatementType.CALLABLE)
    void callManageRecordProc(@Param("entity") DataBaseConfig dataBaseConfig);
}
