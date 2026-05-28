package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormPayment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_payment(云砺财务基础数据-付款单)】的数据库操作Service
* @createDate 2024-08-20 22:12:24
*/
public interface IAcrcFormPaymentService extends IService<AcrcFormPayment> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 15:05
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormPayment> list);

}
