package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain
 * @className: StacItemForceEnd
 * @description: 赊销客户应收清账申请-强制结束操作bean
 * @author: guofeng5
 * @createAt: 2024-03-13 17:35
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-13 17:35
 * @comments: 赊销客户应收清账申请-强制结束操作bean
 * @version: V1.0
 */
@Data
public class StacItemForceEnd implements Serializable {
    @ApiParam(value = "销售组织")
    @Alias("VKORG")
    private String vkorg;
    @ApiParam(value = "公司代码")
    @Alias("BUKRS")
    private String bukrs;
    @ApiParam(value = "申请单号")
    @Alias("NUM")
    private String num;
    @ApiParam(value = "行号")
    @Alias("SID")
    private String sid;

    @ApiParam(value = "消息类型: S 成功,E 错误,W 警告,I 信息,A 中断")
    @Alias("TYPE")
    private String type;
    @ApiParam(value = "消息文本")
    @Alias("MSG")
    private String msg;
    @ApiParam(value = "账扣凭证编号")
    @Alias("BELNR_ZQ")
    private String belnrZq;
    @ApiParam(value = "账扣凭证行项目号(仅N时有值)")
    @Alias("BUZEI_ZQ")
    private String buzeiZq;
    @ApiParam(value = "账扣凭证会计年度")
    @Alias("GJAHR_ZQ")
    private String gjahrZq;
    @ApiParam(value = "预提凭证编号")
    @Alias("BELNR_YT")
    private String belnrYt;
    @ApiParam(value = "预提凭证会计年度")
    @Alias("GJAHR_YT")
    private String gjahrYt;
    @ApiParam(value = "清账凭证编号")
    @Alias("BELNR_QZ")
    private String belnrQz;
    @ApiParam(value = "清账凭证会计年度")
    @Alias("GJAHR_QZ")
    private String gjahrQz;
    @ApiParam(value = "错扣返还清账凭证编号")
    @Alias("BELNR_CKFHQZ")
    private String belnrCkfhqz;
    @ApiParam(value = "错扣返还清账凭证会计年度")
    @Alias("GJAHR_CKFHQZ")
    private String gjahrCkfhqz;
}