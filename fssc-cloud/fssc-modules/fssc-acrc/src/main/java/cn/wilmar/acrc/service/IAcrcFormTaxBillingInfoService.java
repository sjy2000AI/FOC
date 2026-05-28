package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo;
import cn.wilmar.acrc.domain.vo.TaxBillingInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_tax_billing_info(金税开票信息)】的数据库操作Service
* @createDate 2024-11-05 10:08:37
*/
public interface IAcrcFormTaxBillingInfoService extends IService<AcrcFormTaxBillingInfo> {

    /**
     * @MethodName: queryTaxBillingInfo
     * @Description: 查询金税开票信息
     * @Author: yangmingrui
     * @Date: 2024/11/5 13:49
     * @param: vatNumList 金税票号list
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo>
     */
    List<AcrcFormTaxBillingInfo> queryTaxBillingInfo(List<String> vatNumList);

    /**
     * @MethodName: saveBillingInfo
     * @Description: 接收金税开票信息
     * @Author: yangmingrui
     * @Date: 2024/11/28 17:42
     * @param: taxBillingInfoVo
     * @return: boolean
     */
    boolean saveBillingInfo(TaxBillingInfoVo taxBillingInfoVo);

}
