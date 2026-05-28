package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.service.IAcrcRptContractDeductionRecordService;
import cn.wilmar.acrc.mapper.AcrcRptContractDeductionRecordMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_rpt_contract_deduction_record(合同条款扣费记录表)】的数据库操作Service实现
* @createDate 2025-08-23 10:29:54
*/
@Service
public class AcrcRptContractDeductionRecordServiceImpl extends ServiceImpl<AcrcRptContractDeductionRecordMapper, AcrcRptContractDeductionRecord>
    implements IAcrcRptContractDeductionRecordService {

    @Override
    public void syncCcp2Data(List<AcrcRptContractDeductionRecord> input) {
        this.getBaseMapper().batchSaveOrUpdate(input);
    }

    @Override
    public List<ContractDeductionDto> searchContractDeductionRecordPage(ContractDeductionFilterVO filter) {
        return this.getBaseMapper().searchContractDeductionRecordPage(filter);
    }
}




