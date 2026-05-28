package cn.wilmar.invoice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SalesInvoiceCallback {
    /**
     * 发票明细
     */
    private List<InvoiceDetail> invoiceDetails;

    /**
     * 发票主信息
     */
    private InvoiceMain invoiceMain;

    /**
     * 业务单发票关系
     */
    private List<Relation> relationList;

    /**
     * 业务单列表
     */
    private List<SalesBill> salesBills;

    @Data
    public static class InvoiceMain {

        /**
         * id
         */
        private String id;

        /**
         * 作废标识
         * 0-默认 1-批次内 2-批次外
         */
        private String abandonFlag;

        /**
         * 含税金额
         */
        private BigDecimal amountWithTax;

        /**
         * 不含税金额
         */
        private BigDecimal amountWithoutTax;

        /**
         * 批次号
         */
        private String batchNo;

        /**
         * 业务单类型
         */
        private String billType;

        /**
         * 单据类型
         * 适用业务单据类型
         */
        private String businessBillType;

        /**
         * 收款人
         */
        private String cashierName;

        /**
         * 渠道
         */
        private String channel;

        /**
         * 校验码
         */
        private String checkCode;

        /**
         * 审核人
         */
        private String checkerName;

        /**
         * 密文
         */
        private String cipherText;

        /**
         * 二维密文
         */
        private String cipherTextTwoCode;

        /**
         * 创建时间
         */
        private Long createTime;

        /**
         * 创建人ID
         */
        private String createUserId;

        /**
         * 创建人姓名
         */
        private String createUserName;

        /**
         * 作废时间
         */
        private Long deposeTime;

        /**
         * 作废操作账号
         */
        private String deposeUserId;

        /**
         * 税码
         */
        private String diskNo;

        /**
         * 电子签章
         */
        private String electronicSignature;

        /**
         * 扩展字段1
         */
        private String ext1;

        /**
         * 扩展字段2
         */
        private String ext2;

        /**
         * 扩展字段3
         */
        private String ext3;

        /**
         * 扩展字段25
         */
        private String ext25;

        /**
         * 处理备注
         */
        private String handleRemark;

        /**
         * 处理状态
         * 1-正常 2-处理中
         */
        private String handleStatus;

        /**
         * 认证状态
         * 1-已转出 2-已认证 0-未认证
         */
        private String identifyStatus;

        /**
         * 发票代码
         */
        private String invoiceCode;

        /**
         * 红蓝标识
         * 1-蓝票 2-红票（4.1接口） 3-红冲票（4.3接口）
         */
        private String invoiceColor;

        /**
         * 发票来源方
         * 发票开具方 0直连1：协同 2：发票管家
         */
        private String invoiceFrom;

        /**
         * 发票号码
         */
        private String invoiceNo;

        /**
         * 发票来源
         * 0-直连开票,1-辅助抽取,2-手工回填
         */
        private String invoiceOrigin;

        /**
         * 发票类型
         * s 增值税专用发票
         * c 增值税普通发票
         * se 增值税电子专用发票
         * ce 增值税电子普通发票（含区块链）
         * qc 全电增值税电子普通发票
         * qs 全电增值税电子专用发票
         * cz 全电增值税纸质普通发票
         * sz 全电增值税纸质专用发票
         * ju 增值税普通发票（卷票）
         * ct 增值税电子普通发票（通行费）
         * t 通行费
         * vs 二手车销售统一发票
         * cp 海关缴款书
         * cd 通用电子发票（浙江/云南/广东）
         * qt 电子发票（铁路电子客票）
         * qp 电子发票（航空运输客票电子行程单）
         * vz 数电纸质发票（机动车销售统一发票）
         */
        private String invoiceType;

        /**
         * 发票影像的URL
         */
        private String invoiceUrl;

        /**
         * 开票人
         */
        private String invoicerName;

        /**
         * 机器码
         */
        private String machineCode;

        /**
         * 匹配码
         */
        private String makeOutUnitCode;

        /**
         * 匹配名称
         */
        private String makeOutUnitName;

        /**
         * 开具原因
         */
        private String makingReason;

        /**
         * ofd文件地址
         * ofd路径（如果是ofd发票，这里会有ofd源文件地址）
         */
        private String ofdPath;

        /**
         * 原蓝字发票代码
         */
        private String originInvoiceCode;

        /**
         * 原蓝字发票号码
         */
        private String originInvoiceNo;

        /**
         * 其他批次号
         */
        private String outBatchNo;

        /**
         * 外部批次生成标志
         * 1-不生成 0-生成
         */
        private String outCheckStatus;

        /**
         * 其他锁定配置
         * 0-锁红冲作废 1-锁红冲 2-锁作废
         */
        private String outLockConfig;

        /**
         * 开票日期
         * yyyyMMdd
         */
        private String paperDrewDate;

        /**
         * 付款状态
         * 0-未付款(默认) 1-部分付款 2-已付款
         */
        private String paymentStatus;

        /**
         * pdf路径
         * pdf路径（如果是pdf发票，这里会有pdf源文件地址）
         */
        private String pdfPath;

        /**
         * 预制发票id
         */
        private String preInvoiceId;

        /**
         * 打印标志
         * 打印单价和数量,不打印单价和数量
         */
        private Integer printContentFlag;

        /**
         * 打印状态
         * 1-已打印 0-未打印
         */
        private String printStatus;

        /**
         * 购方地址电话
         */
        private String purchaserAddrTel;

        /**
         * 购方地址
         */
        private String purchaserAddress;

        /**
         * 购方银行账号
         */
        private String purchaserBankAccount;

        /**
         * 购方银行信息
         */
        private String purchaserBankInfo;

        /**
         * 购方银行名称
         */
        private String purchaserBankName;

        /**
         * 购方租户id
         */
        private Long purchaserGroupId;

        /**
         * 购方ID
         */
        private Long purchaserId;

        /**
         * 购方名称
         */
        private String purchaserName;

        /**
         * 购方编号
         */
        private String purchaserNo;

        /**
         * 购方税号
         */
        private String purchaserTaxNo;

        /**
         * 购方电话
         */
        private String purchaserTel;

        /**
         * 购方租户id
         */
        private Long purchaserTenantId;

        /**
         * 邮件接收地址
         */
        private String receiveUserEmail;

        /**
         * 红冲状态
         * 0-默认 1-待红冲 2-待部分红冲 3-红冲 4-部分红冲 5-红冲票
         */
        private Integer redFlag;

        /**
         * 红字信息编号
         */
        private String redNotificationNo;

        /**
         * 红冲状态
         * 0-默认 1-待红冲 2-待部分红冲 3-红冲 4-部分红冲 5-红冲票
         */
        private Integer redStatus;

        /**
         * 红冲时间
         */
        private Long redTime;

        /**
         * 红冲人ID
         */
        private String redUserId;

        /**
         * 红冲人
         */
        private String redUserName;

        /**
         * 备注
         */
        private String remark;

        /**
         * 退票状态
         * 0-未退(默认) 1-已退
         */
        private String retreatStatus;

        /**
         * 销货清单文件
         * 0-否 1-是（当发票明细大于8行，次标志位功能按1处理）
         */
        private Integer saleListFileFlag;

        /**
         * 业务单id
         */
        private String salesbillId;

        /**
         * 业务单号
         */
        private String salesbillNo;

        /**
         * 销方地址电话
         */
        private String sellerAddrTel;

        /**
         * 销方地址
         */
        private String sellerAddress;

        /**
         * 销方银行账号
         */
        private String sellerBankAccount;

        /**
         * 销方银行信息
         */
        private String sellerBankInfo;

        /**
         * 销方银行名称
         */
        private String sellerBankName;

        /**
         * 销方代码
         */
        private String sellerCode;

        /**
         * 销方租户id
         */
        private String sellerGroupId;

        /**
         * 销方公司id
         */
        private String sellerId;

        /**
         * 销方名称
         */
        private String sellerName;

        /**
         * 销方编号
         */
        private String sellerNo;

        /**
         * 销方税号
         */
        private String sellerTaxNo;

        /**
         * 销方电话
         */
        private String sellerTel;

        /**
         * 销方租户ID
         */
        private String sellerTenantId;

        /**
         * 特种发票标记
         * 0 - 默认
         * 2 - 成品油
         * 4 - 机动车专票
         * 5 - 建筑服务
         * 6 - 货物运输服务
         * 7 - 不动产销售
         * 8 - 不动产经营租赁服务
         * 9 - 矿产品
         * 10 - 自产农产品销售
         * 11 - 报废产品收购
         */
        private String specialInvoiceFlag;

        /**
         * 状态
         * 发票状态，1-正常 0-作废 2-待处理
         */
        private Integer status;

        /**
         * 系统来源id
         */
        private String sysOrgId;

        /**
         * 系统来源
         */
        private String systemOrig;

        /**
         * 税额
         */
        private BigDecimal taxAmount;

        /**
         * 税率
         */
        private String taxRate;

        /**
         * 更新时间
         */
        private Long updateTime;

        /**
         * 更新人id
         */
        private String updateUserId;

        /**
         * 更新人姓名
         */
        private String updateUserName;

        /**
         * 虚拟标记
         * 虚拟标志0-默认 1-虚拟
         */
        private String virtualFlag;

        /**
         * xml地址
         */
        private String xmlUrl;

        /**
         * 全电(专纸、普纸）存在
         * 发票号码
         */
        private String allElectricInvoiceNo;

        /**
         * 系统来源类型
         */
        private Integer systemOrigType;

        /**
         * 发票接收人手机
         */
        private String receiveUserTel;

        /**
         * 批次号
         */
        private String batchNumber;

        /**
         * 门店类型
         */
        private String storeType;
    }

    @Data
    public static class InvoiceDetail {

        /**
         * 含税金额
         */
        private BigDecimal amountWithTax;

        /**
         * 不含税金额
         */
        private BigDecimal amountWithoutTax;

        /**
         * 货物及服务代码
         */
        private String cargoCode;

        /**
         * 货物及服务名称
         */
        private String cargoName;

        /**
         * 创建时间
         */
        private Long createTime;

        /**
         * 折扣金额
         */
        private BigDecimal deduction;

        /**
         * 折扣行标志
         * 0-无折扣明细 1-折扣明细 2-被折扣明细
         */
        private String discountFlag;

        /**
         * 折扣税率
         */
        private Integer discountRate;

        /**
         * 折扣税额
         */
        private BigDecimal discountTax;

        /**
         * 折扣含税金额
         */
        private BigDecimal discountWithTax;

        /**
         * 不含税折扣金额
         */
        private BigDecimal discountWithoutTax;

        /**
         * 扩展字段1
         */
        private String ext1;

        /**
         * 扩展字段2
         */
        private String ext2;

        /**
         * 扩展字段3
         */
        private String ext3;

        /**
         * 扩展字段4
         */
        private String ext4;

        /**
         * 扩展字段5
         */
        private String ext5;

        /**
         * 扩展字段6
         */
        private String ext6;

        /**
         * 扩展字段7
         */
        private String ext7;

        /**
         * 扩展字段8
         */
        private String ext8;

        /**
         * 扩展字段9
         */
        private String ext9;

        /**
         * 扩展字段10
         */
        private String ext10;

        /**
         * 扩展字段11
         */
        private String ext11;

        /**
         * 扩展字段12
         */
        private String ext12;

        /**
         * 扩展字段13
         */
        private String ext13;

        /**
         * 扩展字段14
         */
        private String ext14;

        /**
         * 扩展字段15
         */
        private String ext15;

        /**
         * 扩展字段16
         */
        private String ext16;

        /**
         * 扩展字段17
         */
        private String ext17;

        /**
         * 扩展字段18
         */
        private String ext18;

        /**
         * 扩展字段19
         */
        private String ext19;

        /**
         * 扩展字段20
         */
        private String ext20;

        /**
         * 税编版本号
         */
        private String goodsNoVer;

        /**
         * 税收分类编码
         */
        private String goodsTaxNo;

        /**
         * id
         */
        private String id;

        /**
         * 发票代码
         */
        private String invoiceCode;

        /**
         * 发票ID
         */
        private String invoiceId;

        /**
         * 发票号码
         */
        private String invoiceNo;

        /**
         * 商品代码
         */
        private String itemCode;

        /**
         * 商品名称
         */
        private String itemName;

        /**
         * 明细规格型号
         */
        private String itemSpec;

        /**
         * 预制发票id
         */
        private String preInvoiceId;

        /**
         * 预制发票明细id
         */
        private String preInvoiceItemId;

        /**
         * 价格方式
         * 1-含税 0-不含税
         */
        private String priceMethod;

        /**
         * 打印标志
         * （0：打印，1：不打印)
         */
        private String printContentFlag;

        /**
         * 数量
         */
        private BigDecimal quantity;

        /**
         * 数量单位
         */
        private String quantityUnit;

        /**
         * 业务单据集合
         */
        private String salesListNo;

        /**
         * 业务单id
         */
        private Long salesbillId;

        /**
         * 业务单明细id
         */
        private Long salesbillItemId;

        /**
         * 业务单明细号
         */
        private String salesbillItemNo;

        /**
         * 业务单号
         */
        private String salesbillNo;

        /**
         * 税额
         */
        private BigDecimal taxAmount;

        /**
         * 税率明细
         */
        private String taxItem;

        /**
         * 免税标志
         * 0-不享受
         * 1-享受
         */
        private String taxPre;

        /**
         * 享受税收优惠政策内容
         */
        private String taxPreCon;

        /**
         * 税率
         */
        private String taxRate;

        /**
         * 不含税单价
         */
        private BigDecimal unitPrice;

        /**
         * 更新时间
         */
        private Long updateTime;

        /**
         * 零税率标志
         * 空-非0税率；
         * 0-出口退税；
         * 1-免税；
         * 2-不征税；
         * 3-普通0税率；
         */
        private String zeroTax;

        /**
         * 行业特殊发票扩展信息
         */
        private List<Map<String, String>> specialAdditions;
    }

    @Data
    public static class Relation {

        /**
         * 含税金额
         */
        private BigDecimal amountWithTax;

        /**
         * 不含税金额
         */
        private BigDecimal amountWithoutTax;

        /**
         * 发票明细id
         */
        private String invoiceItemId;

        /**
         * 预制发票明细id
         */
        private String preInvoiceItemId;

        /**
         * 业务单明细id
         */
        private String salesbillItemId;

        /**
         * 业务单明细号
         */
        private String salesbillItemNo;

        /**
         * 业务单号
         */
        private String salesbillNo;

        /**
         * 税额
         */
        private BigDecimal taxAmount;
    }

    @Data
    public static class SalesBill {

        /**
         * 业务单明细
         */
        private List<SalesBillItem> salesBillItems;

        /**
         * 业务单主信息
         */
        private SalesBillMain salesBillMain;
    }

    @Data
    public static class SalesBillMain {

        /**
         * 原始开具金额
         */
        private BigDecimal abandonFreezeAmountWithTax;

        /**
         * 单据含税金额
         */
        private BigDecimal alreadyAmountWithTax;

        /**
         * 含税金额
         */
        private BigDecimal amountWithTax;

        /**
         * 价内折扣含税金额
         */
        private BigDecimal innerDiscountWithTax;

        /**
         * 价内预付卡含税金额
         */
        private BigDecimal innerPrepayAmountWithTax;

        /**
         * 价外含税折扣金额
         */
        private BigDecimal outterDiscountWithTax;

        /**
         * 价外预付卡含税金额
         */
        private BigDecimal outterPrepayAmountWithTax;

        /**
         * 业务单id
         */
        private String salesbillId;

        /**
         * 业务单号
         */
        private String salesbillNo;
    }

    @Data
    public static class SalesBillItem {

        /**
         * 原始开具金额
         */
        private BigDecimal abandonFreezeAmountWithTax;

        /**
         * 单据不含税金额
         */
        private BigDecimal alreadyAmountWithTax;

        /**
         * 含税金额
         */
        private BigDecimal amountWithTax;

        /**
         * 价内折扣含税金额
         */
        private BigDecimal innerDiscountWithTax;

        /**
         * 价内预付卡含税金额
         */
        private BigDecimal innerPrepayAmountWithTax;

        /**
         * 价外含税折扣金额
         */
        private BigDecimal outterDiscountWithTax;

        /**
         * 价外预付卡含税金额
         */
        private BigDecimal outterPrepayAmountWithTax;

        /**
         * 业务单明细id
         */
        private String salesbillItemId;

        /**
         * 明细编号
         */
        private String salesbillItemNo;
    }

}
