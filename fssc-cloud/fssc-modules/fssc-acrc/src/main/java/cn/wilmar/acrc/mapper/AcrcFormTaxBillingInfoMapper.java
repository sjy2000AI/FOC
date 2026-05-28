package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_tax_billing_info(金税开票信息)】的数据库操作Mapper
* @createDate 2024-11-05 10:08:37
* @Entity cn.wilmar.acrc.domain.AcrcFormTaxBillingInfo
*/
public interface AcrcFormTaxBillingInfoMapper extends BaseMapper<AcrcFormTaxBillingInfo> {

    /**
       * @MethodName: saveOrUpdate
       * @Description:
       * @Author: yangmingrui
       * @Date: 2024/11/28 18:02
       *
     * @param: list
       *
     * @return: int
       *
       */
    int coverData(List<AcrcFormTaxBillingInfo> list);

}




