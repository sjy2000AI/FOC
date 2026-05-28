package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.AcrcRecordDelvo;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.service.IAcrcRecordDelvoService;
import com.ruoyi.system.mapper.AcrcRecordDelvoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_record_delvo(提单行项目对账记录)】的数据库操作Service实现
* @createDate 2024-05-07 15:45:15
*/
@Service
public class AcrcRecordDelvoServiceImpl extends ServiceImpl<AcrcRecordDelvoMapper, AcrcRecordDelvo>
    implements IAcrcRecordDelvoService {

    @Autowired
    AcrcRecordDelvoMapper acrcRecordDelvoMapper;

    @Override
    public boolean deleteRecord(List<AcrcRecordDelvo> list) {
        int batchSize = 1000; // 每批的大小
        List<MdmSapDelvoItem> finalResult = new ArrayList<>();

        for (int i = 0; i < list.size(); i += batchSize) {
            int end = Math.min(i + batchSize, list.size());
            List<AcrcRecordDelvo> batchList = list.subList(i, end);
            // 调用 MyBatis 方法进行删除
            acrcRecordDelvoMapper.deleteRecords(batchList);
        }

        return true;
    }
}




