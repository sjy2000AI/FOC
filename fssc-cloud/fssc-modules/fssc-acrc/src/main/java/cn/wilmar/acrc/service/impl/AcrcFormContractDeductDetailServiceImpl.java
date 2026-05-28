package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.mapper.AcrcFormContractDeductDetailMapper;
import cn.wilmar.acrc.service.IAcrcFormContractDeductDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_contract_deduct_detail(合同费用扣费记录明细)】的数据库操作Service实现
 * @createDate 2025-11-25 21:01:29
 */
@Service
public class AcrcFormContractDeductDetailServiceImpl extends ServiceImpl<AcrcFormContractDeductDetailMapper, AcrcFormContractDeductDetail>
        implements IAcrcFormContractDeductDetailService {

    @Override
    public List<ContractDeductionDto> getContractDeductionRecordList(List<ContractDeductionDto> filter) {
        if (CollUtil.isEmpty(filter)) {
            return new ArrayList<>();
        }
        List<ContractDeductionDto> output = new ArrayList<>();
        List<List<ContractDeductionDto>> partition = ListUtil.partition(filter, 200);
        partition.forEach(subList -> output.addAll(this.getBaseMapper().getContractDeductionRecordList(subList)));
        return output;
    }
}