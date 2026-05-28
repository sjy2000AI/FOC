package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherTemplate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherTemplateMapper extends BaseMapper<VoucherTemplate> {
    /**
     * 条件查询凭证模板列表
     *
     * @param voucherTemplate 查询条件
     * @return list
     */
    List<VoucherTemplate> selectByCondition(VoucherTemplate voucherTemplate);
}
