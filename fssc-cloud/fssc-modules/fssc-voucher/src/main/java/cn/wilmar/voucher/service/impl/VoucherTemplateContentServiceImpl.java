package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.VoucherCommonRule;
import cn.wilmar.voucher.domain.VoucherFieldRule;
import cn.wilmar.voucher.domain.VoucherTemplateContent;
import cn.wilmar.voucher.dto.VoucherTemplateContentInfo;
import cn.wilmar.voucher.mapper.VoucherTemplateContentMapper;
import cn.wilmar.voucher.service.IVoucherCommonRuleService;
import cn.wilmar.voucher.service.IVoucherFieldRuleService;
import cn.wilmar.voucher.service.IVoucherTemplateContentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class VoucherTemplateContentServiceImpl extends ServiceImpl<VoucherTemplateContentMapper, VoucherTemplateContent> implements IVoucherTemplateContentService {
    /**
     * 凭证通用规则服务
     */
    private final IVoucherCommonRuleService voucherCommonRuleService;
    /**
     * 凭证字段规则服务
     */
    private final IVoucherFieldRuleService voucherFieldRuleService;

    @Autowired
    public VoucherTemplateContentServiceImpl(IVoucherCommonRuleService voucherCommonRuleService, IVoucherFieldRuleService voucherFieldRuleService) {
        this.voucherCommonRuleService = voucherCommonRuleService;
        this.voucherFieldRuleService = voucherFieldRuleService;
    }

    /**
     * @see #add(VoucherTemplateContent)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(VoucherTemplateContent voucherTemplateContent) {
        this.saveOrUpdate(voucherTemplateContent);
        VoucherTemplateContentInfo voucherTemplateContentInfo = JSONUtil.toBean(voucherTemplateContent.getContent(), VoucherTemplateContentInfo.class);
        List<VoucherTemplateContentInfo.VoucherTemplateTableFieldInfo> extraTableData = voucherTemplateContentInfo.getExtraTableData();
        voucherTemplateContent.getVoucherFieldRuleList().forEach(voucherTemplateTableFieldInfo -> {
            VoucherTemplateContentInfo.VoucherTemplateTableFieldInfo info = extraTableData.stream()
                    .filter(item -> StringUtils.equals(voucherTemplateTableFieldInfo.getEntryAreaType(), item.getType().toString())
                            && Objects.equals(voucherTemplateTableFieldInfo.getPos(), item.getPos()))
                    .findFirst()
                    .orElse(null);
            if (Objects.nonNull(info)) {
                VoucherTemplateContentInfo.TableData tableData = info.getTableData().stream().findFirst().orElse(null);
                if (Objects.nonNull(tableData)) {
                    voucherTemplateTableFieldInfo.setEntryAreaDesc(tableData.getDesc());
                }
            }
        });

        voucherCommonRuleService.add(voucherTemplateContent.getVoucherCommonRuleList(), voucherTemplateContent.getTemplateId());
        voucherFieldRuleService.add(voucherTemplateContent.getVoucherFieldRuleList(), voucherTemplateContent.getTemplateId());
    }

    /**
     * @see #selectById(Long)
     */
    @Slave
    @Override
    public VoucherTemplateContent selectById(Long templateId) {
        VoucherTemplateContent voucherTemplateContent = this.getById(templateId);
        if (Objects.isNull(voucherTemplateContent)) {
            return null;
        }
        List<VoucherCommonRule> voucherCommonRuleList = voucherCommonRuleService.getByTemplateId(templateId);
        voucherTemplateContent.setVoucherCommonRuleList(voucherCommonRuleList);
        List<VoucherFieldRule> voucherFieldRuleList = voucherFieldRuleService.getByTemplateId(templateId, null);
        voucherTemplateContent.setVoucherFieldRuleList(voucherFieldRuleList);
        return voucherTemplateContent;
    }
}
