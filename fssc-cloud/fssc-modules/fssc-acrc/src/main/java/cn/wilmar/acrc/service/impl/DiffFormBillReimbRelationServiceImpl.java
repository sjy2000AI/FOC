package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.dto.BillDiscountReimbFormInfoDTO;
import cn.wilmar.acrc.mapper.DiffFormBillReimbRelationMapper;
import cn.wilmar.acrc.service.IDiffFormBillReimbRelationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_bill_reimb_relation(票折费用与报销单关联关系表)】的数据库操作Service实现
 * @createDate 2025-08-22 14:18:17
 */
@Service
public class DiffFormBillReimbRelationServiceImpl extends ServiceImpl<DiffFormBillReimbRelationMapper, DiffFormBillReimbRelation>
        implements IDiffFormBillReimbRelationService {


    @Override
    public List<BillDiscountReimbFormInfoDTO> getBillDiscountReimbFormInfo(List<String> billBusinessIds) {
        return null;
    }

    @Slave
    @Override
    public List<DiffFormBillReimbRelation> listByCondition(DiffFormBillReimbRelation filter) {
        return this.lambdaQuery()
                .eq(StringUtils.isNotEmpty(filter.getBillBusinessId()), DiffFormBillReimbRelation::getBillBusinessId, filter.getBillBusinessId())
                .eq(null != filter.getBillItemId() && filter.getBillItemId() > 0L, DiffFormBillReimbRelation::getBillItemId, filter.getBillItemId())
                .eq(StringUtils.isNotEmpty(filter.getReimbBusinessId()), DiffFormBillReimbRelation::getReimbBusinessId, filter.getReimbBusinessId())
                .eq(DiffFormBillReimbRelation::getDeleteFlag, filter.getDeleteFlag())
                .list();
    }

    @Override
    public boolean deleteByReimbBusinessId(List<String> reimbBusinessIds) {
        return this.lambdaUpdate()
                .set(DiffFormBillReimbRelation::getDeleteFlag, CommonConstants.DELETED)
                .in(DiffFormBillReimbRelation::getReimbBusinessId, reimbBusinessIds)
                .update();
    }
}




