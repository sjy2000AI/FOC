package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: CfgMatchContractTermDTO
 * @Description: 匹配合同条款配置表上传模版
 * @Author: yangmingrui
 * @CreateAt: 2025-08-14 22:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-14 22:07
 * @Comments: 匹配合同条款配置表上传模版
 * @version: V1.0
 */
@Data
public class CfgMatchContractTermDTO extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING, prompt = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "系统")
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING, prompt = "系统")
    private String kdgrp;

    @ApiModelProperty(value = "匹配维度")
    @Excel(name = "匹配维度", cellType = Excel.ColumnType.STRING, prompt = "匹配维度")
    private String matchDimension;

}
