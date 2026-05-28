package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.CustomerDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.mapper
 * @description: 封装按公司代码，销售组织，事业部加载客户接口
 * @author: guofeng5
 * @createAt: 2024-04-26 16:31
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-26 16:31
 * @comments: 封装按公司代码，销售组织，事业部加载客户接口
 * @version: V1.0
 */
public interface MdmCustomerInfoMapper extends BaseMapper<CustomerDTO> {

    /**
     * 按公司代码，销售组织，产品线加载客户信息
     * @param: bukrs 公司编码
     * @param: vkorg 销售组织编码
     * @param: spartList 产品线清单
     * @return:
     */
    List<CustomerDTO> selectCustomerInfo(@Param("bukrs") String bukrs,
                                         @Param("vkorg") String vkorg,
                                         @Param("spartList") List<String> spartList);

    List<CustomerDTO> selectAllSalesStatusCustomerInfo(@Param("bukrs") String bukrs,
                                                       @Param("vkorg") String vkorg,
                                                       @Param("spartList") List<String> spartList);

    List<CustomerDTO> getCustomerFreezeStatusInfo(@Param("bukrs") String bukrs,
                                                  @Param("vkorg") String vkorg,
                                                  @Param("spartList") List<String> spartList,
                                                  @Param("kunnr") String kunnr);
}
