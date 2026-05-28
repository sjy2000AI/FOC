package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_rpt_contract_deduction_record(合同条款扣费记录表)】的数据库操作Service
* @createDate 2025-08-23 10:29:54
*/
public interface IAcrcRptContractDeductionRecordService extends IService<AcrcRptContractDeductionRecord> {
    // 更新合同条款报表数据
    void syncCcp2Data(List<AcrcRptContractDeductionRecord> input);

    /**
     * @Description 查询合同条款报表
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.ContractDeductionDto>
     */
    List<ContractDeductionDto> searchContractDeductionRecordPage(ContractDeductionFilterVO filter);
}
