package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【cfg_stac_refund_mail_rule(回款明细邮件抓取规则配置表)】的数据库操作Mapper
 * @createDate 2025-03-05 13:19:41
 * @Entity cn.wilmar.acrc.domain.CfgStacRefundMailRule
 */
public interface CfgStacRefundMailRuleMapper extends BaseMapper<CfgStacRefundMailRule> {

    List<CfgStacRefundMailRule> getRuleList(@Param("cfgStacRefundMailRuleVo") CfgStacRefundMailRuleVO cfgStacRefundMailRuleVo);
}




