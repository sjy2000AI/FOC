package cn.wilmar.work.service;

import cn.wilmar.work.domain.DataBaseConfig;

public interface IDataBaseConfigService {
    /**
     * 调用存储过程执行表字段操作
     */
    void manageColumn(DataBaseConfig dataBaseConfig);

    /**
     * 调用存储过程执行表记录操作
     */
    void manageRecord(DataBaseConfig dataBaseConfig);
}
