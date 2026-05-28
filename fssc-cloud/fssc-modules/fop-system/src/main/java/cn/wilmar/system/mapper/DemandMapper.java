package cn.wilmar.system.mapper;


import cn.wilmar.system.domain.Demand;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * rpa业务需求平台Mapper接口
 * 
 * @author shijunyi
 * @date 2023-10-20
 */
public interface DemandMapper 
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
     * 删除rpa业务需求平台
     * 
     * @param id rpa业务需求平台主键
     * @return 结果
     */
    public int deleteDemandById(Long id);

    /**
     * 批量删除rpa业务需求平台
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDemandByIds(Long[] ids);

    public Demand selectDemandByDemandName(String demandName);

    int updateProjectCode(@Param("idList") String idList, @Param("code") String code);
}
