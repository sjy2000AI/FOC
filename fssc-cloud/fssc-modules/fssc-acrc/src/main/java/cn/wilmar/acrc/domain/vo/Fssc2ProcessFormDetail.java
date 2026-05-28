package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.Fssc2OnLoanDetail;
import cn.wilmar.acrc.api.domain.Fssc2StacDeductionVoucher;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 费用明细
 * @date 2025/8/18 14:05
 */
@Data
public class Fssc2ProcessFormDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 活动单报销-借贷项明细(E02/E07/E11/E17)
     */
    private List<Fssc2OnLoanDetail> onLoanDetail;
    /**
     * 基本促销费明细(E07)
     */
    private List<Fssc2PromReimbDetail> promReimbDetails;
    /**
     * 促销费明细(E02/E17)
     */
    private List<Fssc2PromDetail> promptDetails;
    /**
     * 直销费明细(E02/E17)
     */
    private List<Fssc2DirectSaleDetail> directSaleDetails;

    /**
     * E11营销活动明细
     */
    private List<Fssc2MkActvDetail> mkActvDetails;

    /**
     * 账扣凭证信息
     */
    private List<Fssc2StacDeductionVoucher> meOutstandDetail;
}
