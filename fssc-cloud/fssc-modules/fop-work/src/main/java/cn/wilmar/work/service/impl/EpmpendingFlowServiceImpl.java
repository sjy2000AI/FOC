package cn.wilmar.work.service.impl;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.ModuleConfig;
import cn.wilmar.work.domain.WorkCalendar;
import cn.wilmar.work.service.IEpmpendingService;
import cn.wilmar.work.service.IWorkCalendarService;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import org.mybatis.spring.SqlSessionTemplate;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.EpmpendingFlowMapper;
import cn.wilmar.work.service.IModuleConfigService;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.service.IEpmpendingFlowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.sql.DataSource;

/**
 * EPM作业待办业务流转Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-10
 */
@Service
public class EpmpendingFlowServiceImpl extends ServiceImpl<EpmpendingFlowMapper, EpmpendingFlow> implements IEpmpendingFlowService
{
    @Autowired
    private EpmpendingFlowMapper epmpendingFlowMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IModuleConfigService moduleConfigService;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private SqlSessionTemplate sqlSessionTemplate;

    private static final Logger log = LoggerFactory.getLogger(EpmpendingFlowServiceImpl.class);

    private final RedissonClient redissonClient;

    // 超时施放时间
    private static final long LOCK_KEY_TIME = 30L;
    // 等待时间
    private static final long LOCK_WAIT_TIME = 0L;
    private static final String LOCK_KEY = "foc-claim";
    @Autowired
    public EpmpendingFlowServiceImpl(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 根据单据号+轮次查询epmpending
     * @author kongjie
     */
//    @Slave
    @Override
    public EpmpendingFlow getByDocumentNumber(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<EpmpendingFlow> epmpendingFlowWrapper = new LambdaQueryWrapper<>();
        epmpendingFlowWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                .eq(EpmpendingFlow::getPushTimes, pushTimes)
                .orderByDesc(EpmpendingFlow::getCreateTime)
                .last("limit 1");
        return super.getOne(epmpendingFlowWrapper);
    }

    @Slave
    @Override
    public EpmpendingFlow getByEpmpendingId(String epmpendingId) {
        LambdaQueryWrapper<EpmpendingFlow> epmpendingFlowWrapper = new LambdaQueryWrapper<>();
        epmpendingFlowWrapper.eq(EpmpendingFlow::getDocumentId, epmpendingId)
                .orderByDesc(EpmpendingFlow::getCreateTime)
                .last("limit 1");
        return super.getOne(epmpendingFlowWrapper);
    }

    @Slave
    @Override
    public List<EpmpendingFlow> listByBillFlag(List<String> billFlagList) {
        if (CollUtil.isNotEmpty(billFlagList)) {
            LambdaQueryWrapper<EpmpendingFlow> epmpendingFlowLambdaQueryWrapper = new LambdaQueryWrapper<>();
            epmpendingFlowLambdaQueryWrapper.in(EpmpendingFlow::getBillFlag, billFlagList);
            return super.list(epmpendingFlowLambdaQueryWrapper);
        }else {
            return ListUtil.empty();
        }
    }

    /**
     * 查询EPM作业待办业务流转
     * 
     * @param id EPM作业待办业务流转主键
     * @return EPM作业待办业务流转
     */
    @Slave
    @Override
    public EpmpendingFlow selectEpmpendingFlowById(String id) {
        LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingFlow::getId, id);
        return epmpendingFlowMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public long selectEpmpendingFlowCount(EpmpendingFlow epmpendingFlow) {
        String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        return epmpendingFlowMapper.selectEpmpendingFlowCount(epmpendingFlow, usercode);
    }

    /**
     * 查询EPM作业待办业务流转列表
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return EPM作业待办业务流转
     */
    @Slave
    @Override
    public List<EpmpendingFlow> selectEpmpendingFlowList(EpmpendingFlow epmpendingFlow) {
        String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        return epmpendingFlowMapper.selectEpmpendingFlowList(epmpendingFlow, usercode);
    }
/*
    public List<EpmpendingFlow> selectEpmpendingFlowList(EpmpendingFlow epmpendingFlow) {
        String usercode = remoteFopSystemService.getUserByUsername(SecurityContextHolder.getUserName(), SecurityConstants.INNER).getData().getUserCode();
        LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getDocumentNumber()),EpmpendingFlow::getDocumentNumber,epmpendingFlow.getDocumentNumber())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getPendingDay()),EpmpendingFlow::getPendingDay,epmpendingFlow.getPendingDay())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getDocumentLevel()),EpmpendingFlow::getDocumentLevel,epmpendingFlow.getDocumentLevel())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getDocumentRisk()),EpmpendingFlow::getDocumentRisk,epmpendingFlow.getDocumentRisk())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getPeocessTypeDesc()),EpmpendingFlow::getPeocessTypeDesc,epmpendingFlow.getPeocessTypeDesc())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getBusinessTypeDesc()),EpmpendingFlow::getBusinessTypeDesc,epmpendingFlow.getBusinessTypeDesc())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getApplicant()),EpmpendingFlow::getApplicant,epmpendingFlow.getApplicant())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getApplyDate()),EpmpendingFlow::getApplyDate,epmpendingFlow.getApplyDate())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getTaskDate()),EpmpendingFlow::getTaskDate,epmpendingFlow.getTaskDate())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getCompanyCode()),EpmpendingFlow::getCompanyCode,epmpendingFlow.getCompanyCode())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getDocumentType()),EpmpendingFlow::getDocumentType,epmpendingFlow.getDocumentType())
                .like(EmptyUtil.isNotEmpty(epmpendingFlow.getSource()),EpmpendingFlow::getSource,epmpendingFlow.getSource())
                .eq(EpmpendingFlow::getOwnerId, usercode)
                .and(i -> i.eq(EpmpendingFlow::getBillFlag,"0").or().eq(EpmpendingFlow::getBillFlag,"8"))
                .orderByDesc(EpmpendingFlow::getDocumentLevel)
                .orderByAsc(EpmpendingFlow::getCreateTime);
        ;
        return epmpendingFlowMapper.selectList(wrapper);
    }
*/

    /**
     * 新增EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    @Override
    public int insertEpmpendingFlow(EpmpendingFlow epmpendingFlow) {
        epmpendingFlow.setCreateTime(DateUtils.getNowDate());
        return epmpendingFlowMapper.insertEpmpendingFlow(epmpendingFlow);
    }

    /**
     * 修改EPM作业待办业务流转
     * 
     * @param epmpendingFlow EPM作业待办业务流转
     * @return 结果
     */
    @Override
    public int updateEpmpendingFlow(EpmpendingFlow epmpendingFlow)
    {
        epmpendingFlow.setUpdateTime(DateUtils.getNowDate());
        return epmpendingFlowMapper.updateEpmpendingFlow(epmpendingFlow);
    }

    /**
     * 批量删除EPM作业待办业务流转
     * 
     * @param ids 需要删除的EPM作业待办业务流转主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingFlowByIds(String[] ids)
    {
        return epmpendingFlowMapper.deleteEpmpendingFlowByIds(ids);
    }

    /**
     * 删除EPM作业待办业务流转信息
     * 
     * @param id EPM作业待办业务流转主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingFlowById(String id)
    {
        return epmpendingFlowMapper.deleteEpmpendingFlowById(id);
    }

    /**
     * 导入EPM作业待办业务流转数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importEpmpendingFlow(List<EpmpendingFlow> dataList, boolean updateSupport, String operName)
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

    /**
     * 认领单据
     * @author kongjie
     */
    @Override
    public void fetchDocu(Map<String, Object> params) {
        RLock lock = redissonClient.getLock(LOCK_KEY);
        String userName = SecurityContextHolder.getUserName();
        log.info(userName+"创建了锁:"+LOCK_KEY+","+System.currentTimeMillis());
        try {
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_KEY_TIME, TimeUnit.SECONDS);
            // 获取到锁了
            if (acquired) {
                log.info(userName+"获取到了锁:"+LOCK_KEY+","+System.currentTimeMillis());
                epmpendingFlowMapper.fetchDocu(params);
            }
            else{
                log.info(userName+"没有获取到锁:"+LOCK_KEY+","+System.currentTimeMillis());
                String errorMsg = String.format("分布式锁报错：领单操作正在进行中");
                log.error(errorMsg);
                throw new ServiceException(String.format("系统繁忙，请稍后重试"));
            }
        }catch (Exception e){
            throw new ServiceException(e.getMessage());
        }finally {
            //释放锁
            if (lock != null && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 封装成按 (document_number, push_times) 分批处理 + 统计详情
     */
    @Override
    public int processDocumentXc() {
        int batchSize = 500; // 每批次最多处理 500 条记录
        int successCount = 0;
        int totalProcessed = 0;

        try {
            ModuleConfig config = moduleConfigService.getModuleByModuleDetail("xc");
            LocalDateTime onlineTime = config.getOnlineTime();

            // Step 1: 一次性获取所有需要处理的 (document_number, push_times)
            List<Map<String, Object>> allRecords = epmpendingFlowMapper.getAllDocumentPushTimes(onlineTime);
            log.info("共找到 {} 条 (document_number, push_times) 记录", allRecords.size());

            if (CollUtil.isEmpty(allRecords)) {
                log.warn("未找到满足条件的数据，跳过瑕疵流程生成");
                return 0;
            }

            // Step 2: 分批处理
            for (int i = 0; i < allRecords.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allRecords.size());
                List<Map<String, Object>> batch = allRecords.subList(i, end);

                log.info("开始处理第 {} - {} 条，共 {} 条", i, end, batch.size());

                boolean batchSuccess = batchProcess(batch);
                if (batchSuccess) {
                    successCount += batch.size();
                } else {
                    log.warn("批次处理部分失败，请查看日志定位具体错误");
                }

                log.info("完成处理第 {} - {} 条，成功处理 {} 条", i, end, batch.size());
            }

            log.info("总共处理 {} 条，成功生成 {} 条", allRecords.size(), successCount);
            return successCount;

        } catch (Exception e) {
            log.error("瑕疵流程生成失败", e);
            throw new RuntimeException("瑕疵流程生成失败：" + e.getMessage(), e);
        }
    }

    /**
     * 处理单条记录，调用存储过程
     * @param documentNumber 单据号
     * @param pushTimes 推送次数
     * @return 处理是否成功
     */
    public boolean processSingle(String documentNumber, Integer pushTimes,String userCode,String nickName,String myDept,String myTeam) {
        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall("{call getDocument_XC_create_Cschma(?, ?, ?, ?, ?, ?)}")) {

            // 设置存储过程参数
            cs.setString(1, documentNumber);
            cs.setInt(2, pushTimes);
            cs.setString(3, userCode);
            cs.setString(4, nickName);
            cs.setString(5, myDept);
            cs.setString(6, myTeam);

            // 执行存储过程
            cs.execute();
            return true;

        } catch (Exception e) {
            log.error("单条请求单据处理失败，documentNumber: {}, pushTimes: {}", documentNumber, pushTimes, e);
            return false;
        }
    }

    /**
     * 批量调用存储过程，传入多个 (document_number, push_times)
     */
    private boolean batchProcess(List<Map<String, Object>> batch) {
        String currentDocNo = null;
        Integer currentPushTimes = null;

        try (Connection conn = dataSource.getConnection();
             CallableStatement cs = conn.prepareCall("{call getDocument_XC_create(?, ?)}")) {

            conn.setAutoCommit(false); // 开启事务

            for (Map<String, Object> record : batch) {
                currentDocNo = (String) record.get("document_number");
                currentPushTimes = ((Number) record.get("push_times")).intValue();

                cs.setString(1, currentDocNo);
                cs.setInt(2, currentPushTimes);
                cs.execute(); // 逐条执行
            }

            conn.commit(); // 提交事务
            return true;

        } catch (Exception e) {
            log.error("单据 {} / {} 处理失败", currentDocNo, currentPushTimes, e);
            return false;
        }
    }

    private void closeQuietly(AutoCloseable... closeables) {
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {}
            }
        }
    }
}
