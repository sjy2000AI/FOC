package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import com.ruoyi.system.service.IMdmSapInvoiceCondService;
import com.ruoyi.system.mapper.MdmSapInvoiceCondMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_sap_invoice_cond(销售发票定价)】的数据库操作Service实现
* @createDate 2025-09-19 16:40:07
*/
@Service
public class MdmSapInvoiceCondServiceImpl extends ServiceImpl<MdmSapInvoiceCondMapper, MdmSapInvoiceCond>
    implements IMdmSapInvoiceCondService {

    @Override
    public List<MdmSapInvoiceCond> selectByVbelnList(List<String> vbelnList) {
        return list(new LambdaQueryWrapper<MdmSapInvoiceCond>()
                .and(o -> ListUtil.partition(vbelnList, 800)
                        .forEach(sublist -> o.or().in(MdmSapInvoiceCond::getVbeln, sublist))));
    }
}




