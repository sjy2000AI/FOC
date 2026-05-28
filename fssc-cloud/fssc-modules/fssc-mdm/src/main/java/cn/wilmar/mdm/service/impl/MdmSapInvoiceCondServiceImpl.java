package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.mdm.mapper.MdmSapInvoiceCondMapper;
import cn.wilmar.mdm.service.IMdmSapInvoiceCondService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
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
    public int delete(List<String> vbelnList) {
        if (CollUtil.isEmpty(vbelnList)) {
            return 0;
        }
        // 每1000个系统发票号处理一次
        int batchSize = 1000;
        int totalDeleted = 0;

        for (List<String> partition : ListUtil.partition(vbelnList, batchSize)) {
            totalDeleted += this.baseMapper.delete(new LambdaQueryWrapper<MdmSapInvoiceCond>()
                    .in(MdmSapInvoiceCond::getVbeln, partition));
        }
        return totalDeleted;
    }

    @Override
    public int saveOrUpdate(List<MdmSapInvoiceCond> list) {
        return this.baseMapper.saveOrUpdate(list);
    }
}




