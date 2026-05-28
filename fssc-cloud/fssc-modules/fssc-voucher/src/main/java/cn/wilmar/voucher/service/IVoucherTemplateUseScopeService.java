package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherTemplateUseScope;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证模板使用范围服务
 */
public interface IVoucherTemplateUseScopeService extends IService<VoucherTemplateUseScope> {
    /**
     * 根据模板id删除使用范围
     *
     * @param templateId 模板id
     * @return 删除结果
     */
    boolean deleteByTemplateId(Long templateId);

    /**
     * 根据模板id查询使用范围
     *
     * @param templateId 模板id
     * @return List
     */
    List<VoucherTemplateUseScope> listByTemplateId(Long templateId);

    /**
     * 批量保存使用范围
     *
     * @param voucherTemplateUseScopeList 适用范围列表
     * @return boolean
     */
    boolean batchSave(List<VoucherTemplateUseScope> voucherTemplateUseScopeList);
}
