package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 异常流转节点Service接口
 * 
 * @author kongjie
 * @date 2024-08-09
 */
public interface IExcptionTurnoverNodeService extends IService<ExcptionTurnoverNode>
{
    /**
     * 查询
     * 
     * @param id 异常流转节点主键
     * @return 异常流转节点
     */
    public ExcptionTurnoverNode selectExcptionTurnoverNodeById(String id);

    /**
     * 查询列表
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 异常流转节点集合
     */
    public List<ExcptionTurnoverNode> selectExcptionTurnoverNodeList(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 新增
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    public boolean insertExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 修改
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    public boolean updateExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的异常流转节点主键集合
     * @return 结果
     */
    public boolean deleteExcptionTurnoverNodeByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 异常流转节点主键
     * @return 结果
     */
    public boolean deleteExcptionTurnoverNodeById(String id);

    /**
     * 导入
     *
     */
    public String importExcptionTurnoverNode(List<ExcptionTurnoverNode> dataList, boolean updateSupport, String operName);
}
