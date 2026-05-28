package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapXkorg;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.vo.mdm.MdmSapXkorgVO;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_xkorg(SAP虚拟销售组织映射表)】的数据库操作Service
 * @createDate 2024-03-01 14:13:27
 */
public interface IMdmSapXkorgService extends IService<MdmSapXkorg> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增SAP虚拟销售组织映射表
     * @Author: yangmingrui
     * @Date: 2024/3/1 14:22
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapXkorg> list);

    /**
     * @MethodName: getSapXkorg
     * @Description: 根据过滤条件获取SAP虚拟销售组织映射表
     * @Author: yangmingrui
     * @Date: 2024/3/1 14:22
     * @param: filter
     * @return: List<MdmSapXkorg>
     */
    List<MdmSapXkorg> getSapXkorg(MdmSapXkorgVO filter);

    /**
     * @MethodName: delete
     * @Description: 批量删除SAP虚拟销售组织映射表
     * @Author: yangmingrui
     * @Date: 2024/3/1 14:24
     * @param: list
     * @return: int
     */
    int delete(List<MdmSapXkorg> list);

    /**
     * @MethodName: listAll
     * @Description: 查询所有SAP虚拟销售组织映射表
     * @Author: yangmingrui
     * @Date: 2024/3/1 14:24
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapXkorg>
     */
    List<MdmSapXkorg> listAll();

}
