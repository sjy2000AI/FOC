package cn.wilmar.work.mapper;

import java.util.List;

import cn.wilmar.work.domain.EpmpendingTurnover;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * EPM作业代办审批记录Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-10
 */
public interface EpmpendingTurnoverMapper extends BaseMapper<EpmpendingTurnover>
{
    /**
     * 查询EPM作业代办审批记录
     * 
     * @param id EPM作业代办审批记录主键
     * @return EPM作业代办审批记录
     */
    public EpmpendingTurnover selectEpmpendingTurnoverById(String id);

    /**
     * 查询EPM作业代办审批记录列表
     * 
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return EPM作业代办审批记录集合
     */
    public List<EpmpendingTurnover> selectEpmpendingTurnoverList(EpmpendingTurnover epmpendingTurnover);

    /**
     * 新增EPM作业代办审批记录
     * 
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    public int insertEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover);

    /**
     * 修改EPM作业代办审批记录
     * 
     * @param epmpendingTurnover EPM作业代办审批记录
     * @return 结果
     */
    public int updateEpmpendingTurnover(EpmpendingTurnover epmpendingTurnover);

    /**
     * 删除EPM作业代办审批记录
     * 
     * @param id EPM作业代办审批记录主键
     * @return 结果
     */
    public int deleteEpmpendingTurnoverById(String id);

    /**
     * 批量删除EPM作业代办审批记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEpmpendingTurnoverByIds(String[] ids);

    /**
     * 查询退单节点看到的turnover列表
     * @author kongjie
     */
    List<EpmpendingTurnover> selectListBack(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);

    /**
     * 查询全量turnover列表（任务池进入）
     * @param documentNumber
     * @param pushTimes
     * @return
     */
    List<EpmpendingTurnover> selectListPoolAll(@Param("documentNumber") String documentNumber, @Param("pushTimes") Integer pushTimes);
}
