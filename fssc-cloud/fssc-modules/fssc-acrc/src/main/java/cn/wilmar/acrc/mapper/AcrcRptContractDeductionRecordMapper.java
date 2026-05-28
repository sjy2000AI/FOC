package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_rpt_contract_deduction_record(合同条款扣费记录表)】的数据库操作Mapper
* @createDate 2025-08-23 10:29:54
* @Entity cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord
*/
public interface AcrcRptContractDeductionRecordMapper extends BaseMapper<AcrcRptContractDeductionRecord> {

    /**
     * 同步Ccp2数据，根据：合同条款编码，附加编号，内部审批单号判断是新增还是更新
     * @param input  数据
     */
    void batchSaveOrUpdate(@Param("input") List<AcrcRptContractDeductionRecord> input);

    /**
     * @Description 查询合同条款报表
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.ContractDeductionDto>
     */
    List<ContractDeductionDto> searchContractDeductionRecordPage(@Param("filter") ContractDeductionFilterVO filter);
}




