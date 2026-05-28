package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceItem;
import cn.wilmar.acrc.mapper.AcrcOnetimeInvoiceItemMapper;
import cn.wilmar.acrc.service.IAcrcOnetimeInvoiceItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AcrcOnetimeInvoiceItemServiceImpl extends ServiceImpl<AcrcOnetimeInvoiceItemMapper, AcrcOnetimeInvoiceItem> implements IAcrcOnetimeInvoiceItemService {
}
