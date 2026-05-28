package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 销售订单文本信息
 * @Author: xinpu
 * @Date: 2024-02-21 10:12
 * @Version: v1.0
 **/
@Data
public class SoTextDto implements Serializable {
    /**
     * 每笔凭证的唯一ID
     */
    @Alias("INTID")
    private String intid;
    /**
     * 销售凭证项目，借贷项只传表头文本固定：000000
     */
    @Alias("ITM_NUMBER")
    private String itmNumber;
    /**
     * 文本: 应用程序对象，'VBBK'为抬头文本；'VBBP'为项目文本；
     */
    @Alias("TDOBJECT")
    private String tdobject;
    /**
     * 名称，如果文本为项目文本，需传输对应项目号ITM_NUMBER，表头文本：空
     */
    @Alias("TDNAME")
    private String tdname;
    /**
     * 文本 ID：YBZH'为抬头备注；'YBZI'为项目备注；
     */
    @Alias("TDID")
    private String tdid;
    /**
     * 语言代码，默认中文，不需要传值
     */
    @Alias("TDSPRAS")
    private String tdspras;
    /**
     * 标记列，每段文本长度为132个字符，当超过132个字符时，通过此栏位区分
     */
    @Alias("TEXT_FORM")
    private String textForm;
    /**
     * 文本行：具体内容，参照2.0借贷项文本
     */
    @Alias("TDLINE")
    private String tdline;
}