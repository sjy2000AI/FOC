package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_basic(客户主数据基本信息)】的数据库操作Mapper
 * @createDate 2024-01-15 13:09:26
 * @Entity com.ruoyi.system.domain.MdmCustomerBasic
 */
public interface MdmCustomerBasicMapper extends BaseMapper<MdmCustomerBasic> {

    int saveOrUpdate(List<MdmCustomerBasic> customerBasicList);

    List<String> getAllGroup();

    List<MdmCustomerBasic> getNonRelatedPartyCustomers(@Param("filter") String filter);
}




