package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.ApprovalFlow;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.ApprovalScoreMapper;
import cn.wilmar.work.domain.ApprovalScore;
import cn.wilmar.work.service.IApprovalScoreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 审批意见-扣分配置Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-11
 */
@Service
public class ApprovalScoreServiceImpl extends ServiceImpl<ApprovalScoreMapper, ApprovalScore> implements IApprovalScoreService
{
    @Autowired
    private ApprovalScoreMapper approvalScoreMapper;

    private static final Logger log = LoggerFactory.getLogger(ApprovalScoreServiceImpl.class);

    /**
     * 查询审批意见-扣分配置
     * 
     * @param id 审批意见-扣分配置主键
     * @return 审批意见-扣分配置
     */
    @Slave
    @Override
    public ApprovalScore selectApprovalScoreById(String id) {
        LambdaQueryWrapper<ApprovalScore> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalScore::getId, id);
        return approvalScoreMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public long selectApprovalScoreCount(ApprovalScore approvalScore) {
        LambdaQueryWrapper<ApprovalScore> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionCode()), ApprovalScore::getApprovalOpinionCode, approvalScore.getApprovalOpinionCode())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionType()), ApprovalScore::getApprovalOpinionType, approvalScore.getApprovalOpinionType())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinion()), ApprovalScore::getApprovalOpinion, approvalScore.getApprovalOpinion())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionClass()), ApprovalScore::getApprovalOpinionClass, approvalScore.getApprovalOpinionClass())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionSubclass()), ApprovalScore::getApprovalOpinionSubclass, approvalScore.getApprovalOpinionSubclass())
                .like(EmptyUtil.isNotEmpty(approvalScore.getOpinionScore()), ApprovalScore::getOpinionScore, approvalScore.getOpinionScore())
                .like(EmptyUtil.isNotEmpty(approvalScore.getIsAgainApproval()), ApprovalScore::getIsAgainApproval, approvalScore.getIsAgainApproval())
                .like(EmptyUtil.isNotEmpty(approvalScore.getOpinionScoreValid()), ApprovalScore::getOpinionScoreValid, approvalScore.getOpinionScoreValid())
                .like(EmptyUtil.isNotEmpty(approvalScore.getIsAgainValid()), ApprovalScore::getIsAgainValid, approvalScore.getIsAgainValid())
                .orderByDesc(ApprovalScore::getCreateTime)
        ;
        return approvalScoreMapper.selectCount(wrapper);
    }

    /**
     * 查询审批意见-扣分配置列表
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 审批意见-扣分配置
     */
    @Slave
    @Override
    public List<ApprovalScore> selectApprovalScoreList(ApprovalScore approvalScore) {
        LambdaQueryWrapper<ApprovalScore> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionCode()), ApprovalScore::getApprovalOpinionCode, approvalScore.getApprovalOpinionCode())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionType()), ApprovalScore::getApprovalOpinionType, approvalScore.getApprovalOpinionType())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinion()), ApprovalScore::getApprovalOpinion, approvalScore.getApprovalOpinion())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionClass()), ApprovalScore::getApprovalOpinionClass, approvalScore.getApprovalOpinionClass())
                .like(EmptyUtil.isNotEmpty(approvalScore.getApprovalOpinionSubclass()), ApprovalScore::getApprovalOpinionSubclass, approvalScore.getApprovalOpinionSubclass())
                .like(EmptyUtil.isNotEmpty(approvalScore.getOpinionScore()), ApprovalScore::getOpinionScore, approvalScore.getOpinionScore())
                .like(EmptyUtil.isNotEmpty(approvalScore.getIsAgainApproval()), ApprovalScore::getIsAgainApproval, approvalScore.getIsAgainApproval())
                .like(EmptyUtil.isNotEmpty(approvalScore.getOpinionScoreValid()), ApprovalScore::getOpinionScoreValid, approvalScore.getOpinionScoreValid())
                .like(EmptyUtil.isNotEmpty(approvalScore.getIsAgainValid()), ApprovalScore::getIsAgainValid, approvalScore.getIsAgainValid())
                .orderByDesc(ApprovalScore::getCreateTime)
        ;
        return approvalScoreMapper.selectList(wrapper);
    }

    /**
     * 新增审批意见-扣分配置
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 结果
     */
    @Override
    public int insertApprovalScore(ApprovalScore approvalScore) {
        approvalScore.setCreateTime(DateUtils.getNowDate());
        return approvalScoreMapper.insertApprovalScore(approvalScore);
    }

    /**
     * 修改审批意见-扣分配置
     * 
     * @param approvalScore 审批意见-扣分配置
     * @return 结果
     */
    @Override
    public int updateApprovalScore(ApprovalScore approvalScore)
    {
        approvalScore.setUpdateTime(DateUtils.getNowDate());
        return approvalScoreMapper.updateApprovalScore(approvalScore);
    }

    /**
     * 批量删除审批意见-扣分配置
     * 
     * @param ids 需要删除的审批意见-扣分配置主键
     * @return 结果
     */
    @Override
    public int deleteApprovalScoreByIds(String[] ids)
    {
        return approvalScoreMapper.deleteApprovalScoreByIds(ids);
    }

    /**
     * 删除审批意见-扣分配置信息
     * 
     * @param id 审批意见-扣分配置主键
     * @return 结果
     */
    @Override
    public int deleteApprovalScoreById(String id)
    {
        return approvalScoreMapper.deleteApprovalScoreById(id);
    }

    /**
     * 导入审批意见-扣分配置数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importApprovalScore(List<ApprovalScore> dataList, boolean updateSupport, String operName)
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
    public ApprovalScore getBackBigType(String backBigType, String backSmallType) {
        // 查找匹配流程类型、业务类型的ApprovalScore
        LambdaQueryWrapper<ApprovalScore> approvalScoreLambdaQueryWrapper = new LambdaQueryWrapper<>();
        approvalScoreLambdaQueryWrapper.eq(ApprovalScore::getApprovalOpinionSubclass,backSmallType).eq(ApprovalScore::getApprovalOpinionClass,backBigType).eq(ApprovalScore::getIsDeleted,0);
        return super.getOne(approvalScoreLambdaQueryWrapper);
    }
}
