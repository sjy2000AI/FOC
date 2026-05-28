package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcCheckInvoiceItem;
import cn.wilmar.acrc.mapper.AcrcCheckInvoiceItemMapper;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AcrcCheckInvoiceItemServiceImpl extends ServiceImpl<AcrcCheckInvoiceItemMapper, AcrcCheckInvoiceItem> implements IAcrcCheckInvoiceItemService {
}
