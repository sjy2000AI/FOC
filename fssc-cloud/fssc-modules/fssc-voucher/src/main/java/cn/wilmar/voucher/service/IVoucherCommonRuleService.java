package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherCommonRule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证通用规则Service
 */
public interface IVoucherCommonRuleService extends IService<VoucherCommonRule> {
    /**
     * 条件查询凭证通用规则
     *
     * @param voucherCommonRule 查询条件
     * @return List
     */
    List<VoucherCommonRule> selectList(VoucherCommonRule voucherCommonRule);

    /**
     * 根据模板id查询凭证通用规则
     *
     * @param templateId 查询条件
     * @return List
     */
    List<VoucherCommonRule> getByTemplateId(Long templateId);

    /**
     * 批量新增凭证通用规则
     *
     * @param voucherCommonRuleList 通用规则
     */
    void add(List<VoucherCommonRule> voucherCommonRuleList, Long templateId);

    /**
     * 删除通用规则
     *
     * @param id id
     * @return Boolean
     */
    Boolean deleteById(Long id);
}
