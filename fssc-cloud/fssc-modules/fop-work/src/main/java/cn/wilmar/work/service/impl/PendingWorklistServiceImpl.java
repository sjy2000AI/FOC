package cn.wilmar.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.work.domain.PendingPlan;
import cn.wilmar.work.domain.PendingRate;
import cn.wilmar.work.domain.PendingWorklist;
import cn.wilmar.work.mapper.PendingWorklistMapper;
import cn.wilmar.work.service.IPendingWorklistService;
import cn.wilmar.work.util.WorkOrderGeneratorUtil;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 我的工单Service业务层处理
 *
 * @author shijunyi
 * @date 2023-11-28
 */
@Service
@Slf4j
public class PendingWorklistServiceImpl implements IPendingWorklistService
{
    @Resource
    private PendingWorklistMapper pendingWorklistMapper;

    @Autowired
    WorkOrderGeneratorUtil workOrderGeneratorUtil;

    @Resource
    private RemoteFopSystemService remoteFopUserService;

    /**
     * 读nacos
     *
     */
    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    /**
     * 查询我的工单
     *
     * @param id 我的工单主键
     * @return 我的工单1
     */
    @Slave
    @Override
    public PendingWorklist selectPendingWorklistById(Long id)
    {
        return pendingWorklistMapper.selectPendingWorklistById(id);
    }

    /**
     * 查询我的工单列表
     *
     * @param pendingWorklist 我的工单
     * @return 我的工单
     */
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u", model = "work")
    public List<PendingWorklist> selectPendingWorklistList(PendingWorklist pendingWorklist)
    {
        List<PendingWorklist> pendingWorklists = pendingWorklistMapper.selectPendingWorklistList(pendingWorklist,fopSystemSchema);
        pendingWorklists.forEach(item->{
            Long id = item.getId();
            List<PendingPlan> pendingPlans = pendingWorklistMapper.selectPendingPlanById(id)
                    .stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            item.setPendingPlanList(pendingPlans);
        });
        return pendingWorklists;
    }

    @Override
    public List<PendingWorklist> selectPendingWorklistListNormal(PendingWorklist pendingWorklist)
    {
        List<PendingWorklist> pendingWorklists = pendingWorklistMapper.selectPendingWorklistListNormal(pendingWorklist);
        pendingWorklists.forEach(item->{
            Long id = item.getId();
            List<PendingPlan> pendingPlans = pendingWorklistMapper.selectPendingPlanById(id)
                    .stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            item.setPendingPlanList(pendingPlans);
        });
        return pendingWorklists;
    }

    @Slave
    @Override
    public List<PendingWorklist> selectPendingWorklistListNew(PendingWorklist pendingWorklist)
    {
        List<PendingWorklist> pendingWorklists = pendingWorklistMapper.selectPendingWorklistListNew(pendingWorklist);
        return pendingWorklists;
    }
    /**
     * 新增我的工单
     *
     * @param pendingWorklist 我的工单
     * @return 结果
     */
    @Override
    public int insertPendingWorklist(PendingWorklist pendingWorklist)
    {

        Map<String, String> map = remoteFopUserService.getAlldept(pendingWorklist.getDeptId(),SecurityConstants.INNER).getData();
        if (CollectionUtils.isEmpty(map)) {
            return -1;
        }
        String myTeam = map.get("myTeam");
        String myDept = map.get("myDept");
        String myCompany = map.get("myCompany");

        pendingWorklist.setPendingId(workOrderGeneratorUtil.generateWorkOrderCode());
        pendingWorklist.setCreateTime(DateUtils.getNowDate());
        if (pendingWorklist.getSchedule()==null){
            pendingWorklist.setSchedule(0);
        }
        if (pendingWorklist.getState()==null){
            pendingWorklist.setState("3");
        }
        if (StringUtils.isEmpty(pendingWorklist.getUserName())){
            throw new ServiceException("责任人不能为空");
        }
        R<FopSysUser> wuxSysUser = remoteFopUserService.findByNickName(pendingWorklist.getUserName(), SecurityConstants.INNER);
        if (R.isError(wuxSysUser) || wuxSysUser.getData() == null){
            throw new ServiceException("请输入正确的责任人");
        }
        pendingWorklist.setMyCompany(myCompany);
        pendingWorklist.setMyDept(myDept);
        pendingWorklist.setMyTeam(myTeam);
        pendingWorklist.setUserId(wuxSysUser.getData().getUserId());
        return pendingWorklistMapper.insertPendingWorklist(pendingWorklist);
    }

    /**
     * 修改我的工单
     *
     * @param pendingWorklist 我的工单
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePendingWorklist(PendingWorklist pendingWorklist)
    {
        Map<String, String> map = remoteFopUserService.getAlldept(pendingWorklist.getDeptId(),SecurityConstants.INNER).getData();
        if (CollectionUtils.isEmpty(map)) {
            return -1;
        }
        String myTeam = map.get("myTeam");
        String myDept = map.get("myDept");
        String myCompany = map.get("myCompany");


        if (StringUtils.isEmpty(pendingWorklist.getUserName())){
            throw new ServiceException("责任人不能为空");
        }
        R<FopSysUser> wuxSysUser = remoteFopUserService.findByNickName(pendingWorklist.getUserName(), SecurityConstants.INNER);
        if (R.isError(wuxSysUser) || wuxSysUser.getData() == null){
            throw new ServiceException("请输入正确的责任人");
        }
        pendingWorklist.setMyCompany(myCompany);
        pendingWorklist.setMyDept(myDept);
        pendingWorklist.setMyTeam(myTeam);
        pendingWorklist.setUserId(wuxSysUser.getData().getUserId());
        pendingWorklist.setUpdateTime(DateUtils.getNowDate());

        List<PendingPlan> pendingPlanList = pendingWorklist.getPendingPlanList();
        pendingPlanList.forEach(pendingPlan -> pendingPlan.setWorkId(pendingWorklist.getId()));

        // 更新 pendingPlanList
        pendingWorklistMapper.deletePendingPlanByWorkId(pendingWorklist.getId());
        if(CollUtil.isNotEmpty(pendingPlanList)) {
            pendingWorklistMapper.batchPendingPlan(pendingPlanList);
        }

        // 查询
        PendingWorklist pendingWorklist1=pendingWorklistMapper.selectPendingWorklistById(pendingWorklist.getId());
        try {
            if (!ObjectUtils.isEmpty(pendingWorklist1)) {
                if (ObjectUtils.isEmpty(pendingWorklist1.getFirstPalnTime())){
                    pendingWorklist.setFirstPalnTime(pendingWorklist.getPlanTime());
                }
                // 计算延迟天数
                if(!ObjectUtils.isEmpty(pendingWorklist1.getFirstPalnTime())&&!ObjectUtils.isEmpty(pendingWorklist1.getPlanTime())){
                    pendingWorklist.setDelayDays(differentDaysByMillisecond(pendingWorklist.getPlanTime(),pendingWorklist1.getFirstPalnTime()));
                }
            }
        } catch (Exception e) {
            log.error("错误：",e);
        }

        return pendingWorklistMapper.updatePendingWorklist(pendingWorklist);
    }

    /**
     * 计算相差天数
     */
    public static int differentDaysByMillisecond(Date date1, Date date2)
    {
        return ((int) ((date1.getTime() - date2.getTime()) / (1000 * 3600 * 24)));
    }
    /**
     * 批量删除我的工单
     *
     * @param ids 需要删除的我的工单主键
     * @return 结果
     */
    @Override
    public int deletePendingWorklistByIds(Long[] ids)
    {
        return pendingWorklistMapper.deletePendingWorklistByIds(ids);
    }

    /**
     * 删除我的工单信息
     *
     * @param id 我的工单主键
     * @return 结果
     */
    @Override
    public int deletePendingWorklistById(Long id)
    {
        return pendingWorklistMapper.deletePendingWorklistById(id);
    }

    @Override
    public int getIndex(String year, String month) {
        return pendingWorklistMapper.getIndex(year,month);
    }

    @Override
    public int updatePendingWorklistByIds() {
        return pendingWorklistMapper.updateWorkListReportTimeByIds();
    }

    /**
     * 查询工单评分列表
     *
     * @param workId
     * @return
     */
    @Override
    public List<PendingRate> selectPendingRateList(Long workId) {
        return pendingWorklistMapper.selectPendingRateById(workId);
    }

    /**
     * 新增工单评分
     *
     * @param workId
     * @param score
     * @return
     */
    @Override
    public int addPendingRate(Long workId, Integer score ,String judge) {
        PendingRate pendingRate = new PendingRate();
        pendingRate.setWorkId(workId);
        pendingRate.setRate(String.valueOf(score));
        pendingRate.setJudge(judge);
        pendingRate.setFillTime(DateUtil.date());
        pendingRate.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        return pendingWorklistMapper.addPendingRate(pendingRate);
    }

    /**
     * 批量删除工单评分
     *
     * @param ids
     * @return
     */
    @Override
    public int deletePendingRateList(Long[] ids) {
        return pendingWorklistMapper.deletePendingRateByWorkIds(ids);
    }

    /**
     * 新增推进计划子信息
     *
     * @param pendingWorklist 我的工单对象
     */
    public void insertPendingPlan(PendingWorklist pendingWorklist)
    {
        List<PendingPlan> pendingPlanList = pendingWorklist.getPendingPlanList();
        Long id = pendingWorklist.getId();
        if (StringUtils.isNotNull(pendingPlanList))
        {
            List<PendingPlan> list = new ArrayList<PendingPlan>();
            for (PendingPlan pendingPlan : pendingPlanList)
            {
                pendingPlan.setWorkId(id);
                list.add(pendingPlan);
            }
            if (list.size() > 0)
            {
                pendingWorklistMapper.batchPendingPlan(list);
            }
        }
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importPendingWorklist(List<PendingWorklist> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for (PendingWorklist pendingWorklist : dataList) {
                if (pendingWorklist.getSchedule()==null){
                    pendingWorklist.setSchedule(0);
                }
                if (pendingWorklist.getState()==null){
                    pendingWorklist.setState("3");
                }
                pendingWorklist.setPendingId(workOrderGeneratorUtil.generateWorkOrderCode());
                R<FopSysUser> wuxSysUser = remoteFopUserService.findByNickName(pendingWorklist.getUserName(), SecurityConstants.INNER);
                if (R.isError(wuxSysUser) || wuxSysUser.getData() == null){
                    throw new ServiceException("请输入正确的责任人");
                }
                pendingWorklist.setUserId(wuxSysUser.getData().getUserId());
                String deptName = pendingWorklist.getMyDept();
                R<FopSysDept> deptByName = remoteFopUserService.getDeptByName(deptName, SecurityConstants.INNER);
                if (R.isError(deptByName) || deptByName.getData() == null){
                    throw new ServiceException("获取部门信息异常");
                }
                pendingWorklist.setDeptId(deptByName.getData().getDeptId());
                R<FopSysDept> dept = remoteFopUserService.getDeptById(deptByName.getData().getParentId(), SecurityConstants.INNER);
                pendingWorklist.setMyCompany(dept.getData().getDeptName());
                pendingWorklist.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
                pendingWorklist.setCreateTime(DateUtils.getNowDate());
                pendingWorklist.setUpdateTime(DateUtils.getNowDate());
                pendingWorklistMapper.insertPendingWorklist(pendingWorklist);

            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }
}
