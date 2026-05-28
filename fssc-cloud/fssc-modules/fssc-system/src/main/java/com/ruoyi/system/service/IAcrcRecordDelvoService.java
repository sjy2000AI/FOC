package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.AcrcRecordDelvo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_record_delvo(提单行项目对账记录)】的数据库操作Service
* @createDate 2024-05-07 15:45:15
*/
public interface IAcrcRecordDelvoService extends IService<AcrcRecordDelvo> {

    /**
     * @MethodName: deleteRecord
     * @Description: 删除对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/7 16:27
     * @param: list
     */
    boolean deleteRecord(List<AcrcRecordDelvo> list);

}
