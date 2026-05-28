package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CompareDataDTO
 * @Description: 对账平台数据匹配处理类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-21 15:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-21 15:27
 * @Comments: 对账平台数据匹配处理类
 * @version: V1.0
 */
@Data
public class CompareDataDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 数据范围：ALL-包含我司及客户数据；S-仅包含我司数据；M-仅包含客户数据；
     */
    private String dataRange;

    /**
     * 匹配单号
     **/
    private String matchNo;

    /**
     * 是否匹配
     */
    private int isMtch;

    /**
     * 差异金额
     */
    private BigDecimal diffTotalAmt;

    /**
     * 差异数量
     */
    private BigDecimal diffQuantity;

    /**
     * 最小单位差异数量
     */
    private BigDecimal diffQuanMinUnit;

    /**
     * 理货状态
     */
    private int tallyState=1;

    /**
     * 原始差异金额:即客户数据的amountInBox和我司数据salesAmt差异
     */
    private BigDecimal originDiffAmt;

    /**
     * 我司数据是否相同销售单位,即提单单位只有一个
     */
    private boolean sameSapSalesUnit;

    /**
     * 不存在物料单位映射关系
     */
    private boolean sapNoTrans;

    /**
     * 相同key值下我司及客户数据明细
     */
    private List<CompareDataDetailDTO> list;
}
