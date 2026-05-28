package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmVendorBukrs;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_vendor_bukrs(关联方的公司 公司代码与其对应的客户和供应商编码)】的数据库操作Mapper
* @createDate 2024-03-15 09:48:11
* @Entity com.ruoyi.system.domain.MdmVendorBukrs
*/
public interface MdmVendorBukrsMapper extends BaseMapper<MdmVendorBukrs> {

    /**
     * 批量添加行项目
     * @param: list
     * @return:
     */
    int insertBatch(List<MdmVendorBukrs> list);
}




