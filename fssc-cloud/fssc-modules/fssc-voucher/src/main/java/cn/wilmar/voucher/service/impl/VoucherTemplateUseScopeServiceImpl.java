package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherTemplateUseScope;
import cn.wilmar.voucher.mapper.VoucherTemplateUseScopeMapper;
import cn.wilmar.voucher.service.IVoucherTemplateUseScopeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VoucherTemplateUseScopeServiceImpl extends ServiceImpl<VoucherTemplateUseScopeMapper, VoucherTemplateUseScope> implements IVoucherTemplateUseScopeService {
    /**
     * @see #deleteByTemplateId(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean deleteByTemplateId(Long templateId) {
        return this.lambdaUpdate()
                .eq(VoucherTemplateUseScope::getTemplateId, templateId)
                .remove();
    }

    /**
     * @see #listByTemplateId(Long)
     */
    @Slave
    @Override
    public List<VoucherTemplateUseScope> listByTemplateId(Long templateId) {
        return this.baseMapper.selectByTemplateId(templateId);
    }

    /**
     * @see #batchSave(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean batchSave(List<VoucherTemplateUseScope> voucherTemplateUseScopeList) {
        return this.saveBatch(voucherTemplateUseScopeList);
    }
}
