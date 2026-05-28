package cn.wilmar.acrc.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ConfirmationReportVO
 * @Description: 询证跟进表查询条件VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-22 17:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-22 17:52
 * @Comments: 询证跟进表查询条件VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "询证跟进表查询条件")
public class ConfirmationReportVO extends BaseEntity {

    @ApiModelProperty(value = "公司代码")
    private List<String> bukrs;

    @ApiModelProperty(value = "客户代码")
    private List<String> kunnr;

    @ApiModelProperty(value = "集团")
    private List<String> konzs;

    @ApiModelProperty(value = "系统代码")
    private List<String> kdgrp;

    @ApiModelProperty(value = "截止日期(yyyy-MM-dd)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deadLine;

}
