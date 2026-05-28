package cn.wilmar.acrc.mapper;


import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.domain.dto.RuleAvCreditDto;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.AcrcCustomerAvCreditDto;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_ca(智能对账客户清账方式)】的数据库操作Mapper
 * @createDate 2023-12-26 08:40:03
 * @Entity cn.wilmar.acrc.domain.AcrcFormRuleCa
 */
public interface AcrcFormRuleCaMapper extends BaseMapper<AcrcFormRuleCa> {
    List<RuleAvCreditDto> getRuleAvCreditDtoList(List<AcrcCustomerAvCreditDto> input);

    int updateRuleAvCreditById(List<RuleAvCreditDto> input);
}