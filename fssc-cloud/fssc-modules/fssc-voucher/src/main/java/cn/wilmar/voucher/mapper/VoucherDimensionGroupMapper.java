package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherDimensionGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherDimensionGroupMapper extends BaseMapper<VoucherDimensionGroup> {
    /**
     * 查询凭证维度分组
     *
     * @param voucherDimensionGroup 查询参数
     * @return List
     */
    List<VoucherDimensionGroup> selectByCondition(VoucherDimensionGroup voucherDimensionGroup);
}
