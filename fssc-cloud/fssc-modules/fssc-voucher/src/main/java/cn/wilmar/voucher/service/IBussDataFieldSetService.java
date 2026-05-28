package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.BussDataFieldSet;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 业务数据字段Service
 */
public interface IBussDataFieldSetService extends IService<BussDataFieldSet> {
    /**
     * 查询业务数据字段
     *
     * @param bussDataFieldSet 查询参数
     * @return List
     */
    List<BussDataFieldSet> selectList(BussDataFieldSet bussDataFieldSet);

    /**
     * 根据字段id查询字段信息
     *
     * @param fieldId 字段ID
     * @return VoucherTemplateFieldSet
     */
    BussDataFieldSet selectByFieldId(String fieldId,String fieldPosition);
}
