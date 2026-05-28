package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 业务单作废请求参数类
 */
@Data
public class InvoiceStatusReq extends BaseReq {
    private List<SourceBillUpdateDto> updates;

    /**
     * 贴源单修改信息 DTO
     */
    @Data
    public static class SourceBillUpdateDto implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 贴源单号
         */
        private String bizOrderNo;

        /**
         * 明细修改信息
         * 备注：不支持为空
         */
        private List<SourceBillDetailUpdateDto> details;

        /**
         * 贴源单明细修改信息 DTO
         */
        @Data
        public static class SourceBillDetailUpdateDto implements Serializable {

            private static final long serialVersionUID = 1L;

            /**
             * 贴源单明细号
             */
            private String bizOrderDetailNo;

            /**
             * 目标开票状态
             * 0-不开票
             * 1-开票
             */
            private String nonIssueFlag;
        }
    }
}