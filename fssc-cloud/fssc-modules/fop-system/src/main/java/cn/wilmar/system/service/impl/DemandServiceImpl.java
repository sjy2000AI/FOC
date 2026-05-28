package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.Demand;
import cn.wilmar.system.mapper.DemandMapper;
import cn.wilmar.system.service.IDemandService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * rpa业务需求平台Service业务层处理
 * 
 * @author shijunyi

 */
@Service
public class DemandServiceImpl implements IDemandService
{
    private static final Logger log = LoggerFactory.getLogger(DemandServiceImpl.class);
    @Resource
    private DemandMapper demandMapper;

    /**
     * 查询rpa业务需求平台
     * 
     * @param id rpa业务需求平台主键
     * @return rpa业务需求平台
     */
    @Override
    public Demand selectDemandById(Long id)
    {
        return demandMapper.selectDemandById(id);
    }

    /**
     * 查询rpa业务需求平台列表
     * 
     * @param demand rpa业务需求平台
     * @return rpa业务需求平台
     */
    @Override
    public List<Demand> selectDemandList(Demand demand)
    {
        return demandMapper.selectDemandList(demand);
    }

    /**
     * 新增rpa业务需求平台
     * 
     * @param demand rpa业务需求平台
     * @return 结果
     */
    @Override
    public int insertDemand(Demand demand)
    {
        demand.setCreateTime(DateUtils.getNowDate());
        return demandMapper.insertDemand(demand);
    }

    /**
     * 修改rpa业务需求平台
     * 
     * @param demand rpa业务需求平台
     * @return 结果
     */
    @Override
    public int updateDemand(Demand demand)
    {
        demand.setUpdateTime(DateUtils.getNowDate());
        return demandMapper.updateDemand(demand);
    }

    /**
     * 批量删除rpa业务需求平台
     * 
     * @param ids 需要删除的rpa业务需求平台主键
     * @return 结果
     */
    @Override
    public int deleteDemandByIds(Long[] ids)
    {
        return demandMapper.deleteDemandByIds(ids);
    }

    /**
     * 删除rpa业务需求平台信息
     * 
     * @param id rpa业务需求平台主键
     * @return 结果
     */
    @Override
    public int deleteDemandById(Long id)
    {
        return demandMapper.deleteDemandById(id);
    }



    /**
     * 导入用户数据
     *
     *
     * @param UpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDemand(List<Demand> demandList, boolean UpdateSupport, String operName)
    {
        if (StringUtils.isNull(demandList) || demandList.isEmpty())
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (Demand demand : demandList)
        {
            try
            {
                // 验证是否存在这个用户
                Demand u = demandMapper.selectDemandByDemandName(demand.getDemandName() );
                if (StringUtils.isNull(u))
                {
                    demand.setDemandName(demand.getDemandName());
                    demand.setCreateBy(operName);
                    this.insertDemand(demand);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "rpa信息" + demand.getDemandName() + " 导入成功");
                }
                else if (UpdateSupport)
                {
                    this.updateDemand(demand);
                    demand.setUpdateBy(operName);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "rpa信息 " +demand.getDemandName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "rpa信息" + demand.getDemandName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + demand.getDemandName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    /**
     * 更新指定idList的project_code
     * @author KongJie
     */
    @Override
    public int updateProjectCode(String idList, String code) {
        return demandMapper.updateProjectCode(idList,code);
    }


}
