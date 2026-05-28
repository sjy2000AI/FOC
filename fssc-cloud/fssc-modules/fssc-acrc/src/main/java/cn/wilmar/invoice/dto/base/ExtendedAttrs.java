package cn.wilmar.invoice.dto.base;

import lombok.Data;

/**
 * 主扩展信息
 */
@Data
public class ExtendedAttrs {
    /**
     * SD凭证类别
     */
    private String ext1;

    /**
     * 销售和分销凭证货币
     */
    private String ext2;

    /**
     * 销售组织代码
     */
    private String ext3;

    /**
     * 销售组织名称
     */
    private String ext4;

    /**
     * 分销渠道代码
     */
    private String ext5;

    /**
     * 分销渠道名称
     */
    private String ext6;

    /**
     * 产品组代码
     */
    private String ext7;

    /**
     * 产品组名称
     */
    private String ext8;

    /**
     * 出具发票索引和打印的出具发票日期
     */
    private String ext9;

    /**
     * 创建对象的人员名称
     */
    private String ext10;

    /**
     * 售达方代码
     */
    private String ext11;

    /**
     * 售达方名称
     */
    private String ext12;

    /**
     * 冲销标识
     */
    private String ext13;

    /**
     * 开票信息来源
     */
    private String ext14;

    /**
     * 销售凭证类型
     */
    private String ext15;

    /**
     * 车号
     */
    private String ext16;

    /**
     * 开票类型
     */
    private String ext17;

    /**
     * 结算单号
     */
    private String ext18;

    private String ext20;

    /**
     * 指令单号
     */
    private String ext25;
}
