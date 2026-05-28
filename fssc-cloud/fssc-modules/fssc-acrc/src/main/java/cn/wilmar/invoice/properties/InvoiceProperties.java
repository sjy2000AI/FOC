package cn.wilmar.invoice.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 开票请求头配置
 */
@ConfigurationProperties(prefix = "invoice")
@Component
@Data
public class InvoiceProperties {
    /**
     * 开票平台请求头参数
     */
    private HeadParams head;
    /**
     * 开票平台接口参数
     */
    private interfaceInfo interfaceInfo;

    /**
     * 开票平台请求头参数
     */
    @Data
    public static class HeadParams {
        /**
         * 认证信息(固定值)
         * 测试: wilmarSellerSAP2025090510033231694285477232
         */
        private String authentication;

        /**
         * 认证信息(固定值)
         * 测试: a6d3e642393fdf10a28de2e9ee9fc6e3
         */
        private String uiaSign;

        /**
         * 租户信息(固定值)
         * 测试: wilmar
         */
        private String tenantCode;

        /**
         * 接口地址(固定值)
         */
        private String url;
    }

    /**
     * 开票平台接口信息
     */
    @Data
    public static class interfaceInfo {
        /**
         * 批量查询贴源单接口
         */
        private String batchQueryPostSourceOrder;
        /**
         * 贴源单查询接口
         */
        private String queryPostSourceOrder;
        /**
         * 贴源单批量查询接口
         */
        private String batchQueryPostSourceOrderDetail;
        /**
         * 贴源单上传接口
         */
        private String uploadPostSourceOrder;
        /**
         * 贴源单上传接口
         */
        private String uploadBizOrder;
        /**
         * 贴源单上传接口
         */
        private String cancelBizOrder;
        /**
         * 贴源单更新接口
         */
        private String updatePostSourceOrder;
        /**
         * 业务单查询接口
         */
        private String batchQueryBizOrder;
        /**
         * 业务单修改接口
         */
        private String updateBizOrder;
        /**
         * 业务单关联红字确认单
         */
        private String bizOrderRelRedConfirmOrder;
        /**
         * 业务单查询接口
         */
        private String queryBizOrder;
        /**
         * 获取人员token接口
         */
        private String invoiceToken;
        /**
         * 红字确认单申请
         */
        private String confirmOrderApply;
        /**
         * 红字确认单操作接口
         */
        private String confirmOrderOperation;
        /**
         * 红字确认单批量查询接口
         */
        private String batchQueryConfirmOrder;
        /**
         * 开票指令申请接口
         */
        private String invoiceInstructionApply;
        /**
         * JC0013-集成开票指令申请
         */
        private String integrationInvoiceInstructionApply;
        /**
         * 红字信息表生成PDF接口
         */
        private String redLetterPdf;
        /**
         * 开票规则新增接口
         */
        private String createInvoiceRule;
        /**
         * 销项统一规则查询接口
         */
        private String querySellerUnifiedRule;
        /**
         * 销项统一规则启用/停用变更接口
         */
        private String changeSellerUnifiedRuleStatus;
        /**
         * YL10006-发票红冲错误
         */
        private String invoiceRedReversal;
    }
}
