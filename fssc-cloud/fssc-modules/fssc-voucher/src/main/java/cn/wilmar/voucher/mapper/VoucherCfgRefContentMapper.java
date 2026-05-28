package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherCfgRefContentMapper extends BaseMapper<VoucherCfgRefContent> {
    List<VoucherCfgRefContent> selectList(VoucherCfgRefContent voucherCfgRefContent);
}
