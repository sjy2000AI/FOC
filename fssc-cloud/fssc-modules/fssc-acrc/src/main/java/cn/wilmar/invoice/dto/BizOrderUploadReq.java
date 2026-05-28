package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * YL21001-业务单上传请求参数
 */
@Data
public class BizOrderUploadReq extends BaseReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据来源
     * 例如：SAP、运力、益分销PLUS
     */
    private String source;

    /**
     * 业务单账户类型
     * AR-销项业务单
     */
    private String accountType;

    /**
     * 是否全部成功后保存
     * true - 批量上传的全部单据均校验通过后保存，否则失败
     * false - 允许部分成功、部分失败 (默认)
     */
    private Boolean saveWhenAllSuccess;

    /**
     * 开票代码
     * 终端代码或者开票人（全电时使用）
     */
    private String terminalCode;

    /**
     * 业务单集合
     */
    private List<InputBizOrderUpload> bizOrderUploadData;

    /**
     * 业务单上传数据对象
     */
    @Data
    public static class InputBizOrderUpload implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 配置
         */
        private Config config;

        /**
         * 业务单号 (租户内唯一)
         */
        private String bizOrderNo;

        /**
         * 业务单分类(固定值)
         * 此业务单类型是在平台维护的业务单类型、可根据业务自定义如图: 运力平台开票单
         */
        private String customerBizOrderCategory;

        /**
         * 发票类型（非全电发票时使用）
         * s 增值税专用发票
         * c 增值税普通发票
         * se 增值税电子专用发票
         * ce 增值税电子普通发票（含区块链）
         * qc 全电增值税电子普通发票
         * qs 全电增值税电子专用发票
         * cz 全电增值税纸质普通发票
         * sz 全电增值税纸质专用发票
         */
        private String invoiceType;

        /**
         * 国税开票来源
         * qd全电，sk税控
         */
        private String taxInvoiceSource;

        /**
         * 计价方式
         * 1-含税价 (默认) 0-不含税价
         */
        private String pricingMethod;

        /**
         * 销方编号 (销方编号和销方公司信息二选一)
         */
        private String sellerNo;

        /**
         * 销方地址 (如果销方公司编号传值则可以不填)
         */
        private String sellerAddress;

        /**
         * 销方银行账号 (如果销方公司编号传值则可以不填)
         */
        private String sellerBankAccount;

        /**
         * 销方银行名称 (如果销方公司编号传值则可以不填)
         */
        private String sellerBankName;

        /**
         * 销方名称 (如果销方公司编号传值则可以不填)
         */
        private String sellerName;

        /**
         * 销方税号 (如果销方公司编号传值则可以不填)
         */
        private String sellerTaxNo;

        /**
         * 销方电话 (如果销方公司编号传值则可以不填)
         */
        private String sellerTel;

        /**
         * 购方类型 (数电发票必填：需要在发票上显示个人还是企业)
         * 1公司, 2个人, 为空时默认为公司
         */
        private String buyerType;

        /**
         * 购方编号 (编号和公司信息二选一)
         */
        private String buyerNo;

        /**
         * 购方名称 (编号和公司信息二选一)
         */
        private String buyerName;

        /**
         * 购方税号 (编号和公司信息二选一)
         */
        private String buyerTaxNo;

        /**
         * 购方电话 (编号和公司信息二选一)
         */
        private String buyerTel;

        /**
         * 购方地址 (编号和公司信息二选一)
         */
        private String buyerAddress;

        /**
         * 购方银行账号 (编号和公司信息二选一)
         */
        private String buyerBankAccount;

        /**
         * 购方银行名称 (编号和公司信息二选一)
         */
        private String buyerBankName;

        /**
         * 含税金额 (不建议传)
         */
        private String amountWithTax;

        /**
         * 不含税金额 (不建议传)
         */
        private String amountWithoutTax;

        /**
         * 税额 (不建议传)
         */
        private String taxAmount;

        /**
         * 复核人
         */
        private String reviewer;

        /**
         * 收款人
         */
        private String payee;

        /**
         * 开票人
         */
        private String issuer;

        /**
         * 备注
         */
        private String remark;

        /**
         * 原始发票号码 (上传负数单时必填---针对部分红冲)
         */
        private String originalInvoiceNo;

        /**
         * 原始发票代码 (上传负数单时必填---针对部分红冲)
         */
        private String originalInvoiceCode;

        /**
         * 原发票类型
         */
        private String originalInvoiceType;

        /**
         * 原蓝票开票日期
         */
        private String originalDateIssued;

        /**
         * 红字编号 (红字信息编号/红字确认单编号)
         */
        private String redLetterNumber;

        /**
         * 红冲原因
         * sales_return: 销货退回
         * making_error: 开票有误
         * taxable_service_end: 应税服务终止
         * sales_allowance: 发生销售折让
         */
        private String reverseReason;

        /**
         * 附加信息
         */
        private Map<String, Object> businessAttrs;

        /**
         * 价外含税折扣
         */
        private String outerDiscountWithTax;

        /**
         * 价外不含税折扣
         */
        private String outerDiscountWithoutTax;

        /**
         * 价内含税折扣
         */
        private String innerDiscountWithTax;

        /**
         * 价内不含税折扣
         */
        private String innerDiscountWithoutTax;

        /**
         * 价外预付卡含税折扣
         */
        private String outerPrepayAmountWithTax;

        /**
         * 价外预付卡不含税折扣
         */
        private String outerPrepayAmountWithoutTax;

        /**
         * 价内预付卡含税折扣
         */
        private String innerPrepayAmountWithTax;

        /**
         * 价内预付卡不含税折扣
         */
        private String innerPrepayAmountWithoutTax;

        /**
         * 主扩展信息
         */
        private Map<String, Object> extendedAttrs;

        /**
         * 业务单明细
         */
        private List<BizOrderUploadDetail> details;
    }

    /**
     * 配置对象
     */
    @Data
    public static class Config implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 明细合并策略
         * 2-读规则配置，本批上传的业务单间支持合并
         */
        private Integer mergeStrategy;
    }

    /**
     * 业务单明细对象
     */
    @Data
    public static class BizOrderUploadDetail implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 业务单明细号
         */
        private String bizOrderDetailNo;

        /**
         * 明细类别
         * 空字符串: 通用单
         * SI: 销项
         * RI: 退项
         * PA: 正调整单
         * MA: 负调整单
         * PG: 赠品
         */
        private String detailCategory;

        /**
         * 发票类型
         * 当明细为空，已主信息为准; 当明细不为空，已明细为准。
         */
        private String invoiceType;

        /**
         * 备注
         */
        private String remark;

        /**
         * 货物及服务代码
         */
        private String itemCode;

        /**
         * 货物及服务名称
         */
        private String itemName;

        /**
         * 规格型号
         */
        private String specifications;

        /**
         * 数量单位
         */
        private String unit;

        /**
         * 税编简称
         */
        private String itemShortName;

        /**
         * 数量
         */
        private String quantity;

        /**
         * 单价
         */
        private String unitPrice;

        /**
         * 核验价
         */
        private String checkUnitPrice;

        /**
         * 含税金额 (含税、不含税至少填1个)
         */
        private String amountWithTax;

        /**
         * 不含税金额 (含税、不含税至少填1个)
         */
        private String amountWithoutTax;

        /**
         * 税额
         */
        private String taxAmount;

        /**
         * 税率
         */
        private String taxRate;

        /**
         * 扣除税
         */
        private String deduction;

        /**
         * 价外含税折扣
         */
        private String outerDiscountWithTax;

        /**
         * 价外不含税折扣
         */
        private String outerDiscountWithoutTax;

        /**
         * 价外折扣税额
         */
        private String outerDiscountTax;

        /**
         * 价内含税折扣
         */
        private String innerDiscountWithTax;

        /**
         * 价内不含税折扣
         */
        private String innerDiscountWithoutTax;

        /**
         * 价内折扣税额
         */
        private String innerDiscountTax;

        /**
         * 价外预付卡含税总额
         */
        private String outerPrepayAmountWithTax;

        /**
         * 价外预付卡不含税总额
         */
        private String outerPrepayAmountWithoutTax;

        /**
         * 价外预付卡折扣税额
         */
        private String outerPrepayAmountTax;

        /**
         * 价内预付卡含税总额
         */
        private String innerPrepayAmountWithTax;

        /**
         * 价内预付卡不含税总额
         */
        private String innerPrepayAmountWithoutTax;

        /**
         * 价内预付卡折扣税额
         */
        private String innerPrepayAmountTax;

        /**
         * 税收分类编码 (税编和税转码二选一)
         */
        private String goodsTaxNo;

        /**
         * 税编版本
         */
        private String goodsTaxNoVersion;

        /**
         * 税收转换代码
         */
        private String taxConvertCode;

        /**
         * 是否享受税收优惠政策
         * 0 不享受, 1 享受
         */
        private String taxPre;

        /**
         * 享受税收优惠政策内容
         */
        private String taxPreCon;

        /**
         * 零税率标志
         * 空-非0税率, 0-出口退税, 1-免税, 2-不征税, 3-普通0税率
         */
        private String zeroTax;

        /**
         * 业务扩展
         */
        private Map<String, Object> businessAttrs;

        /**
         * 扩展属性
         */
        private Map<String, Object> extendedAttrs;

        /**
         * 行业特殊票种类型
         * 00 默认, 01 成品油, ... 52 二手车销售统一发票（反向开具）
         */
        private String itemTypeCode;

        /**
         * 行业特殊发票扩展信息
         */
        private List<Map<String, String>> specialAdditions;

        /**
         * 机动车信息
         */
        private VehicleObj vehicle;
    }

    /**
     * 机动车信息对象
     */
    @Data
    public static class VehicleObj implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 厂牌型号
         */
        private String vehicleBrand;

        /**
         * 产地
         */
        private String productionArea;

        /**
         * 合格证编号
         */
        private String certificationNo;

        /**
         * 进口证明书号
         */
        private String importCertificationNo;

        /**
         * 商检单号
         */
        private String commodityInspectionNo;

        /**
         * 发动机号
         */
        private String engineNo;

        /**
         * 车辆识别号
         */
        private String vehicleNo;

        /**
         * 吨位
         */
        private Double tonnage;

        /**
         * 限乘人数
         */
        private Integer maxCapacity;

        /**
         * 完税凭证号码
         */
        private String taxPaidProofNo;

        /**
         * 证件类型
         * 01 统一社会信用代码/纳税人识别号/身份证号码
         * 02 其他证件号码
         */
        private String credentialType;

        /**
         * 生产企业名称
         */
        private String manufacturerName;

        /**
         * 车辆类型
         */
        private String vehicleType;
    }
}
