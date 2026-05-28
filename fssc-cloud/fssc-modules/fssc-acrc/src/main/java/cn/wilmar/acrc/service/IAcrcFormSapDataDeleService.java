package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormSapDataDele;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_sap_data_dele(对账我司删除数据)】的数据库操作Service
* @createDate 2025-10-27 20:32:16
*/
public interface IAcrcFormSapDataDeleService extends IService<AcrcFormSapDataDele> {

    /**
     * @MethodName: getDeleSapData
     * @Description: 获取删除的我司sap数据
     * @Author: yangmingrui
     * @Date: 2025/11/3 22:03
     * @param: salesOrg
     * @param: cust
     * @param: bu
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormSapDataDele>
     */
    List<AcrcFormSapDataDele> getDeleSapData(String salesOrg, String cust, String bu, String batchNo);

}
