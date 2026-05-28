package cn.wilmar.voucher.dto;

import lombok.Data;

import java.util.List;

/**
 * 推送sap数据
 */
@Data
public class PushSapDataDto {
    /**
     * 财务凭证接口抬头数据
     * Array - 创建财务凭证接口抬头数据
     */
    private List<ItHeader> IT_HEADER;

    /**
     * 凭证明细项目数据
     * Array - 凭证行项目数据
     */
    private List<ItItem> IT_ITEM;

    /**
     * SAP财务凭证抬头信息
     */
    @Data
    public static class ItHeader {
        /**
         * 外围系统申请单号
         * Maximum characters: 40
         */
        private String INTID;

        /**
         * 外围系统申请单类型
         * Maximum characters: 50
         */
        private String INTTP;

        /**
         * 公司代码
         * Maximum characters: 4
         */
        private String BUKRS;

        /**
         * 凭证类型
         * Maximum characters: 2
         */
        private String BLART;

        /**
         * 凭证中的凭证日期
         * Maximum characters: 8
         */
        private String BLDAT;

        /**
         * 凭证中的过帐日期
         * Maximum characters: 8
         */
        private String BUDAT;

        /**
         * 货币码
         * Maximum characters: 5
         */
        private String WAERS;

        /**
         * 发票的页数
         * Maximum characters: 3
         */
        private String NUMPG;

        /**
         * 参考凭证号
         * Maximum characters: 16
         */
        private String XBLNR;

        /**
         * 凭证抬头文本
         * Maximum characters: 25
         */
        private String BKTXT;

        /**
         * 凭证状态
         * Maximum characters: 1
         */
        private String BSTAT;

        /**
         * 创建凭证的SAP账号
         * Maximum characters: 12
         */
        private String USNAM;

        /**
         * 域账号
         * Maximum characters: 20
         */
        private String XREF1_HD;
    }

    /**
     * SAP凭证明细项目信息
     */
    @Data
    public static class ItItem {
        /**
         * 外围系统申请单号
         * Maximum characters: 40
         */
        private String INTID;

        /**
         * 凭证行项目号
         * Maximum characters: 3
         */
        private String BUZEI;

        /**
         * 记帐代码
         * Maximum characters: 2
         */
        private String BSCHL;

        /**
         * 特别总账标识
         * Maximum characters: 1
         */
        private String NEWUM;

        /**
         * 总账科目
         * Maximum characters: 10
         */
        private String HKONT;

        /**
         * 本位币金额
         * Maximum characters: 15
         */
        private String DMBTR;

        /**
         * 凭证货币金额
         * Maximum characters: 15
         */
        private String WRBTR;

        /**
         * 税码
         * Maximum characters: 2
         */
        private String MWSKZ;

        /**
         * 成本中心
         * Maximum characters: 10
         */
        private String KOSTL;

        /**
         * 用于到期日计算的基准日期
         * Maximum characters: 8
         */
        private String ZFBDT;

        /**
         * 项目文本
         * Maximum characters: 50
         */
        private String SGTXT;

        /**
         * 分配编号
         * Maximum characters: 18
         */
        private String ZUONR;

        /**
         * 员工供应商
         * Maximum characters: 10
         */
        private String ZZCOLL;

        /**
         * 贸易伙伴的公司标识
         * Maximum characters: 6
         */
        private String VBUND;

        /**
         * 工作分解结构元素 (WBS 元素)
         * Maximum characters: 24
         */
        private String PROJK;

        /**
         * 付款方式
         * Maximum characters: 1
         */
        private String ZLSCH;

        /**
         * 工厂
         * Maximum characters: 4
         */
        private String WERKS;

        /**
         * 物料号
         * Maximum characters: 18
         */
        private String MATNR;

        /**
         * 大类编号
         * Maximum characters: 10
         */
        private String DALEI;

        /**
         * 中类编号
         * Maximum characters: 10
         */
        private String XILEI;

        /**
         * 客户编号
         * Maximum characters: 10
         */
        private String KUNNR;

        /**
         * 供应商编号
         * Maximum characters: 10
         */
        private String LIFNR;

        /**
         * 销售凭证
         * Maximum characters: 10
         */
        private String VBEL2;

        /**
         * 销售凭证项目
         * Maximum characters: 6
         */
        private String POSN2;

        /**
         * 业务范围
         * Maximum characters: 4
         */
        private String GSBER;

        /**
         * 采购凭证号
         * Maximum characters: 10
         */
        private String EBELN;

        /**
         * 采购凭证的项目编号
         * Maximum characters: 5
         */
        private String EBELP;

        /**
         * 外部合同
         * Maximum characters: 20
         */
        private String XREF3;

        /**
         * 付款参考
         * Maximum characters: 30
         */
        private String KIDNO;

        /**
         * 行项目
         * Maximum characters: 60
         */
        private String WLZBP;

        /**
         * 信贷控制范围
         * Maximum characters: 4
         */
        private String KKBER;

        /**
         * 事务类型
         * Maximum characters: 3
         */
        private String BEWAR;

        /**
         * 事业部
         * Maximum characters: 2
         */
        private String ZZSYB;

        /**
         * 小类
         * Maximum characters: 10
         */
        private String XXLEI;

        /**
         * 业务线
         * Maximum characters: 12
         */
        private String XREF1;

        /**
         * 关联方债务方对接人工号
         * Maximum characters: 12
         */
        private String XREF2;

        /**
         * 销售和分销凭证号
         * Maximum characters: 10
         */
        private String ZZVBELN;

        /**
         * 销售和分销凭证的项目号
         * Maximum characters: 6
         */
        private String ZZPOSNR;

        /**
         * 内部订单号
         * Maximum characters: 12
         */
        private String AUFNR;

        /**
         * 资产业务类型
         * Maximum characters: 3
         */
        private String ANBWA;

        /**
         * 资产价值日
         * Maximum characters: 8
         */
        private String BZDAT;

        /**
         * 汇票状态
         * Maximum characters: 1
         */
        private String WSTAT;

        /**
         * 汇票受票人
         * Maximum characters: 30
         */
        private String WBZOG;

        /**
         * 主资产号
         * Maximum characters: 12
         */
        private String ANLN1;

        /**
         * 资产次级编号
         * Maximum characters: 4
         */
        private String ANLN2;

        /**
         * 客户编号
         * Maximum characters: 10
         */
        private String ZZCUSTOMER;

        /**
         * 数量
         * Maximum characters: 13
         */
        private String MENGE;

        /**
         * 基本计量单位
         * Maximum characters: 3
         */
        private String MEINS;

        /**
         * 备选银行帐号
         */
        private String BNKN2;
    }
}
