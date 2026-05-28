package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherTemplateContent;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 凭证模板内容Service
 */
public interface IVoucherTemplateContentService extends IService<VoucherTemplateContent> {
    /**
     * 添加凭证模板内容
     *
     * @param voucherTemplateContent 凭证模板内容
     */
    void add(VoucherTemplateContent voucherTemplateContent);

    /**
     * 查询凭证模板内容
     *
     * @param templateId 凭证模板ID
     */
    VoucherTemplateContent selectById(Long templateId);
}
