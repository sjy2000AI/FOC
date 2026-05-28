package cn.wilmar.voucher.api.domain;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 推送业务系统数据
 */
@Data
public class PushBussSysDataDto {
    /**
     * 目标系统
     */
    private String target;
    /**
     * 服务名称
     */
    private String serviceName;
    /**
     * 数据
     */
    private Result body;

    /**
     * 结果
     */
    @Data
    public static class Result {
        /**
         * 凭证id
         */
        private Long voucherId;
        /**
         * 单据编号
         */
        private String businessId;
        /**
         * 凭证编码
         */
        private String voucherCode;
        /**
         * 凭证名称
         */
        private String voucherName;
        /**
         * 凭证状态
         */
        private String voucherStatus;
        /**
         * 失败原因
         */
        private String errMsg;
        /**
         * 业务系统唯一标识
         */
        private String uuid;
        /**
         * 凭证年度
         */
        private String voucherYear;
        /**
         * 贷方明细
         */
        private List<Map<String, Object>> creditDetailList;
        /**
         * 借方明细
         */
        private List<Map<String, Object>> debitDetailList;
    }
}
