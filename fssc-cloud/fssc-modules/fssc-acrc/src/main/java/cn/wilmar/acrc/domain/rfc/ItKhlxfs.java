package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiParam;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: ItKhlxfs
 * @description: 智能对账系统配置，联系人信息
 * @author: guofeng5
 * @createAt: 2024-02-26 9:20
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-26 9:20
 * @comments: 需要同步税票接收人，询征人至SAP
 * @version: V1.0
 */
@Data
public class ItKhlxfs implements Serializable {
    @Alias("BUKRS")
    @ApiParam(value = "公司代码")
    private String bukrs;
    @Alias("VKORG")
    @ApiParam(value = "销售组织")
    private String vkorg;
    @ApiParam(value = "销售业务线编码")
    @Alias("YLINE")
    private String yline;
    @Alias("KUNNR")
    @ApiParam(value = "客户编号")
    private String kunnr;
    @Alias("SEQNR")
    @ApiParam(value = "有相同代码的信息类型记录数")
    private int seqnr;
    @Alias("ZSJYT")
    @ApiParam(value = "数据用途,数据用途，询证人5，税票接收人，1")
    private String zsjyt;
    @Alias("ZJBLXR")
    @ApiParam(value = "是否基本联系人，第一个税接收人，是否基本联系人传1表示是")
    private String zjblxr;
    @Alias("NACHN")
    @ApiParam(value = "姓名")
    private String nachn;
    @Alias("ZIPHONE")
    @ApiParam(value = "手机号")
    private String ziphone;
    @Alias("ZEMAIL")
    @ApiParam(value = "邮箱地址")
    private String zemail;
    @Alias("ZSFYSH")
    @ApiParam(value = "是否已审核")
    private String zsfysh;
    @Alias("ERDAT")
    @ApiParam(value = "记录建立日期")
    private String erdat;
    @Alias("CUSER")
    @ApiParam(value = "创建人")
    private String cuser;
    @Alias("ZSHDATE")
    @ApiParam(value = "审批日期")
    private String zshdate;
    @Alias("ZSHNAME")
    @ApiParam(value = "审批人")
    private String zshname;
}