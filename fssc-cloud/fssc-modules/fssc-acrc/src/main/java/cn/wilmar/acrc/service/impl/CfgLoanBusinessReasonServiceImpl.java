package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.vo.LoanBusinessReasonVo;
import cn.wilmar.acrc.mapper.CfgLoanBusinessReasonMapper;
import cn.wilmar.acrc.service.ICfgLoanBusinessReasonService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author xinpu
 * @description 针对表【cfg_loan_business_reason(ccp借贷项可开票类型)】的数据库操作Service实现
 * @createDate 2024-03-18 10:00:52
 */
@Service
public class CfgLoanBusinessReasonServiceImpl extends ServiceImpl<CfgLoanBusinessReasonMapper, CfgLoanBusinessReason>
        implements ICfgLoanBusinessReasonService {
    @Override
    @Slave
    public List<CfgLoanBusinessReason> searchCfgLoanBusinessReason(LoanBusinessReasonVo voData) {
        // 处理过滤条件
        CfgLoanBusinessReason queryFilter = voData.getQueryFilter();
        CfgLoanBusinessReason filter = Optional.ofNullable(queryFilter).orElse(new CfgLoanBusinessReason());
        LambdaQueryWrapper<CfgLoanBusinessReason> qw = MultiVauleFilterUtil.buildFilterConditions(voData.getFilter(), CfgLoanBusinessReason.class);
        return Optional
                .ofNullable(super.list(qw.
                        eq(ObjectUtils.isNotEmpty(filter.getProcType()), CfgLoanBusinessReason::getProcType, filter.getProcType())
                        .eq(ObjectUtils.isNotEmpty(filter.getYline()), CfgLoanBusinessReason::getYline, filter.getYline())
                        .eq(ObjectUtils.isNotEmpty(filter.getOrderType()), CfgLoanBusinessReason::getOrderType, filter.getOrderType())
                        .eq(ObjectUtils.isNotEmpty(filter.getBusiReason()), CfgLoanBusinessReason::getBusiReason, filter.getBusiReason())
                        .orderByAsc(CfgLoanBusinessReason::getOrderType)))
                .orElse(new ArrayList<>());
    }
}