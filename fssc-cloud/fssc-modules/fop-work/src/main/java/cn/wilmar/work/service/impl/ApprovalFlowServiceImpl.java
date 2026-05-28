package cn.wilmar.work.service.impl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cn.wilmar.work.domain.ApprovalScore;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.mapper.ApprovalScoreMapper;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ApprovalFlowMapper;
import cn.wilmar.work.domain.ApprovalFlow;
import cn.wilmar.work.service.IApprovalFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审批意见-流程配置Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@Service
public class ApprovalFlowServiceImpl extends ServiceImpl<ApprovalFlowMapper, ApprovalFlow> implements IApprovalFlowService
{
    @Autowired
    private ApprovalFlowMapper approvalFlowMapper;

    @Autowired
    private ApprovalScoreMapper approvalScoreMapper;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    private static final Logger log = LoggerFactory.getLogger(ApprovalFlowServiceImpl.class);

    /**
     * 查询审批意见-流程配置
     * 
     * @param id 审批意见-流程配置主键
     * @return 审批意见-流程配置
     */
    @Slave
    @Override
    public ApprovalFlow selectApprovalFlowById(String id) {
        LambdaQueryWrapper<ApprovalFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalFlow::getId, id);
        return approvalFlowMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public long selectApprovalFlowCount(ApprovalFlow approvalFlow) {
        LambdaQueryWrapper<ApprovalFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionCode()), ApprovalFlow::getApprovalOpinionCode, approvalFlow.getApprovalOpinionCode())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionType()), ApprovalFlow::getApprovalOpinionType, approvalFlow.getApprovalOpinionType())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinion()), ApprovalFlow::getApprovalOpinion, approvalFlow.getApprovalOpinion())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionClass()), ApprovalFlow::getApprovalOpinionClass, approvalFlow.getApprovalOpinionClass())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionSubclass()), ApprovalFlow::getApprovalOpinionSubclass, approvalFlow.getApprovalOpinionSubclass())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getProcessType()), ApprovalFlow::getProcessType, approvalFlow.getProcessType())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getBusinessType()), ApprovalFlow::getBusinessType, approvalFlow.getBusinessType())
                .orderByDesc(ApprovalFlow::getCreateTime)
        ;
        return approvalFlowMapper.selectCount(wrapper);
    }

    /**
     * 查询审批意见-流程配置列表
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 审批意见-流程配置
     */
    @Slave
    @Override
    public List<ApprovalFlow> selectApprovalFlowList(ApprovalFlow approvalFlow) {
        LambdaQueryWrapper<ApprovalFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionCode()), ApprovalFlow::getApprovalOpinionCode, approvalFlow.getApprovalOpinionCode())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionType()), ApprovalFlow::getApprovalOpinionType, approvalFlow.getApprovalOpinionType())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinion()), ApprovalFlow::getApprovalOpinion, approvalFlow.getApprovalOpinion())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionClass()), ApprovalFlow::getApprovalOpinionClass, approvalFlow.getApprovalOpinionClass())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getApprovalOpinionSubclass()), ApprovalFlow::getApprovalOpinionSubclass, approvalFlow.getApprovalOpinionSubclass())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getProcessType()), ApprovalFlow::getProcessType, approvalFlow.getProcessType())
                .like(EmptyUtil.isNotEmpty(approvalFlow.getBusinessType()), ApprovalFlow::getBusinessType, approvalFlow.getBusinessType())
                .orderByDesc(ApprovalFlow::getCreateTime)
        ;
        return approvalFlowMapper.selectList(wrapper);
    }

    /**
     * 新增审批意见-流程配置
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 结果
     */
    @Override
    public int insertApprovalFlow(ApprovalFlow approvalFlow) {
        approvalFlow.setCreateTime(DateUtils.getNowDate());
        return approvalFlowMapper.insertApprovalFlow(approvalFlow);
    }

    /**
     * 修改审批意见-流程配置
     * 
     * @param approvalFlow 审批意见-流程配置
     * @return 结果
     */
    @Override
    public int updateApprovalFlow(ApprovalFlow approvalFlow)
    {
        approvalFlow.setUpdateTime(DateUtils.getNowDate());
        return approvalFlowMapper.updateApprovalFlow(approvalFlow);
    }

    /**
     * 批量删除审批意见-流程配置
     * 
     * @param ids 需要删除的审批意见-流程配置主键
     * @return 结果
     */
    @Override
    public int deleteApprovalFlowByIds(String[] ids)
    {
        return approvalFlowMapper.deleteApprovalFlowByIds(ids);
    }

    /**
     * 删除审批意见-流程配置信息
     * 
     * @param id 审批意见-流程配置主键
     * @return 结果
     */
    @Override
    public int deleteApprovalFlowById(String id)
    {
        return approvalFlowMapper.deleteApprovalFlowById(id);
    }

    /**
     * 导入审批意见-流程配置数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importApprovalFlow(List<ApprovalFlow> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Slave
    @Override
    public List<ApprovalFlow> getPassBackDrop(String documentNumber, Integer pushTimes) {
        // 查找该单据的流程类型、业务类型
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        epmpendingLambdaQueryWrapper
                .eq(Epmpending::getDocumentNumber,documentNumber)
                .eq(Epmpending::getPushTimes, pushTimes)
                .orderByDesc(Epmpending::getCreateTime)
                .last("limit 1");
        Epmpending epmpending = epmpendingMapper.selectOne(epmpendingLambdaQueryWrapper);

        // 查找匹配流程类型、业务类型的ApprovalScore
        LambdaQueryWrapper<ApprovalFlow> approvalScoreLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalScoreLambdaQueryWrapper
                .and(i -> i.eq(ApprovalFlow::getProcessType, epmpending.getProcessType()).or().eq(ApprovalFlow::getProcessType,"通配"))
                .and(i -> i.eq(ApprovalFlow::getBusinessType, epmpending.getBusinessType()).or().eq(ApprovalFlow::getBusinessType,"通配"));
        return approvalFlowMapper.selectList(approvalScoreLambdaQueryWrapper);
    }

    @Slave
    @Override
    public List<ApprovalScore> getPassBack(String documentNumber, Integer pushTimes,String approvalOpinionType) {
        // 查找该单据的流程类型、业务类型
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        epmpendingLambdaQueryWrapper
                .eq(Epmpending::getDocumentNumber,documentNumber)
                .eq(Epmpending::getPushTimes, pushTimes)
                .orderByDesc(Epmpending::getCreateTime)
                .last("limit 1");
        Epmpending epmpending = epmpendingMapper.selectOne(epmpendingLambdaQueryWrapper);

        // 查找匹配流程类型、业务类型的ApprovalScore
        LambdaQueryWrapper<ApprovalFlow> approvalScoreLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalScoreLambdaQueryWrapper
                .and(i -> i.eq(ApprovalFlow::getProcessType, epmpending.getProcessType()).or().eq(ApprovalFlow::getProcessType,"通配"))
                .and(i -> i.eq(ApprovalFlow::getBusinessType, epmpending.getBusinessType()).or().eq(ApprovalFlow::getBusinessType,"通配"))
                .and(i -> i.eq(ApprovalFlow::getApprovalOpinionType, approvalOpinionType));

        List<ApprovalFlow> approvalFlowList = approvalFlowMapper.selectList(approvalScoreLambdaQueryWrapper);

        Set<String> approvalOpinionCodeSet = new HashSet<>();
        for (ApprovalFlow approvalFlow : approvalFlowList) {
            approvalOpinionCodeSet.add(approvalFlow.getApprovalOpinionCode());
        }

        LambdaQueryWrapper<ApprovalScore> approvalScoreLambdaQueryWrapper1 = new LambdaQueryWrapper<>();
        if (!approvalOpinionCodeSet.isEmpty()) {
            approvalScoreLambdaQueryWrapper1.in(ApprovalScore::getApprovalOpinionCode, approvalOpinionCodeSet);
        }
       return  approvalScoreMapper.selectList(approvalScoreLambdaQueryWrapper1);
    }

    @Override
    public void removeApprovalFlow(String[] approvalOpinionCodes)
    {
        LambdaQueryWrapper<ApprovalFlow> approvalFlowLambdaQueryWrapper =new LambdaQueryWrapper<>();
        approvalFlowLambdaQueryWrapper.in(ApprovalFlow::getApprovalOpinionCode, Arrays.asList(approvalOpinionCodes)).eq(ApprovalFlow::getIsDeleted,0);
        List<ApprovalFlow> approvalFlowList =approvalFlowMapper.selectList(approvalFlowLambdaQueryWrapper);
        if (approvalFlowList != null && !approvalFlowList.isEmpty()) {
            for (ApprovalFlow approvalFlow : approvalFlowList) {
                log.info(approvalFlow.getApprovalOpinionCode());
                approvalFlowMapper.removeApprovalFlow(approvalFlow.getApprovalOpinionCode());
            }
        }
    }
}
