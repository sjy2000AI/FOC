package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import cn.wilmar.invoice.dto.base.ExtendedAttrs;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 贴原单上传请求类
 */
@Data
public class PostSourceOrderUploadReq extends BaseReq {

    /**
     * 单据来源
     * 单据的来源系统。例如：SAP
     */
    private String source;

    /**
     * 销方租户代码
     * AR 模式时传入。
     */
    private String sellerTenantCode;

    /**
     * 贴原单账户类型
     * AR 销方
     */
    private String accountType;

    /**
     * 贴原单集合
     */
    private List<PostSourceOrderUpload> bizOrderUploadData;

    /**
     * 贴原单上传数据类
     */
    @Data
    public static class PostSourceOrderUpload {

        /**
         * 贴原单号
         * 租户内唯一
         */
        private String bizOrderNo;

        /**
         * 贴原单分类
         */
        private String customerBizOrderCategory;

        /**
         * 发票类型（非全电发票是使用）
         * qc 全电增值税电子普通发票
         * qs 全电增值税电子专用发票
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
         * 销方编号
         * 销方编号和销方公司信息二选一
         * 此次采用销方编号方案
         * 输入值可以传入税号
         */
        private String sellerNo;

        /**
         * 销方地址
         * 销方编号和公司信息二选一
         * 销方地址(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerAddress;

        /**
         * 销方银行账号
         * 销方编号和公司信息二选一
         * 销方银行账号(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerBankAccount;

        /**
         * 销方银行名称
         * 销方编号和公司信息二选一
         * 销方银行名称(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerBankName;

        /**
         * 销方名称
         * 销方编号和公司信息二选一
         * 销方名称(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerName;

        /**
         * 销方税号
         * 销方编号和公司信息二选一
         * 销方税号(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerTaxNo;

        /**
         * 销方电话
         * 销方编号和公司信息二选一
         * 销方电话(如果销方公司编号传值则可以不填，系统根据公司编号在平台自动匹配该信息)
         */
        private String sellerTel;

        /**
         * 购方类型
         * 数电发票必填：需要在发票上显示个人还是企业
         * 枚举值:
         * 1公司
         * 2个人
         * 为空时默认为公司
         */
        private String buyerType;

        /**
         * 购方编号
         * 编号和公司信息二选一
         * 如果为空,则在客商信息维护读取填充购方公司信息
         */
        private String buyerNo;

        /**
         * 购方名称
         * 编号和公司信息二选一
         */
        private String buyerName;

        /**
         * 购方税号
         * 编号和公司信息二选一
         */
        private String buyerTaxNo;

        /**
         * 购方电话
         * 编号和公司信息二选一
         */
        private String buyerTel;

        /**
         * 购方地址
         * 编号和公司信息二选一
         */
        private String buyerAddress;

        /**
         * 购方银行账号
         * 编号和公司信息二选一
         */
        private String buyerBankAccount;

        /**
         * 购方银行名称
         * 编号和公司信息二选一
         */
        private String buyerBankName;

        /**
         * 含税金额
         * 内容为金额数字，最多2位小数，即最小到分。
         * 数值以税务系统实际可开金额范围为准。
         */
        private String amountWithTax;

        /**
         * 不含税金额
         */
        private String amountWithoutTax;

        /**
         * 税额
         */
        private String taxAmount;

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
         * 原始发票号码
         */
        private String originalInvoiceNo;

        /**
         * 原始发票代码
         */
        private String originalInvoiceCode;

        /**
         * 红字信息编号
         */
        private String redLetterNumber;

        /**
         * 红冲原因
         * 销货退回 sales_return
         * 开票有误 making_error
         * 应税服务终止 taxable_service_end
         * 发生销售折让 sales_allowance
         */
        private String reverseReason;

        /**
         * 附加信息
         */
        private BusinessAttrs businessAttrs;

        /**
         * 主扩展信息
         */
        private ExtendedAttrs extendedAttrs;

        /**
         * 贴原单明细
         */
        private List<PostSourceOrderUploadDetail> details;

        /**
         * 附加信息
         */
        @Data
        public static class BusinessAttrs {
            /**
             * 接收方邮箱
             */
            private String receiverEmail;

            /**
             * 接收方电话
             */
            private String receiverTel;

            /**
             * 物流收件人
             */
            private String addressee;

            /**
             * 物流收件人电话
             */
            private String addresseePhone;

            /**
             * 物流收件人省份
             */
            private String addresseeProvince;

            /**
             * 物流收件人城市
             */
            private String addresseeCity;

            /**
             * 物流收件人所在县区
             */
            private String addresseeCounty;

            /**
             * 物流收件人地址
             */
            private String addresseeDirection;

            /**
             * 物流备注
             */
            private String logisticsRemark;
        }

        /**
         * 明细信息
         */
        @Data
        public static class PostSourceOrderUploadDetail {
            /**
             * 贴原单明细号
             */
            private String bizOrderDetailNo;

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
             * 数量
             */
            private String quantity;

            /**
             * 税率
             */
            private java.math.BigDecimal taxRate;

            /**
             * 单价
             */
            private String unitPrice;

            /**
             * 含税金额
             */
            private String amountWithTax;

            /**
             * 不含税金额
             */
            private String amountWithoutTax;

            /**
             * 税额
             */
            private String taxAmount;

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
             * 税收分类编码
             */
            private String goodsTaxNo;

            /**
             * 是否享受税收优惠政策
             * 0-不享受
             * 1-享受
             */
            private String taxPre;

            /**
             * 享受税收优惠政策内容
             * 简易征收
             * 免税
             * 不征税
             */
            private String taxPreCon;

            /**
             * 零税率标志
             * 默认为空
             * 空-非0税率
             * 0-出口退税
             * 1-免税
             * 2-不征税
             * 3-普通0税率
             */
            private String zeroTax;

            /**
             * 行业特殊票种类型
             */
            private String itemTypeCode;

            /**
             * 开票/不开票标识
             * 1 - 开票
             */
            private Integer nonIssueFlag;

            /**
             * 不可开票原因
             * 可开票时，不能填值
             */
            private String nonIssueReason;

            /**
             * 扩展属性
             */
            private ExtendedAttrs extendedAttrs;

            /**
             * 行业特殊发票扩展信息
             */
            private List<Map<String, String>> specialAdditions;

            /**
             * 机动车信息
             */
            private VehicleObj vehicle;

            /**
             * 机动车信息类
             */
            @Data
            public static class VehicleObj {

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
                private String tonnage;

                /**
                 * 限乘人数
                 */
                private String maxCapacity;

                /**
                 * 完税凭证号码
                 */
                private String taxPaidProofNo;

                /**
                 * 证件类型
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
    }
}
