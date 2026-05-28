package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherDimensionGroup;
import cn.wilmar.voucher.mapper.VoucherDimensionGroupMapper;
import cn.wilmar.voucher.service.IVoucherDimensionGroupService;
import cn.wilmar.voucher.service.IVoucherDimensionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VoucherDimensionGroupServiceImpl extends ServiceImpl<VoucherDimensionGroupMapper, VoucherDimensionGroup> implements IVoucherDimensionGroupService {
    /**
     * 凭证维度分组
     */
    private final IVoucherDimensionService voucherDimensionService;

    @Autowired
    public VoucherDimensionGroupServiceImpl(IVoucherDimensionService voucherDimensionService) {
        this.voucherDimensionService = voucherDimensionService;
    }

    /**
     * @see #selectList(VoucherDimensionGroup)
     */
    @Slave
    @Override
    public List<VoucherDimensionGroup> selectList(VoucherDimensionGroup voucherDimensionGroup) {
        return this.baseMapper.selectByCondition(voucherDimensionGroup);
    }

    /**
     * @see #deleteById(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteById(Long id) {
        voucherDimensionService.deleteByGroupId(id);
        return this.removeById(id);
    }


    /**
     * @see #checkUnique(VoucherDimensionGroup)
     */
    @Slave
    @Override
    public void checkUnique(VoucherDimensionGroup voucherDimensionGroup) {
        VoucherDimensionGroup inDb = this.lambdaQuery()
                .eq(VoucherDimensionGroup::getGroupName, voucherDimensionGroup.getGroupName())
                .one();
        if (inDb != null && !inDb.getId().equals(voucherDimensionGroup.getId())) {
            throw new ServiceException("维度分组名称已存在");
        }
    }
}
