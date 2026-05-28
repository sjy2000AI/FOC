package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.util.List;

/**
 * 贴源单更新请求
 */
@Data
public class PostSourceOrderUpdateReq extends BaseReq {

    /**
     * 更新列表
     */
    private List<UpdateItem> updates;
    /**
     * 是否据业务单类型配置“编辑字段”控制权限
     */
    private boolean ignoreFieldReadonlyFlag = true;

    /**
     * 更新项
     */
    @Data
    public static class UpdateItem {

        /**
         * 业务订单号
         */
        private String bizOrderNo;

        /**
         * 更新字段
         */
        private UpdateFields fields;
    }

    /**
     * 更新字段
     */
    @Data
    public static class UpdateFields {

        /**
         * 扩展属性
         */
        private ExtendedAttr extendedAttrs;

        /**
         * 明细列表
         */
        private List<SourceBillDetailUpdate> details;
    }

    /**
     * 扩展属性类
     * 用于存储贴源单的扩展字段信息
     */
    @Data
    public static class ExtendedAttr {

        /**
         * 扩展字段 1
         */
        private String ext1;

        /**
         * 扩展字段 2
         */
        private String ext2;

        /**
         * 扩展字段 3
         */
        private String ext3;

        /**
         * 扩展字段 4
         */
        private String ext4;

        /**
         * 扩展字段 5
         */
        private String ext5;

        /**
         * 扩展字段 6
         */
        private String ext6;

        /**
         * 扩展字段 7
         */
        private String ext7;

        /**
         * 扩展字段 8
         */
        private String ext8;

        /**
         * 扩展字段 9
         */
        private String ext9;

        /**
         * 扩展字段 10
         */
        private String ext10;

        /**
         * 扩展字段 11
         */
        private String ext11;

        /**
         * 扩展字段 12
         */
        private String ext12;

        /**
         * 扩展字段 13
         */
        private String ext13;

        /**
         * 扩展字段 14
         */
        private String ext14;

        /**
         * 扩展字段 15
         */
        private String ext15;

        /**
         * 扩展字段 16
         */
        private String ext16;

        /**
         * 扩展字段 17
         */
        private String ext17;

        /**
         * 扩展字段 18
         */
        private String ext18;

        /**
         * 扩展字段 19
         */
        private String ext19;

        /**
         * 扩展字段 20
         */
        private String ext20;

        /**
         * 扩展字段 21
         */
        private String ext21;

        /**
         * 扩展字段 22
         */
        private String ext22;

        /**
         * 扩展字段 23
         */
        private String ext23;

        /**
         * 扩展字段 24
         */
        private String ext24;

        /**
         * 扩展字段 25
         */
        private String ext25;
    }

    /**
     * 明细项
     */
    @Data
    public static class SourceBillDetailUpdate {

        /**
         * 业务订单明细号
         */
        private String bizOrderDetailNo;

        /**
         * 更新字段
         */
        private DetailUpdateField fields;
    }

    /**
     * 明细字段
     */
    @Data
    public static class DetailUpdateField {

        /**
         * 扩展属性
         */
        private DetailExtendedAttr extendedAttrs;
    }

    /**
     * 明细扩展属性类
     * 用于存储贴源单明细的扩展字段信息
     */
    @Data
    public static class DetailExtendedAttr {

        /**
         * 扩展字段 1
         */
        private String ext1;

        /**
         * 扩展字段 2
         */
        private String ext2;

        /**
         * 扩展字段 3
         */
        private String ext3;

        /**
         * 扩展字段 4
         */
        private String ext4;

        /**
         * 扩展字段 5
         */
        private String ext5;

        /**
         * 扩展字段 6
         */
        private String ext6;

        /**
         * 扩展字段 7
         */
        private String ext7;

        /**
         * 扩展字段 8
         */
        private String ext8;

        /**
         * 扩展字段 9
         */
        private String ext9;

        /**
         * 扩展字段 10
         */
        private String ext10;

        /**
         * 扩展字段 11
         */
        private String ext11;

        /**
         * 扩展字段 12
         */
        private String ext12;

        /**
         * 扩展字段 13
         */
        private String ext13;

        /**
         * 扩展字段 14
         */
        private String ext14;

        /**
         * 扩展字段 15
         */
        private String ext15;

        /**
         * 扩展字段 16
         */
        private String ext16;

        /**
         * 扩展字段 17
         */
        private String ext17;

        /**
         * 扩展字段 18
         */
        private String ext18;

        /**
         * 扩展字段 19
         */
        private String ext19;

        /**
         * 扩展字段 20
         */
        private String ext20;
    }
}
