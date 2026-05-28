package com.ruoyi.system.api.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api.domain
 * @className: MdmSapSalesLineFilter
 * @description: 用于查询SAP信贷范围产品组主数据
 * @author: guofeng5
 * @createAt: 2024-04-28 19:06
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-28 19:06
 * @comments: 封装查询条件
 * @version: V1.0
 */
@Data
public class MdmSapSalesLineFilter implements Serializable {
    private String yline;
    private List<String> kkbers;
}