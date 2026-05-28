package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherCfgGroup;
import cn.wilmar.voucher.mapper.VoucherCfgGroupMapper;
import cn.wilmar.voucher.service.IVoucherCfgGroupRefService;
import cn.wilmar.voucher.service.IVoucherCfgGroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VoucherCfgGroupServiceImpl extends ServiceImpl<VoucherCfgGroupMapper, VoucherCfgGroup> implements IVoucherCfgGroupService {
    /**
     * 凭证映射配置
     */
    private final IVoucherCfgGroupRefService voucherCfgGroupRefService;

    @Autowired
    public VoucherCfgGroupServiceImpl(IVoucherCfgGroupRefService voucherCfgGroupRefService) {
        this.voucherCfgGroupRefService = voucherCfgGroupRefService;
    }

    /**
     * @see #selectList(VoucherCfgGroup)
     */
    @Slave
    @Override
    public List<VoucherCfgGroup> selectList(VoucherCfgGroup voucherCfgGroup) {
        return this.baseMapper.selectByCondition(voucherCfgGroup);
    }


    /**
     * @see #delete(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean delete(Long id) {
        voucherCfgGroupRefService.deleteByGroupId(id);
        return this.removeById(id);
    }

    /**
     * @see #checkUnique(VoucherCfgGroup)
     */
    @Slave
    @Override
    public void checkUnique(VoucherCfgGroup voucherCfgGroup) {
        VoucherCfgGroup inDb = this.lambdaQuery()
                .eq(VoucherCfgGroup::getGroupName, voucherCfgGroup.getGroupName())
                .one();
        if (inDb != null && !inDb.getId().equals(voucherCfgGroup.getId())) {
            throw new ServiceException("凭证映射分组名称已存在");
        }
    }
}
