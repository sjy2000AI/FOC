package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import cn.wilmar.voucher.mapper.VoucherDimensionAttrMapper;
import cn.wilmar.voucher.service.IVoucherDimensionAttrService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class VoucherDimensionAttrServiceImpl extends ServiceImpl<VoucherDimensionAttrMapper, VoucherDimensionAttr> implements IVoucherDimensionAttrService {
    /**
     * @see #selectList(VoucherDimensionAttr)
     */
    @Slave
    @Override
    public List<VoucherDimensionAttr> selectList(VoucherDimensionAttr voucherDimensionAttr) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(voucherDimensionAttr.getId()), VoucherDimensionAttr::getId, voucherDimensionAttr.getId())
                .eq(Objects.nonNull(voucherDimensionAttr.getDimensionId()), VoucherDimensionAttr::getDimensionId, voucherDimensionAttr.getDimensionId())
                .like(StringUtils.isNotBlank(voucherDimensionAttr.getAttrName()), VoucherDimensionAttr::getAttrName, voucherDimensionAttr.getAttrName())
                .eq(StringUtils.isNotBlank(voucherDimensionAttr.getAttrType()), VoucherDimensionAttr::getAttrType, voucherDimensionAttr.getAttrType())
                .eq(StringUtils.isNotBlank(voucherDimensionAttr.getAttrSource()), VoucherDimensionAttr::getAttrSource, voucherDimensionAttr.getAttrSource())
                .list();
    }
}
