package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherTemplateFieldSet;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherTemplateFieldSetMapper extends BaseMapper<VoucherTemplateFieldSet> {
    /**
     * 条件查询凭证模板字段库
     *
     * @param voucherTemplateFieldSet 查询条件
     * @return 列表
     */
    List<VoucherTemplateFieldSet> selectListByCondition(VoucherTemplateFieldSet voucherTemplateFieldSet);
}
