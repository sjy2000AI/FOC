package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormPayment;
import cn.wilmar.acrc.service.IAcrcFormPaymentService;
import cn.wilmar.acrc.mapper.AcrcFormPaymentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_payment(云砺财务基础数据-付款单)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:24
*/
@Service
public class AcrcFormPaymentServiceImpl extends ServiceImpl<AcrcFormPaymentMapper, AcrcFormPayment>
    implements IAcrcFormPaymentService {

    private final AcrcFormPaymentMapper acrcFormPaymentMapper;

    @Autowired
    public AcrcFormPaymentServiceImpl(AcrcFormPaymentMapper acrcFormPaymentMapper) {
        this.acrcFormPaymentMapper = acrcFormPaymentMapper;
    }

    @Override
    public int coverData(List<AcrcFormPayment> list) {
        return acrcFormPaymentMapper.coverData(list);
    }
}




