package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.dto.CodeName;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface VoucherDataInfoMapper extends BaseMapper<VoucherDataInfo> {
    /**
     * 查询凭证数据信息列表
     *
     * @param voucherDataInfo 查询条件
     * @return List
     */
    List<VoucherDataInfo> selectVoucherDataInfoList(VoucherDataInfo voucherDataInfo);

    /**
     * 查询凭证数据信息列表
     *
     * @param voucherDataInfo 查询条件
     * @return List
     */
    Long countList(VoucherDataInfo voucherDataInfo);

    /**
     * 查询凭证数据信息各状态数量
     *
     * @param voucherStatus 凭证状态
     * @return List
     */
    List<CodeName> countByStatus(String voucherStatus);

}
