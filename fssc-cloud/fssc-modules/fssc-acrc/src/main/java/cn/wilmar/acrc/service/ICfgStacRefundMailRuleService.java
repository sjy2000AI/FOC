package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.dto.CfgStacRefundMailRuleDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【cfg_stac_refund_mail_rule(回款明细邮件抓取规则配置表)】的数据库操作Service
 * @createDate 2025-03-05 13:19:41
 */
public interface ICfgStacRefundMailRuleService extends IService<CfgStacRefundMailRule> {

    /**
     * 查询回款明细邮件抓取规则配置信息
     *
     * @param cfgStacRefundMailRuleVo 查询条件
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgStacRefundMailRule>
     * @author: zhanliangliang
     * @time: 2025/3/6 10:57
     */
    List<CfgStacRefundMailRuleDto> getRuleList(CfgStacRefundMailRuleVO cfgStacRefundMailRuleVo);

    /**
     * 根据自增ID保存或者更新数据
     *
     * @param cfgStacRefundMailRule 回款明细邮件抓取规则配置信息
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/3/6 10:57
     */
    boolean saveOrUpdateMailRule(CfgStacRefundMailRule cfgStacRefundMailRule);

    /**
     * 根据抓取区域查询抓取类型下拉框
     *
     * @param areaId 抓取区域
     * @return:
     * @author: zhanliangliang
     * @time: 2025/3/10 14:38
     */
    List<MasterData> getFetchTypeList(String areaId);


    /**
     * 获取邮件抓取区域下拉框
     *
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2025/3/5 16:15
     */
    List<MasterData> getMailFetchAreaList();

    /**
     * 获取AI大模型提示词下拉框
     *
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * @author: zhanliangliang
     * @time: 2025/3/11 15:17
     */
    List<MasterData> getAiPromptList();

    boolean deleteByIds(Long[] ids);
}
