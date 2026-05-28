package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmControlAreas;
import com.ruoyi.system.domain.vo.mdm.MuleResultControlAreasVO;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_control_areas(SAP信贷控制范围主数据)】的数据库操作Service
* @createDate 2024-03-24 09:58:27
*/
public interface IMdmControlAreasService extends IService<MdmControlAreas> {

    /**
     * 保存SAP信贷控制范围主数据
     * @param list
     * @return
     */
    void insertBatch(List<MdmControlAreas> list);

    /**
     * 获取所有SAP信贷控制范围主数据
     * @return
     */
    List<MdmControlAreas> listAll();

    /**
     * 按条件查询SAP信贷控制范围主数据
     * @param filter
     * @return
     */
    List<MdmControlAreas> list(MdmControlAreas filter);

    /**
     * xxlJob调用mule接口查询SAP信贷控制范围主数据
     */
    MuleResultControlAreasVO synControlAreas();

    /**
     * 查询信贷控制范围列表（按公司代码和信贷控制范围筛选）
     * @param bukrs 公司代码
     * @param kkber 信贷控制范围
     * @return 信贷控制范围信息列表
     */
    List<MdmControlAreas> selectPageList(String bukrs, String kkber);

}
