package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherTemplateFieldSet;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证模板字段库Service
 */
public interface IVoucherTemplateFieldSetService extends IService<VoucherTemplateFieldSet> {
    /**
     * 条件查询凭证模板字段库
     *
     * @param voucherTemplateFieldSet 查询条件
     * @return 列表
     */
    List<VoucherTemplateFieldSet> selectList(VoucherTemplateFieldSet voucherTemplateFieldSet);

    /**
     * 根据字段id查询字段信息
     *
     * @param fieldId 字段ID
     * @return VoucherTemplateFieldSet
     */
    VoucherTemplateFieldSet selectByFieldId(String fieldId, Integer fieldPosition);
}
