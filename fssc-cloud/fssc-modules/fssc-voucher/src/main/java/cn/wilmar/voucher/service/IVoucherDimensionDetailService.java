package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDimensionDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证明细Service
 */
public interface IVoucherDimensionDetailService extends IService<VoucherDimensionDetail> {
    /**
     * 保存凭证明细
     *
     * @param voucherDimensionDetail 凭证维度明细
     * @return Boolean
     */
    Boolean add(VoucherDimensionDetail voucherDimensionDetail);

    /**
     * 批量保存凭证明细
     *
     * @param voucherDimensionDetailList 凭证维度明细列表
     * @return Boolean
     */
    List<String> batchAdd(List<VoucherDimensionDetail> voucherDimensionDetailList);

    /**
     * 查询凭证维度明细
     *
     * @param voucherDimensionDetail 查询参数
     * @return List
     */
    List<VoucherDimensionDetail> selectListTree(VoucherDimensionDetail voucherDimensionDetail);

    /**
     * 查询凭证维度明细
     *
     * @param voucherDimensionDetail 查询参数
     * @return List
     */
    List<VoucherDimensionDetail> selectList(VoucherDimensionDetail voucherDimensionDetail);


    /**
     * 查询凭证维度明细数量
     *
     * @param voucherDimensionDetail 查询参数
     * @return List
     */
    Long countList(VoucherDimensionDetail voucherDimensionDetail);
}
