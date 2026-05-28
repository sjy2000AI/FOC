package cn.wilmar.work.mapper;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.EpmpendingFlow;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * EPM作业待办业务流转Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-10
 */
public interface EpmpendingFlowMapper extends BaseMapper<EpmpendingFlow>
{
    /**
     * 查询EPM作业待办业务流转
     * 
     * @param id EPM作业待办业务流转主键
     * @return EPM作业待办业务流转
     */
    public EpmpendingFlow selectEpmpendingFlowById(String id);

    /**
     * 查询EPM作业待办业务流转列表
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return EPM作业待办业务流转集合
     */
    public List<EpmpendingFlow> selectEpmpendingFlowList(@Param("epmpendingFlow") EpmpendingFlow epmpendingFlow, @Param("applicant") String applicant);


    /**
     * 查询改善建议
     *
     * @return EPM作业待办业务流转集合
     */
    public List<EpmpendingFlow> selectEpmpendingFlowApplyList(@Param("applicant") String applicant);

    /**
     * 新增EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    public int insertEpmpendingFlow(EpmpendingFlow epmpendingFlow);

    /**
     * 修改EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    public int updateEpmpendingFlow(EpmpendingFlow epmpendingFlow);

    /**
     * 删除EPM作业待办业务流转
     * 
     * @param id EPM作业待办业务流转主键
     * @return 结果
     */
    public int deleteEpmpendingFlowById(String id);

    /**
     * 批量删除EPM作业待办业务流转
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEpmpendingFlowByIds(String[] ids);

    int fetchDocu(Map<String, Object> paramMap);

    long selectEpmpendingFlowCount(EpmpendingFlow epmpendingFlow, String usercode);

    /**
     * 获取所有符合条件的 (document_number, push_times) 记录
     */
    List<Map<String, Object>> getAllDocumentPushTimes(@Param("onlineTime") LocalDateTime onlineTime);


}
