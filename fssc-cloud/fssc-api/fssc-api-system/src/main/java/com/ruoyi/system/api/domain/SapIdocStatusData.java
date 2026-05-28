package com.ruoyi.system.api.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IDOC状态返回的主体信息
 * @date 2024/3/24 10:08
 */
@ApiModel(value = "SAP IDOC状态返回信息")
@Data
public class SapIdocStatusData {

    @ApiModelProperty(value = "每笔数据的唯一ID")
    @JsonProperty("intid")
    @Alias("intid")
    private String intId;

    @ApiModelProperty(value = "凭证号")
    @JsonProperty("doc_number")
    @Alias("doc_number")
    private String docNumber;

    @ApiModelProperty(value = "物料凭证年度")
    @JsonProperty("doc_year")
    @Alias("doc_year")
    private String docYear;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "消息文本")
    private String message;

    @ApiModelProperty(value = "扩展字段")
    @JsonProperty("znote_ext")
    @Alias("znote_ext")
    private String noteExt;

    @ApiModelProperty(value = "扩展字段1")
    @JsonProperty("znote_ext1")
    @Alias("znote_ext1")
    private String noteExt1;

    @ApiModelProperty(value = "扩展字段2")
    @JsonProperty("znote_ext2")
    @Alias("znote_ext2")
    private String noteExt2;

    @ApiModelProperty(value = "扩展字段3")
    @JsonProperty("znote_ext3")
    @Alias("znote_ext3")
    private String noteExt3;

    @JsonProperty("zsgesb003")
    @Alias("zsgesb003")
    private List<SapIdocStatus> statusDetail;
}
