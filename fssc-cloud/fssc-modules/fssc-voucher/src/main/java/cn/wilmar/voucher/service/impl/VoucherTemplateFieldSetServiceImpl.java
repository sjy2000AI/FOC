package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherTemplateFieldSet;
import cn.wilmar.voucher.mapper.VoucherTemplateFieldSetMapper;
import cn.wilmar.voucher.service.IVoucherTemplateFieldSetService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoucherTemplateFieldSetServiceImpl extends ServiceImpl<VoucherTemplateFieldSetMapper, VoucherTemplateFieldSet> implements IVoucherTemplateFieldSetService {
    /**
     * @see #selectList(VoucherTemplateFieldSet)
     */
    @Slave
    @Override
    public List<VoucherTemplateFieldSet> selectList(VoucherTemplateFieldSet voucherTemplateFieldSet) {
        return this.baseMapper.selectListByCondition(voucherTemplateFieldSet);
    }

    /**
     * @see #selectByFieldId(String, Integer)
     */
    @Slave
    @Override
    public VoucherTemplateFieldSet selectByFieldId(String fieldId, Integer fieldPosition) {
        return this.lambdaQuery()
                .eq(VoucherTemplateFieldSet::getFieldId, fieldId)
                .eq(VoucherTemplateFieldSet::getFieldPosition, fieldPosition)
                .one();
    }
}
