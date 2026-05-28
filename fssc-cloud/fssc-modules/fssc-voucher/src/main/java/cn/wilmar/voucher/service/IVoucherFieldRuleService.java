package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherFieldRule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证字段规则Service
 */
public interface IVoucherFieldRuleService extends IService<VoucherFieldRule> {
    /**
     * 根据模板id查询凭证规则
     *
     * @param templateId 查询条件
     * @param fieldId    字段id
     * @return List
     */
    List<VoucherFieldRule> getByTemplateId(Long templateId, String fieldId);

    /**
     * 批量新增凭证规则
     *
     * @param voucherFieldRuleList 规则
     */
    void add(List<VoucherFieldRule> voucherFieldRuleList, Long templateId);

    /**
     * 删除规则
     *
     * @param id id
     * @return Boolean
     */
    Boolean deleteById(Long id);

    /**
     * 根据模板id查询凭证规则
     *
     * @param templateId    查询条件
     * @param entryAreaType 字段id
     * @return List
     */
    List<VoucherFieldRule> getByQuery(Long templateId, Integer fieldPosition, String entryAreaType, String entryAreaName, String entryAreaDesc);
}
