package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_contract_deduct_detail(合同费用扣费记录明细)】的数据库操作Mapper
* @createDate 2025-11-25 21:01:29
* @Entity cn.wilmar.acrc.domain.AcrcFormContractDeductDetail
*/
public interface AcrcFormContractDeductDetailMapper extends BaseMapper<AcrcFormContractDeductDetail> {

    List<ContractDeductionDto> getContractDeductionRecordList(@Param("filter") List<ContractDeductionDto> filter);
}




