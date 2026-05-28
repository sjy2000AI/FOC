package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CompareDataDetailDTO
 * @Description: 对账平台数据匹配处理明细类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-21 15:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-21 15:28
 * @Comments: 对账平台数据匹配明细类：包含我司及客户匹配所需字段
 * @version: V1.0
 */
@Data
public class CompareDataDetailDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * sap折前金额（未税）
     */
    private BigDecimal sapPriceBefDiscExtax;

    /**
     * sap折后金额（未税）
     */
    private BigDecimal sapPriceAftDiscExtax;

    /**
     * sap折前金额（含税）
     */
    private BigDecimal sapPriceBefDisc;

    /**
     * sap折后金额（含税）
     */
    private BigDecimal sapPriceAftDisc;


    /**
     * sap箱数
     */
    private BigDecimal sapBoxNum;

    /**
     * sap吨数
     */
    private BigDecimal sapTonNum;

    /**
     * sap最小包装单位数量
     */
    private BigDecimal sapMinUnitNum;

    /**
     * sap提单单位数量
     */
    private BigDecimal sapBolUnitNum;

    /**
     * sap采购订单号
     */
    private String sapPo;

    /**
     * sap新采购订单号
     */
    private String sapNewPoNo;

    /**
     * sap税率
     */
    private BigDecimal sapTax;

    /**
     * 理货状态
     */
    private String tallyState;

    /**
     * 卖场折前金额（未税）
     */
    private BigDecimal mktPriceBefDiscExtax;

    /**
     * 卖场折后金额（未税）
     */
    private BigDecimal mktPriceAftDiscExtax;

    /**
     * 卖场折前金额（含税）
     */
    private BigDecimal mktPriceBefDisc;

    /**
     * 卖场折后金额（含税）
     */
    private BigDecimal mktPriceAftDisc;

    /**
     * 卖场计算箱数
     */
    private BigDecimal mktQuantityInBox;

    /**
     * 卖场最小包装单位数量
     */
    private BigDecimal mktMinUnitNum;

    /**
     * 卖场采购订单号
     */
    private String mktPo;

    /**
     * 卖场税率
     */
    private String mktTax;

    /**
     * 数据类型:S-我方数据；M-卖场数据
     */
    private String dataType;

    /**
     * id
     */
    private Long id;

    /**
     * 提单单位即销售单位
     */
    private String salesUnit;

    /**
     * sap销售数量
     */
    private BigDecimal sapSalesAmt;

    /**
     * 卖场对账数量
     */
    private BigDecimal mktAcctNum;

    /**
     * 我司对账数量
     */
    private BigDecimal sapAcctNum;

}
