package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherCfgGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherCfgGroupMapper extends BaseMapper<VoucherCfgGroup> {
    /**
     * 查询凭证映射分组
     *
     * @param voucherCfgGroup 查询参数
     * @return List
     */
    List<VoucherCfgGroup> selectByCondition(VoucherCfgGroup voucherCfgGroup);
}
