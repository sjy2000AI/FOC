package com.ruoyi.system.api.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.domain.idoc.IdocBase;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 供应商数据
 */
@EqualsAndHashCode
@Data
public class MdmVendorDataVO implements Serializable {
    @Serial
    private static final long serialVersionUID = -2778382968233020740L;
    /**
     * idoc信息
     */
    @Alias("idocInfo")
    private IdocInfo idocInfo;
    /**
     * 供应商数据信息
     */
    @Alias("vendors")
    @Valid
    @NotEmpty(message = "供应商主数据list不能为空！")
    private List<VendorBasicDTO> vendors;

    /**
     * 供应商数据
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class VendorBasicDTO extends IdocBase {
        /**
         * 采购视图
         */
        @Alias("purchasingOrgs")
        private List<VendorPurchaseDTO> purchasingOrgs;

        /**
         * 银行视图
         */
        @Alias("banks")
        private List<VendorBankDTO> banks;

        /**
         * 公司代码视图
         */
        @Alias("companies")
        private List<VendorCompanyDTO> companies;

        /**
         * 供应商代码 (lifnr)
         */
        @JsonProperty("lifnr")
        @Alias("lifnr")
        private String vendorCode;

        /**
         * 供应商名称（供应商公司名称），SAP会拼接 (name)
         */
        @JsonProperty("name")
        @Alias("name")
        private String vendorName;

        /**
         * 供应商名称1 (name1)
         */
        @JsonProperty("name1")
        @Alias("name1")
        private String vendorNameLine1;

        /**
         * 供应商名称2 (name2)
         */
        @JsonProperty("name2")
        @Alias("name2")
        private String vendorNameLine2;

        /**
         * 供应商名称3 (name3)
         */
        @JsonProperty("name3")
        @Alias("name3")
        private String vendorNameLine3;

        /**
         * 供应商名称4 (name4)
         */
        @JsonProperty("name4")
        @Alias("name4")
        private String vendorNameLine4;

        /**
         * 账户组 (ktokk)
         */
        @JsonProperty("ktokk")
        @Alias("ktokk")
        private String accountGroup;

        /**
         * 账户组名称 (txt30)
         */
        @JsonProperty("txt30")
        @Alias("txt30")
        private String accountGroupName;

        /**
         * 供应商电话（供应商电话） (telf1)
         */
        @JsonProperty("telf1")
        @Alias("telf1")
        private String telephone;

        /**
         * 供应商传真 (telfx)
         */
        @JsonProperty("telfx")
        @Alias("telfx")
        private String faxNumber;

        /**
         * 地区 (regio)
         */
        @JsonProperty("regio")
        @Alias("regio")
        private String region;

        /**
         * 地区描述 (bezei)
         */
        @JsonProperty("bezei")
        @Alias("bezei")
        private String regionDescription;

        /**
         * 街道 (stras)
         */
        @JsonProperty("stras")
        @Alias("stras")
        private String streetAddress;

        /**
         * 客户编号 (kunnr)
         */
        @JsonProperty("kunnr")
        @Alias("kunnr")
        private String customerNumber;

        /**
         * 创建日期 (erdat)
         */
        @JsonProperty("erdat")
        @Alias("erdat")
        private String createdDate;

        /**
         * 国家 (land1)
         */
        @JsonProperty("land1")
        @Alias("land1")
        private String country;

        /**
         * 国家描述 (landx)
         */
        @JsonProperty("landx")
        @Alias("landx")
        private String countryDescription;

        /**
         * 创建对象的人员名称 (ernam)
         */
        @JsonProperty("ernam")
        @Alias("ernam")
        private String createdBy;

        /**
         * 搜索项1 (sortl)
         */
        @JsonProperty("sortl")
        @Alias("sortl")
        private String searchTerm;

        /**
         * 邮政编码 (pstlz)
         */
        @JsonProperty("pstlz")
        @Alias("pstlz")
        private String postalCode;

        /**
         * 邮编城市 (mcod3)
         */
        @JsonProperty("mcod3")
        @Alias("mcod3")
        private String cityByPostalCode;

        /**
         * 集中删除标志    删除标记，供应商没有不再发生业务 (loevm)
         */
        @JsonProperty("loevm")
        @Alias("loevm")
        private String deletionFlag;

        /**
         * 增值税号码    供应商税号（供应商公司税号） (stceg)
         */
        @JsonProperty("stceg")
        @Alias("stceg")
        private String vatNumber;

        /**
         * 中心记帐冻结 (sperr)
         */
        @JsonProperty("sperr")
        @Alias("sperr")
        private String accountingBlocked;

        /**
         * 中心采购冻结 (sperm)
         */
        @JsonProperty("sperm")
        @Alias("sperm")
        private String purchasingBlocked;

        /**
         * 贸易伙伴 (vbund)
         */
        @JsonProperty("vbund")
        @Alias("vbund")
        private String tradingPartner;

        /**
         * 组代码 (konzs)
         */
        @JsonProperty("konzs")
        @Alias("konzs")
        private String groupCode;

        /**
         * 是否上关联方对账平台 X-上关联方 (flagpt)
         */
        @JsonProperty("flagpt")
        @Alias("flagpt")
        private String relatedPartyPlatformFlag;

        /***
         * 供应商主数据采购视图
         */
        @EqualsAndHashCode(callSuper = true)
        @Data
        public static class VendorPurchaseDTO extends IdocBase {

            // 供应商代码 (lifnr)
            @JsonProperty("lifnr")
            @Alias("lifnr")
            private String vendorCode;

            // 记录创建日期 (erdat)
            @JsonProperty("erdat")
            @Alias("erdat")
            private String createdDate;

            // 对象创建者的姓名 (ernam)
            @JsonProperty("ernam")
            @Alias("ernam")
            private String createdBy;

            // 在采购级的供应商的删除标志 (loevm)
            @JsonProperty("loevm")
            @Alias("loevm")
            private String deletionFlag;

            // 采购冻结在采购组织层 (sperm)
            @JsonProperty("sperm")
            @Alias("sperm")
            private String purchasingBlocked;

            // 标识：基于收货的发票验证 (webre)
            @JsonProperty("webre")
            @Alias("webre")
            private String goodsReceiptBasedInvoiceVerificationFlag;

            // 采购组织 (ekorg)
            @JsonProperty("ekorg")
            @Alias("ekorg")
            private String purchasingOrganization;

            // 采购订单货币 (bstwa)
            @JsonProperty("bstwa")
            @Alias("bstwa")
            private String purchasingOrderCurrency;

            // 国际贸易条款 (部分1) (inco1)
            @JsonProperty("inco1")
            @Alias("inco1")
            private String internationalTradeTermPart1;

            // 国际贸易条件(部分2) (inco2)
            @JsonProperty("inco2")
            @Alias("inco2")
            private String internationalTradeTermPart2;

            // 基于服务的发票校验标识 (lebre)
            @JsonProperty("lebre")
            @Alias("lebre")
            private String serviceBasedInvoiceVerificationFlag;

            // 采购组 (ekgrp)
            @JsonProperty("ekgrp")
            @Alias("ekgrp")
            private String purchasingGroup;

            // 付款条件代码 (zterm)
            @JsonProperty("zterm")
            @Alias("zterm")
            private String paymentTermsCode;

            // ABC标识 (lfabc)
            @JsonProperty("lfabc")
            @Alias("lfabc")
            private String abcIndicator;
        }

        /***
         * 供应商主数据的公司代码视图
         */
        @EqualsAndHashCode(callSuper = true)
        @Data
        public static class VendorCompanyDTO extends IdocBase {

            /**
             * 供应商代码 (lifnr)
             */
            @JsonProperty("lifnr")
            @Alias("lifnr")
            private String vendorCode;

            /**
             * 记录创建日期 (erdat)
             */
            @JsonProperty("erdat")
            @Alias("erdat")
            private String createdDate;

            /**
             * 创建对象的人员名称 (ernam)
             */
            @JsonProperty("ernam")
            @Alias("ernam")
            private String createdBy;

            /**
             * 对公司代码过帐冻结 (sperr)
             */
            @JsonProperty("sperr")
            @Alias("sperr")
            private String accountingBlocked;

            /**
             * 主记录删除标记(公司代码级) (loevm)
             */
            @JsonProperty("loevm")
            @Alias("loevm")
            private String deletionFlag;

            /**
             * 总帐中的统驭科目 (akont)
             */
            @JsonProperty("akont")
            @Alias("akont")
            private String reconciliationAccount;

            /**
             * 人员编号（员工供应商HR的编号） (pernr)
             */
            @JsonProperty("pernr")
            @Alias("pernr")
            private String personnelNumber;

            /**
             * 根据分配号排序代码 (zuawa)
             */
            @JsonProperty("zuawa")
            @Alias("zuawa")
            private String sortingKey;

            /**
             * 付款条件代码 (zterm)
             */
            @JsonProperty("zterm")
            @Alias("zterm")
            private String paymentTermsCode;

            /**
             * 检查双重发票或信贷凭单的标志 (reprf)
             */
            @JsonProperty("reprf")
            @Alias("reprf")
            private String doubleInvoiceCheckFlag;

            /**
             * 公司代码 (bukrs)
             */
            @JsonProperty("bukrs")
            @Alias("bukrs")
            private String companyCode;

            /**
             * 主记录的删除冻结（公司代码级） (nodel)
             */
            @JsonProperty("nodel")
            @Alias("nodel")
            private String deletionBlocked;
        }

        /***
         * 供应商主数据银行视图
         */
        @EqualsAndHashCode(callSuper = true)
        @Data
        public static class VendorBankDTO extends IdocBase {
            /**
             * 供应商代码 (lifnr)
             */
            @JsonProperty("lifnr")
            @Alias("lifnr")
            private String vendorCode;

            /**
             * 银行国家代码 (banks)
             */
            @JsonProperty("banks")
            @Alias("banks")
            private String bankCountryCode;

            /**
             * 银行代码 (bankl)
             */
            @JsonProperty("bankl")
            @Alias("bankl")
            private String bankCode;

            /**
             * 银行账户号码BANKN+BKREF (bankn_all)
             */
            @JsonProperty("bankn_all")
            @Alias("bankn_all")
            private String bankAccountNumberAll;

            /**
             * 对方开户行类型   合作银行类型 (bvtyp)
             */
            @JsonProperty("bvtyp")
            @Alias("bvtyp")
            private String bankType;

            /**
             * 帐户持有人姓名 (koinh)
             */
            @JsonProperty("koinh")
            @Alias("koinh")
            private String accountHolderName;

            /**
             * 银行帐户号码 (bankn)
             */
            @JsonProperty("bankn")
            @Alias("bankn")
            private String bankAccountNumber;

            /**
             * 银行帐户的参考规定 (bkref)
             */
            @JsonProperty("bkref")
            @Alias("bkref")
            private String bankReference;

            /**
             * 开户行名称 (banka)
             */
            @JsonProperty("banka")
            @Alias("banka")
            private String bankName;

            /**
             * 分行代码 (brnch)
             */
            @JsonProperty("brnch")
            @Alias("brnch")
            private String branchCode;

            /**
             * 城市文本 (ctext)
             */
            @JsonProperty("ctext")
            @Alias("ctext")
            private String cityText;

            /**
             * 省份 (prtxt)
             */
            @JsonProperty("prtxt")
            @Alias("prtxt")
            private String provinceText;

            // 签名视图1
            private List<SignatureInfo> bankSign1;

            // 签名视图2
            private List<SignatureInfo> bankSign2;

            // 签名视图3
            private List<SignatureInfo> bankSign3;

            // 签名视图4
            private List<SignatureInfo> bankSign4;

            // 签名视图5
            private List<SignatureInfo> bankSign5;

            // 异常签名标识
            private List<ExceptionSignInfo> exceptionSign;
        }
    }
}
