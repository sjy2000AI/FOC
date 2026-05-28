package cn.wilmar.invoice.dto;

import lombok.Data;

/**
 * 业务订单明细响应类
 */
@Data
public class BizOrderDetailRes {

    /**
     * 单据明细id
     */
    private String bizOrderDetailId;

    /**
     * 单据明细号（行项目号）
     */
    private String bizOrderDetailNo;

    /**
     * 贴原单号（系统发票号）
     */
    private String bizOrderNo;

    /**
     * 明细项特殊处理字段
     * 空字符串 空字符串 通用单
     * SI SI 销项
     * RI RI 退项
     * PA PA 正调整单
     * MA MA 负调整单
     * PG PG 赠品
     */
    private String detailCategory;

    /**
     * 含税单价
     */
    private String unitPriceWithTax;

    /**
     * 单价
     */
    private String unitPrice;

    /**
     * 数量
     */
    private String quantity;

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
     * 税率
     */
    private String taxRate;

    /**
     * 扣除额
     */
    private String deduction;

    /**
     * 项目代码
     */
    private String itemCode;

    /**
     * 项目名称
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
     * 简称
     */
    private String itemShortName;

    /**
     * 价外不含税折扣
     */
    private String outerDiscountWithoutTax;

    /**
     * 价外折扣税额
     */
    private String outerDiscountTax;

    /**
     * 价外含税折扣
     */
    private String outerDiscountWithTax;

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
     * 可生成业务单的原始数量
     */
    private String availableOriginQuantity;

    /**
     * 可生成业务单的含税金额
     */
    private String availableAmountWithTax;

    /**
     * 可生成业务单的不含税金额
     */
    private String availableAmountWithoutTax;

    /**
     * 可生成业务单的税额
     */
    private String availableTaxAmount;

    /**
     * 税收分类编码
     */
    private String goodsTaxNo;

    /**
     * 税收转换代码
     * 在商品维护，用来补全商品和税编
     */
    private String taxConvertCode;

    /**
     * 是否享受税收优惠政策
     */
    private String taxPre;

    /**
     * 享受税收优惠政策内容
     */
    private String taxPreCon;

    /**
     * 零税率标志
     */
    private String zeroTax;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 创建人
     */
    private String createUser;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 更新人
     */
    private String updateUser;

    /**
     * 明细附加信息
     */
    private DetailBusinessAttrs detailBusinessAttrs;

    /**
     * 明细扩展信息
     */
    private DetailExtendedAttrs detailExtendedAttrs;

    /**
     * 明细附加信息
     */
    @Data
    public static class DetailBusinessAttrs {
        /**
         * 来源
         */
        private String origin;
    }

    /**
     * 明细扩展信息类
     */
    @Data
    public static class DetailExtendedAttrs {

        /**
         * 参考单据的单据编号
         */
        private String ext1;

        /**
         * 参考项目的项目号
         */
        private String ext2;

        /**
         * 销售凭证
         */
        private String ext3;

        /**
         * 销售凭证项目
         */
        private String ext4;

        /**
         * 客户采购订单编号
         */
        private String ext5;

        /**
         * 客户所用的物料描述
         */
        private String ext6;

        /**
         * 物料组
         */
        private String ext7;

        /**
         * 大类编号
         */
        private String ext8;

        /**
         * 中类编号
         */
        private String ext9;

        /**
         * 小类编号
         */
        private String ext10;

        /**
         * 一级编号
         */
        private String ext11;

        /**
         * 销售凭证项目类别
         */
        private String ext12;
    }
}
