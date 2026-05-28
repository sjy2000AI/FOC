package cn.wilmar.acrc.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.DiffFormBatchHeadMapper;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description: 业务对账表头【diff_form_batch_head】的数据库操作Service实现
 * @Author: xinpu
 * @Date: 2024-01-16 14:59:58
 * @Version: v1.0
 **/
@Service
public class DiffFormBatchHeadServiceImpl extends ServiceImpl<DiffFormBatchHeadMapper, DiffFormBatchHead>
    implements IDiffFormBatchHeadService {
    private final AcrcMdmServiceImpl acrcMdmService;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final IAcrcFormBatchHeadService batchHeadService;

    @Autowired
    public DiffFormBatchHeadServiceImpl(AcrcMdmServiceImpl acrcMdmService,
                                        IAcrcFormRuleBasisService ruleBasisService,
                                        IAcrcFormBatchHeadService batchHeadService) {
        this.acrcMdmService = acrcMdmService;
        this.ruleBasisService = ruleBasisService;
        this.batchHeadService = batchHeadService;
    }

    @Override
    @Slave
    public DiffFormBatchHead searchBatchHead(String businessId) {
        DiffFormBatchHead output = getOne(new LambdaUpdateWrapper<DiffFormBatchHead>().eq(DiffFormBatchHead::getBusinessId, businessId));
        if(ObjectUtil.isNotNull(output)){
            // 转换对账规则名称
            output.setBalanceAccountRuleTxt(MatchUtil.convertRuleDesc(output.getBalanceAccountRule()));
            // 转换对账金额名称
            output.setBalanceAmountTypeTxt(MatchUtil.convertBalanceAmountDesc(output.getBalanceAmountType()));
            // 销售组织、事业部、系统、客户编码
            if(StringUtils.isNotEmpty(output.getSalesOrg())){
                output.setSalesOrgTxt(String.join("-", output.getSalesOrg(), acrcMdmService.queryVkorgTxt(output.getSalesOrg())));
            }
            if(StringUtils.isNotEmpty(output.getBu())){
                output.setBuTxt(String.join("-", output.getBu(), acrcMdmService.queryBuTxt(output.getBu())));
            }
            if(StringUtils.isNotEmpty(output.getSys())){
                output.setSysTxt(String.join("-", output.getSys(), acrcMdmService.queryKdgrpTxt(output.getSys())));
            }
            output.setCustTxt(String.join("-", output.getCust(), acrcMdmService.queryCustomerName(output.getCust())));

            output.setBackBatchFlagTxt(getBackBatchFlagTxt(output.getBackBatchFlag()));

            // 票折流程增加：对账信息来源，根据销售组织+事业部+客户编码获取对账规则中的对账信息来源
            if (businessId.contains(AcrcProcTypeEnum.AR05.getProcType())
                    && StringUtils.isNotEmpty(output.getSalesOrg())
                    && StringUtils.isNotEmpty(output.getBu())
                    && StringUtils.isNotEmpty(output.getCust())) {
                Map<String, String> balanceAccountSourceMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_ACCOUNT_SOURCE);
                AcrcFormRuleBasis ruleBasis = ruleBasisService.getOne(new LambdaUpdateWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, output.getSalesOrg())
                        .eq(AcrcFormRuleBasis::getBu, output.getBu())
                        .eq(AcrcFormRuleBasis::getCustomer, output.getCust())
                        .eq(AcrcFormRuleBasis::getRuleStatus, AcrcRuleConstant.RULE_STATUS_A));
                if (ObjectUtil.isNotNull(ruleBasis)) {
                    output.setBalanceAccountSource(ruleBasis.getBalanceAccountSource());
                    output.setBalanceAccountSourceTxt(balanceAccountSourceMap.get(ruleBasis.getBalanceAccountSource()));
                }
            }
            String batchNo = output.getBatchNo();
            if(StringUtils.isNotEmpty(batchNo)){
                AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
                if(ObjectUtil.isNotEmpty(batchHead)){
                    Map<String, String> compareNumMap = acrcMdmService.loadDictDataMap(DictConstant.BALANCE_COMPARE_NUMBER_TYPE);
                    String balanceCompareNumberType = batchHead.getBalanceCompareNumberType();
                    output.setBalanceCompareNumberType(balanceCompareNumberType);
                    output.setBalanceCompareNumberTypeTxt(compareNumMap.get(balanceCompareNumberType));
                }
            }
        }
        return output;
    }

    @Override
    public DiffFormBatchHead searchBatchHeadFromMaster(String businessId) {
        return this.getOne(new LambdaUpdateWrapper<DiffFormBatchHead>().eq(DiffFormBatchHead::getBusinessId, businessId));
    }

    /**
     * @MethodName: getBackBatchFlagTxt
     * @Description: 获取会写对账批次标识描述
     * @Author: yangmingrui
     * @Date: 2025/3/20 21:41
     * @param: backBaBatchFlag
     * @return: java.lang.String
     */
    private String getBackBatchFlagTxt(int backBaBatchFlag) {
        return switch (backBaBatchFlag) {
            case 0 -> "不回写";
            case 1 -> "准备回写";
            case 2 -> "已回写";
            case 3 -> "回写失败";
            default -> StringUtils.EMPTY;
        };
    }
}