package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormPaymentItem;
import cn.wilmar.acrc.service.IAcrcFormPaymentItemService;
import cn.wilmar.acrc.mapper.AcrcFormPaymentItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_payment_item(云砺财务基础数据-付款单行项目)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:24
*/
@Service
public class AcrcFormPaymentItemServiceImpl extends ServiceImpl<AcrcFormPaymentItemMapper, AcrcFormPaymentItem>
    implements IAcrcFormPaymentItemService {

    private final AcrcFormPaymentItemMapper acrcFormPaymentItemMapper;

    @Autowired
    public AcrcFormPaymentItemServiceImpl(AcrcFormPaymentItemMapper acrcFormPaymentItemMapper) {
        this.acrcFormPaymentItemMapper = acrcFormPaymentItemMapper;
    }

    @Override
    public int coverData(List<AcrcFormPaymentItem> list) {
        return acrcFormPaymentItemMapper.coverData(list);
    }
}




