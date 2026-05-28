package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherDimension;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherDimensionMapper extends BaseMapper<VoucherDimension> {
    /**
     * 查询凭证维度
     *
     * @param voucherDimension 查询参数
     * @return List
     */
    List<VoucherDimension> selectByCondition(VoucherDimension voucherDimension);
}
