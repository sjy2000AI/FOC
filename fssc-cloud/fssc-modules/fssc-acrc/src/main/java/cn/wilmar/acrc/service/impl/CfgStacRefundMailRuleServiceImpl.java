package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.UUID;
import cn.wilmar.acrc.config.properties.MicrosoftGraphProperties;
import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import cn.wilmar.acrc.domain.dto.CfgStacRefundMailRuleDto;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.CfgStacRefundMailRuleVO;
import cn.wilmar.acrc.enums.MicrosoftMailEnum;
import cn.wilmar.acrc.mapper.CfgStacRefundMailRuleMapper;
import cn.wilmar.acrc.service.ICfgStacRefundMailRuleService;
import cn.wilmar.acrc.service.ICfgStacRepayDetailFieldsService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【cfg_stac_refund_mail_rule(回款明细邮件抓取规则配置表)】的数据库操作Service实现
 * @createDate 2025-03-05 13:19:41
 */
@Service
public class CfgStacRefundMailRuleServiceImpl extends ServiceImpl<CfgStacRefundMailRuleMapper, CfgStacRefundMailRule>
        implements ICfgStacRefundMailRuleService {


    private final CfgStacRefundMailRuleMapper cfgStacRefundMailRuleMapper;

    private final ICfgStacRepayDetailFieldsService cfgStacRepayDetailFieldsService;


    @Autowired
    public CfgStacRefundMailRuleServiceImpl(CfgStacRefundMailRuleMapper cfgStacRefundMailRuleMapper, ICfgStacRepayDetailFieldsService cfgStacRepayDetailFieldsService, MicrosoftGraphProperties graphProperties) {
        this.cfgStacRefundMailRuleMapper = cfgStacRefundMailRuleMapper;
        this.cfgStacRepayDetailFieldsService = cfgStacRepayDetailFieldsService;
    }


    @Override
    public List<CfgStacRefundMailRuleDto> getRuleList(CfgStacRefundMailRuleVO cfgStacRefundMailRuleVo) {
        List<CfgStacRefundMailRule> data = cfgStacRefundMailRuleMapper.getRuleList(cfgStacRefundMailRuleVo);
        List<CfgStacRefundMailRuleDto> mailRuleDtoList = BeanUtil.copyToList(data, CfgStacRefundMailRuleDto.class);
        mailRuleDtoList.forEach(item -> {
            //附件抓取类型描述赋值
            String attachFetchType = item.getAttachFetchType();
            String[] attachFetchTypeArray = StringUtils.isNotEmpty(attachFetchType) ? attachFetchType.split(",") : new String[0];
            List<String> attachFetchTypeTxtList = new ArrayList<>();
            for (String type : attachFetchTypeArray) {
                attachFetchTypeTxtList.add(MicrosoftMailEnum.MailObjType.getValueById(type));
            }
            item.setAttachFetchTypeTxt(String.join(",", attachFetchTypeTxtList));
            //邮件正文抓取类型赋值
            String bodyFetchType = item.getBodyFetchType();
            String[] bodyFetchTypeArray = StringUtils.isNotEmpty(bodyFetchType) ? bodyFetchType.split(",") : new String[0];
            List<String> bodyFetchTypeTxtList = new ArrayList<>();
            for (String type : bodyFetchTypeArray) {
                bodyFetchTypeTxtList.add(MicrosoftMailEnum.MailObjType.getValueById(type));
            }
            item.setBodyFetchTypeTxt(String.join(",", bodyFetchTypeTxtList));

            List<CfgStacRepayDetailFields> fields = item.getFields();
            if (CollUtil.isNotEmpty(fields)) {
                List<String> allFieldList = fields.stream().map(CfgStacRepayDetailFields::getConfigName).toList();
                item.setAllFetchFields(String.join(",", allFieldList));
                //必填字段
                List<String> requiredFieldList = fields.stream().filter(f -> f.getRequired() == 0).map(CfgStacRepayDetailFields::getConfigName).toList();
                item.setRequiredFetchFields(String.join(",", requiredFieldList));
            }
        });
        return mailRuleDtoList;
    }

    @Override
    public List<MasterData> getFetchTypeList(String areaId) {
        List<MicrosoftMailEnum.MailObjType> data = MicrosoftMailEnum.MailObjType.getMailObjTypeByAreaId(areaId);
        List<MasterData> masterDataList = new ArrayList<>();
        if (CollUtil.isNotEmpty(data)) {
            //将data转换成MasterData
            masterDataList = data.stream().map(item -> {
                MasterData masterData = new MasterData();
                masterData.setValue(item.getTypeId());
                masterData.setLabel(item.getTypeName());
                return masterData;
            }).toList();
        }
        return masterDataList;
    }

    @Override
    public List<MasterData> getMailFetchAreaList() {
        List<MicrosoftMailEnum> data = Arrays.asList(MicrosoftMailEnum.values());
        List<MasterData> masterDataList = new ArrayList<>();
        if (CollUtil.isNotEmpty(data)) {
            //将data转换成MasterData
            masterDataList = data.stream().map(item -> {
                MasterData masterData = new MasterData();
                masterData.setValue(item.getAreaId());
                masterData.setLabel(item.getAreaName());
                return masterData;
            }).toList();
        }
        return masterDataList;
    }

    @Override
    public List<MasterData> getAiPromptList() {
        List<SysDictData> data = DictUtils.getDictCache(CacheConstants.KEY_AI_PROMPT);
        List<MasterData> masterDataList = new ArrayList<>();
        if (CollUtil.isNotEmpty(data)) {
            //将data转换成MasterData
            masterDataList = data.stream().map(item -> {
                MasterData masterData = new MasterData();
                masterData.setValue(item.getDictValue());
                masterData.setLabel(item.getDictLabel());
                return masterData;
            }).toList();
        }
        return masterDataList;
    }

    @Transactional
    @Override
    public boolean deleteByIds(Long[] ids) {
        //根据ID查询ruleId
        List<CfgStacRefundMailRule> data = listByIds(Arrays.stream(ids).toList());
        if (CollUtil.isNotEmpty(data)) {
            List<String> ruleIds = data.stream().map(CfgStacRefundMailRule::getRuleId).toList();
            //删除规则明细表
            cfgStacRepayDetailFieldsService.deleteByRuleIds(ruleIds);
        }
        return update(Wrappers.lambdaUpdate(CfgStacRefundMailRule.class)
                .in(CfgStacRefundMailRule::getId, ids)
                .set(CfgStacRefundMailRule::getDeleteFlag, CommonConstants.DELETED));
    }

    @Transactional
    @Override
    public boolean saveOrUpdateMailRule(CfgStacRefundMailRule entity) {
        String ruleId = entity.getRuleId();
        if (StringUtils.isEmpty(ruleId)) {
            ruleId = UUID.fastUUID().toString();
            entity.setRuleId(ruleId);

        }
        //先保存规则配置主表
        boolean flag = super.saveOrUpdate(entity);
        if (CollUtil.isNotEmpty(entity.getFields())) {
            String finalRuleId = ruleId;
            entity.getFields().forEach(item -> item.setRuleId(finalRuleId));
            //再保存字段明细表
            flag = flag && cfgStacRepayDetailFieldsService.saveRepayDetailFields(entity.getFields());
        }
        return flag;
    }
}




