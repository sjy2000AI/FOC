package cn.wilmar.work.service.impl;

import java.util.Date;
import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ExcptionTurnoverNodeMapper;
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import cn.wilmar.work.service.IExcptionTurnoverNodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 异常流转节点Service业务层处理
 * 
 * @author kongjie
 * @date 2024-08-09
 */
@Service
public class ExcptionTurnoverNodeServiceImpl extends ServiceImpl<ExcptionTurnoverNodeMapper, ExcptionTurnoverNode> implements IExcptionTurnoverNodeService
{
    @Autowired
    private ExcptionTurnoverNodeMapper excptionTurnoverNodeMapper;

    private static final Logger log = LoggerFactory.getLogger(ExcptionTurnoverNodeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 异常流转节点主键
     * @return 异常流转节点
     */
    @Slave
    @Override
    public ExcptionTurnoverNode selectExcptionTurnoverNodeById(String id) {
        LambdaQueryWrapper<ExcptionTurnoverNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExcptionTurnoverNode::getId, id)
            .orderByDesc(ExcptionTurnoverNode::getCreateTime)
            .last("limit 1");
        return excptionTurnoverNodeMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 异常流转节点
     */
    @Slave
    @Override
    public List<ExcptionTurnoverNode> selectExcptionTurnoverNodeList(ExcptionTurnoverNode excptionTurnoverNode) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<ExcptionTurnoverNode> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(excptionTurnoverNode.getXxx()), ExcptionTurnoverNode::getXxx, excptionTurnoverNode.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return excptionTurnoverNodeMapper.selectExcptionTurnoverNodeList(excptionTurnoverNode);
    }

    /**
     * 新增
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    @Override
    public boolean insertExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode) {
        excptionTurnoverNode.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(excptionTurnoverNode);
    }

    /**
     * 修改
     * 
     * @param excptionTurnoverNode 异常流转节点
     * @return 结果
     */
    @Override
    public boolean updateExcptionTurnoverNode(ExcptionTurnoverNode excptionTurnoverNode)
    {
        excptionTurnoverNode.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(excptionTurnoverNode);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的异常流转节点主键
     * @return 结果
     */
    @Override
    public boolean deleteExcptionTurnoverNodeByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 异常流转节点主键
     * @return 结果
     */
    @Override
    public boolean deleteExcptionTurnoverNodeById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importExcptionTurnoverNode(List<ExcptionTurnoverNode> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    /**
     * 修复场景0：流转记录push_times为空
     * @return
     */
    public int fixExceptionScene0(){
        return excptionTurnoverNodeMapper.fixExceptionScene0();
    }

    /**
     * 捞异常数据：同一节点记录有多个
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene1(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene1(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(1);
            item.setExceptionMsg("同一节点记录有多个");
        }
        return list;
    }

    /**
     * 捞异常数据：打开时间 小于等于 任务创建时间
     * @param startDate
     * @param endDate
     * @return
     */
    // 报表用
    public List<ExcptionTurnoverNode> fetchExceptionScene2(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene2(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(2);
            item.setExceptionMsg("打开时间小于等于任务创建时间");
        }
        return list;
    }
    // 非报表用
    public List<ExcptionTurnoverNode> innerFetchExceptionScene2(Date startDate, Date endDate){
        return excptionTurnoverNodeMapper.fetchExceptionScene2(startDate, endDate);
    }

    /**
     * 捞异常数据：任务创建时间 大于等于 任务完成时间
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene3(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene3(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(3);
            item.setExceptionMsg("任务创建时间大于等于任务完成时间");
        }
        return list;
    }

    /**
     * 捞异常数据：usercode不等于approver
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene4(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene4(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(4);
            item.setExceptionMsg("usercode不等于approver");
        }
        return list;
    }

    /**
     * 修复异常场景4：usercode不等于approver
     * @return
     */
    public int fixExceptionScene4(){
        return excptionTurnoverNodeMapper.fixExceptionScene4();
    }

    /**
     * 捞异常数据：任务创建时间为空
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene5(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene5(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(5);
            item.setExceptionMsg("任务创建时间为空");
        }
        return list;
    }

    /**
     * 捞异常数据：单据打开时间为空
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene6(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene6(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(6);
            item.setExceptionMsg("单据打开时间为空");
        }
        return list;
    }

    public List<ExcptionTurnoverNode> innerFetchExceptionScene6(Date startDate, Date endDate){
        return excptionTurnoverNodeMapper.fetchExceptionScene6(startDate, endDate);
    }

    /**
     * 捞异常数据：任务完成时间为空
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene7(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene7(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(7);
            item.setExceptionMsg("任务完成时间为空");
        }
        return list;
    }

    /**
     * 捞异常数据：同一单据 不同节点 创建时间相同
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene8(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene8(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(8);
            item.setExceptionMsg("同一单据的不同节点创建时间相同");
        }
        return list;
    }

    /**
     * 捞异常数据：同一单据 不同节点 打开时间相同
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene9(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene9(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(9);
            item.setExceptionMsg("同一单据的不同节点打开时间相同");
        }
        return list;
    }

    public List<ExcptionTurnoverNode> innerFetchExceptionScene9(Date startDate, Date endDate){
        return excptionTurnoverNodeMapper.fetchExceptionScene9(startDate, endDate);
    }

    /**
     * 捞异常数据：同一单据 不同节点 审批时间相同
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene10(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene10(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(10);
            item.setExceptionMsg("同一单据的不同节点审批时间相同");
        }
        return list;
    }

    /**
     * 捞异常数据：create_time 不等于 task_date
     * @param startDate
     * @param endDate
     * @return
     */
    public List<ExcptionTurnoverNode> fetchExceptionScene11(Date startDate, Date endDate){
        List<ExcptionTurnoverNode> list = excptionTurnoverNodeMapper.fetchExceptionScene11(startDate, endDate);
        for (ExcptionTurnoverNode item : list) {
            item.setExceptionCode(11);
            item.setExceptionMsg("create_time不等于task_date");
        }
        return list;
    }


}
