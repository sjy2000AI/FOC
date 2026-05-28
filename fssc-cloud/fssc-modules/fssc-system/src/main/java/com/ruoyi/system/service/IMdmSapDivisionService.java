package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapDivision;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_division(产品组TSPAT)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDivisionService extends IService<MdmSapDivision> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增产品组
     * @Author: yangmingrui
     * @Date: 2024/2/18 17:46
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDivision> list);

    /**
     * @MethodName: getSapDivision
     * @Description: 查询SAP产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 17:48
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDivision>
     */
    List<MdmSapDivision> getSapDivision(MdmSapDivision filter);

    List<MdmSapDivision> listSapDivision(MdmSapDivision filter);

    /**
     * @MethodName: delete
     * @Description: 删除产品组信息
     * @Author: yangmingrui
     * @Date: 2024/2/22 8:28
     * @param: spartList
     * @return: int
     */
    int delete(List<String> spartList);

    /**
     * @MethodName: listAll
     * @Description: 查询所有产品组
     * @Author: yangmingrui
     * @Date: 2024/2/22 15:07
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDivision>
     */
    List<MdmSapDivision> listAll();
}
