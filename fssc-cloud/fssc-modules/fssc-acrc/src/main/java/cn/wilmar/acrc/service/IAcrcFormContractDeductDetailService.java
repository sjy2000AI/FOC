package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_contract_deduct_detail(合同费用扣费记录明细)】的数据库操作Service
 * @createDate 2025-11-25 21:01:29
 */
public interface IAcrcFormContractDeductDetailService extends IService<AcrcFormContractDeductDetail> {

    /**
     * 获取合同扣费记录列表
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord>
     */
    List<ContractDeductionDto> getContractDeductionRecordList(List<ContractDeductionDto> filter);

}
