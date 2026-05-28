package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.AcrcFuturesInvoiceItem;
import cn.wilmar.acrc.domain.mapper.AcrcFuturesInvoiceItemMapper;
import cn.wilmar.acrc.service.IAcrcFuturesInvoiceItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 期货开票行项目服务业务层处理
 */
@Service
public class AcrcFuturesInvoiceItemServiceImpl extends ServiceImpl<AcrcFuturesInvoiceItemMapper, AcrcFuturesInvoiceItem> implements IAcrcFuturesInvoiceItemService {
}