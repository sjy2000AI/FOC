package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: StacItemOperateR
 * @description: 赊销客户应收清账申请-冲销操作bean
 * @author: guofeng5
 * @createAt: 2024-03-13 16:43
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-13 16:43
 * @comments: 赊销客户应收清账申请-冲销操作bean
 * @version: V1.0
 */
@Data
public class StacItemOperateR implements Serializable {
    @ApiParam(value = "公司代码")
    @Alias("BUKRS")
    private String bukrs;
    @ApiParam(value = "申请单号")
    @Alias("NUM")
    private String num;
    @ApiParam(value = "行号")
    @Alias("SID")
    private String sid;
    @ApiParam(value = "冲销原因")
    @Alias("STGRD")
    private String stgrd;
    @ApiParam(value = "凭证中的过帐日期")
    @Alias("BUDAT")
    private Date budat;
    @ApiParam(value = "账扣凭证编号")
    @Alias("BELNR1")
    private String belnr1;
    @ApiParam(value = "账扣凭证会计年度")
    @Alias("GJAHR1")
    private String gjahr1;
    @ApiParam(value = "预提凭证编号")
    @Alias("BELNR2")
    private String belnr2;
    @ApiParam(value = "预提凭证会计年度")
    @Alias("GJAHR2")
    private String gjahr2;
}