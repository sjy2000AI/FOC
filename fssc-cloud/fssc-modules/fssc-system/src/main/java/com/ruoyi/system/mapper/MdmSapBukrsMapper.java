package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapBukrs;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.mapper
 * @className: MdmSapBukrsMapper
 * @description: 针对表【mdm_sales_orgnization(SAP销售组织主数据)】的数据库操作Mapper
 * @author: guofeng5
 * @createAt: 2024-01-16 10:05
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-16 10:05
 * @comments: 公司代码主数据的mapper
 * @version: V1.0
 */
public interface MdmSapBukrsMapper extends BaseMapper<MdmSapBukrs> {
    int saveOrUpdate(List<MdmSapBukrs> list);

}