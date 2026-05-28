package cn.wilmar.system.service;

import cn.wilmar.system.domain.Demand;
import com.ruoyi.common.datasource.annotation.RPA;
import com.ruoyi.common.datasource.annotation.Slave;

import java.util.List;

/**
 * rpa业务需求平台Service接口
 * 
 * @author shijunyi
 * @date 2023-10-20
 */
@RPA
public interface IDemandService
{
    /**
     * 查询rpa业务需求平台
     * 
     * @param id rpa业务需求平台主键
     * @return rpa业务需求平台
     */
    public Demand selectDemandById(Long id);

    /**
     * 查询rpa业务需求平台列表
     * 
     * @param demand rpa业务需求平台
     * @return rpa业务需求平台集合
     */
    public List<Demand> selectDemandList(Demand demand);

    /**
     * 新增rpa业务需求平台
     * 
     * @param demand rpa业务需求平台
     * @return 结果
     */
    public int insertDemand(Demand demand);

    /**
     * 修改rpa业务需求平台
     * 
     * @param demand rpa业务需求平台
     * @return 结果
     */
    public int updateDemand(Demand demand);

    /**
     * 批量删除rpa业务需求平台
     * 
     * @param ids 需要删除的rpa业务需求平台主键集合
     * @return 结果
     */
    public int deleteDemandByIds(Long[] ids);

    /**
     * 删除rpa业务需求平台信息
     * 
     * @param id rpa业务需求平台主键
     * @return 结果
     */
    public int deleteDemandById(Long id);

    public String importDemand(List<Demand> demandList, boolean updateSupport, String operName);

    public int updateProjectCode(String idList, String code);
}
