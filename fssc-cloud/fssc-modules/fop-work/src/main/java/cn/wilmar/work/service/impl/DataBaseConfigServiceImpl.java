package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DataBaseConfig;
import cn.wilmar.work.mapper.DataBaseConfigMapper;
import cn.wilmar.work.service.IDataBaseConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataBaseConfigServiceImpl implements IDataBaseConfigService {
    @Autowired
    private DataBaseConfigMapper dataBaseConfigMapper;

    @Override
    public void manageColumn(DataBaseConfig dataBaseConfig) {
        dataBaseConfigMapper.callAlterColumnProc(dataBaseConfig);
    }

    @Override
    public void manageRecord(DataBaseConfig dataBaseConfig) {
        dataBaseConfigMapper.callManageRecordProc(dataBaseConfig);
    }
}
