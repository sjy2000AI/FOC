package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.vo.LoanBusinessReasonVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_loan_business_reason(ccp借贷项可开票类型)】的数据库操作Service
 * @createDate 2024-03-18 10:00:52
 */
public interface ICfgLoanBusinessReasonService extends IService<CfgLoanBusinessReason> {

    List<CfgLoanBusinessReason> searchCfgLoanBusinessReason(LoanBusinessReasonVo voData);
}
