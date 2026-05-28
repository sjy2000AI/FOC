package cn.wilmar.work.mapper;

import java.util.Date;
import java.util.List;
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 异常流转节点Mapper接口
 * 
 * @author kongjie
 * @date 2024-08-09
 */
public interface ExcptionTurnoverNodeMapper extends BaseMapper<ExcptionTurnoverNode>
{
    /**
     * 查询异常流转节点
     * 
     * @param id 异常流转节点主键
     * @return 异常流转节点
     */
    public ExcptionTurnoverNode selectExcptionTurnoverNodeById(String id);

    /**
     * 查询异常流转节点列表
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 异常流转节点集合
     */
    public List<ExcptionTurnoverNode> selectExcptionTurnoverNodeList(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 新增异常流转节点
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    public int insertExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 修改异常流转节点
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    public int updateExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 删除异常流转节点
     * 
     * @param id 异常流转节点主键
     * @return 结果
     */
    public int deleteExcptionTurnoverNodeById(String id);

    /**
     * 批量删除异常流转节点
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteExcptionTurnoverNodeByIds(String[] ids);

    int fixExceptionScene0();
    List<ExcptionTurnoverNode> fetchExceptionScene1(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene2(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene3(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene4(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    int fixExceptionScene4();

    List<ExcptionTurnoverNode> fetchExceptionScene5(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene6(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene7(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene8(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene9(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene10(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<ExcptionTurnoverNode> fetchExceptionScene11(@Param("startDate") Date startDate, @Param("endDate") Date endDate);


}
