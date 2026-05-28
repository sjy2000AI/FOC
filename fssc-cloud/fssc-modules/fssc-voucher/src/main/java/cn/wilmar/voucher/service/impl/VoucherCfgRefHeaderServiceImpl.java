package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import cn.wilmar.voucher.dto.VoucherCfgRefHeaderInfo;
import cn.wilmar.voucher.mapper.VoucherCfgRefHeaderMapper;
import cn.wilmar.voucher.service.IVoucherCfgRefHeaderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Service
public class VoucherCfgRefHeaderServiceImpl extends ServiceImpl<VoucherCfgRefHeaderMapper, VoucherCfgRefHeader> implements IVoucherCfgRefHeaderService {
    /**
     * @see #selectList(VoucherCfgRefHeader)
     */
    @Slave
    @Override
    public List<VoucherCfgRefHeader> selectList(VoucherCfgRefHeader voucherCfgRefHeader) {
        List<VoucherCfgRefHeader> voucherCfgRefHeaderList = this.lambdaQuery()
                .eq(Objects.nonNull(voucherCfgRefHeader.getId()), VoucherCfgRefHeader::getId, voucherCfgRefHeader.getId())
                .eq(Objects.nonNull(voucherCfgRefHeader.getRefId()), VoucherCfgRefHeader::getRefId, voucherCfgRefHeader.getRefId())
                .list();
        if (!CollectionUtils.isEmpty(voucherCfgRefHeaderList)) {
            voucherCfgRefHeaderList.forEach(item -> item.setVoucherCfgRefHeaderInfo(JSONUtil.toBean(item.getRefHeader(), VoucherCfgRefHeaderInfo.class)));
        }
        return voucherCfgRefHeaderList;
    }

    /**
     * @see #add(VoucherCfgRefHeader)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(VoucherCfgRefHeader voucherCfgRefHeader) {
        if (Objects.nonNull(voucherCfgRefHeader.getVoucherCfgRefHeaderInfo())) {
            voucherCfgRefHeader.setRefHeader(JSONUtil.toJsonStr(voucherCfgRefHeader.getVoucherCfgRefHeaderInfo()));
        }
        return this.saveOrUpdate(voucherCfgRefHeader);
    }
}