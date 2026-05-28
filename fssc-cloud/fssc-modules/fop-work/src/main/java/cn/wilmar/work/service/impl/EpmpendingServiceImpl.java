package cn.wilmar.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkFlawCreateConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.constant.TurnoverConstants;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.rabbitmq.FlawCreateProsucer;
import cn.wilmar.work.service.IEpmpendingFlowService;
import cn.wilmar.work.service.IEpmpendingService;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.log.WorkLogService;
import cn.wilmar.work.service.user.FocUserService;
import cn.wilmar.work.util.EmptyUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务池派单Service业务层处理
 *
 * @author kongjie
 * @date 2023-12-26
 */
@Service
public class EpmpendingServiceImpl extends ServiceImpl<EpmpendingMapper, Epmpending> implements IEpmpendingService
{
    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Autowired
    private WorkDocumenMdataServiceImpl documenMdataService;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private IEpmpendingFlowService epmpendingFlowService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private GettasklistConfigServiceImpl gettasklistConfigService;

    private final FlawCreateProsucer flawCreateProsucer;


    private static final Logger log = LoggerFactory.getLogger(EpmpendingServiceImpl.class);

    private final HttpMuleService httpMuleService;

    // ESB（票易通）接口地址改为 Nacos 配置注入，避免硬编码
    @Value(
            "${epm.url.batchMasterOrdersUrl}"
    )
    private String batchMasterOrdersUrl;

    @Value(
            "${epm.url.pytSso}"
    )
    private String accessTokenUrl;

    @Value(
            "${epm.url.bizOrderCancel}"
    )
    private String bizOrderCancelUrl;

    @Value("${pyt.appId}")
    private String pytAppId;

    @Value("${pyt.appSecret}")
    private String pytAppSecret;

    @Value("${pyt.ssoUrl}")
    private String pytSaasBaseUrl;

    public EpmpendingServiceImpl(FlawCreateProsucer flawCreateProsucer, HttpMuleService httpMuleService) {
        this.flawCreateProsucer = flawCreateProsucer;
        this.httpMuleService = httpMuleService;
    }

    /**
     * 获取需要被定时任务推送回epm的单子：bill_flag为8、且不需要人工审核的单据
     * @author kongjie
     */
    @Slave
    @Override
    public List<Epmpending> getWaitCommitList() {
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getBillFlag, 8)
                .eq(Epmpending::getAuditIsPerson, false);
        return super.list(wrapper);
    }

    /**
     * 根据单据号+轮次查询epmpending
     * @author kongjie
     */
    @Slave
    public Epmpending getProcessType(String documentNumber){
        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber) // 匹配传入的单据号
                .eq(Epmpending::getIsDeleted, 0) // 未删除
                .orderByDesc(Epmpending::getPushTimes) // 按轮次降序（最大轮次优先）
                .last("limit 1");
        return super.getOne(epmpendingWrapper);
    }

    @Override
    @Async
    public void asyncCreateFlawData(String documentNumber, Integer pushTimes, String currentUsrStr, String currentUserName) {
        // 原 createFlawData 方法逻辑完全迁移过来，无需修改
        try {
            // 参数校验
            if (StringUtils.isEmpty(documentNumber) || pushTimes == null || StringUtils.isEmpty(currentUsrStr) || StringUtils.isEmpty(currentUserName)) {
                log.error("mq生成瑕疵待办前置条件缺失：documentNumber={}, pushTimes={}, currentUsrStr={}, currentUserName={}",
                        documentNumber, pushTimes, currentUsrStr, currentUserName);
                return;
            }
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrStr, SecurityConstants.INNER).getData();
            if (sysUser == null) {
                log.error("获取用户信息失败，无法生成瑕疵待办：currentUsrStr={}", currentUsrStr);
                return;
            }
            String myTeam = "总账";
            String userPost = sysUser.getMyPost();
            String userDept = sysUser.getMyDept();
            if ("审核部".equals(userDept)) {
                if (userPost != null && userPost.contains("经理")) {
                    myTeam = "总账";
                } else if ("实习生".equals(userPost)) {
                    myTeam = "实习生";
                } else {
                    myTeam = "审核员";
                }
            }
            RabbitmqMessageEntity<Map<String, Object>> messageEntity = new RabbitmqMessageEntity<>();
            messageEntity.setMessageId(IdUtil.fastUUID());
            messageEntity.setTimestamp(DateUtil.now());
            messageEntity.setRoutingKey(RabbitmqWorkFlawCreateConfig.ROUTING_KEY_FLAW);
            messageEntity.setServiceName("CreateFlawData");
            messageEntity.setServiceDescription("生成瑕疵待办");

            // 创建数据Map并放入所需参数
            Map<String, Object> dataMap = new HashMap<>(8);
            dataMap.put("documentNumber", documentNumber);
            dataMap.put("pushTimes", pushTimes);
            dataMap.put("userCode", currentUsrStr);
            dataMap.put("nickName", currentUserName);
            dataMap.put("myDept", sysUser.getMyDept());
            dataMap.put("myTeam", myTeam);
            messageEntity.setData(dataMap);

            // 发送信息
            flawCreateProsucer.createFlawData(messageEntity);
            log.info("瑕疵待办MQ消息发送成功，单据号：{}，推送次数：{}，操作人：{}({})，部门：{}",
                    documentNumber, pushTimes, currentUsrStr, currentUserName, sysUser.getMyDept());
        } catch (Exception e) {
            log.error("瑕疵待办MQ消息发送失败，单据号：{}，推送次数：{}，操作人：{}",
                    documentNumber, pushTimes, currentUsrStr, e);
        }
    }

    /**
     * 根据单据号+轮次查询epmpending
     * @author kongjie
     */
//    @Slave
    @Override
    public Epmpending getByDocumentNumber(String documentNumber, Integer pushTimes){
        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getPushTimes, pushTimes)
                .eq(Epmpending::getIsDeleted,0)
                .orderByDesc(Epmpending::getCreateTime)
                .last("limit 1");
        return super.getOne(epmpendingWrapper);
    }

    /**
     * 根据单据号查询epmpending
     * @author kongjie
     */
//    @Slave
    @Override
    public Epmpending getByDocumentNumber(String documentNumber){
        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .orderByDesc(Epmpending::getCreateTime)
                .last("limit 1");
        return super.getOne(epmpendingWrapper);
    }

    /**
     * 根据单据号和轮次查询epmpending
     * @author kongjie
     */
//    @Slave
    @Override
    public Epmpending getBillFalg(String documentNumber,Integer pushTimes){
        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getPushTimes,pushTimes)
                .eq(Epmpending::getIsDeleted,0)
                .orderByDesc(Epmpending::getCreateTime)
                .last("limit 1");
        return super.getOne(epmpendingWrapper);
    }
    /**
     * 查询任务池
     *
     */
    @Slave
    @Override
    public Epmpending selectEpmpendingById(String id) {
        return epmpendingMapper.selectById(id);
    }

    @Slave
    @Override
    public long selectEpmpendingCount(Epmpending epmpending) {
        // 如果没有查询条件，默认用bill_flag!=9
        if (EmptyUtil.isEmpty(epmpending.getDocumentLevel())
                && EmptyUtil.isEmpty(epmpending.getDocumentNumber())
                && EmptyUtil.isEmpty(epmpending.getBillFlag())
                && EmptyUtil.isEmpty(epmpending.getDocumentType())
                && EmptyUtil.isEmpty(epmpending.getProcessType())
                && EmptyUtil.isEmpty(epmpending.getApplicant())
                && CollUtil.isEmpty(epmpending.getTaskDateRange())
        ){
            return epmpendingMapper.selectEpmpendingCountNoQuery();
        }
        // 有查询条件
        else {
            return epmpendingMapper.selectEpmpendingCount(epmpending);
        }
    }

    @Slave
    @Override
    public long selectEpmpendingListTurnoverCount(EpmpendingTurn epmpendingTurn) {
        return epmpendingMapper.selectEpmpendingListTurnoverCount(epmpendingTurn);
    }
    /**
     * 查询任务池派单列表
     *
     * @param epmpending 任务池派单
     * @return 任务池派单
     */
    @Slave
    @Override
    public List<Epmpending> selectEpmpendingList(Epmpending epmpending)
    {
        // 如果没有查询条件，默认用bill_flag!=9
        if (EmptyUtil.isEmpty(epmpending.getDocumentLevel())
                && EmptyUtil.isEmpty(epmpending.getDocumentNumber())
                && EmptyUtil.isEmpty(epmpending.getBillFlag())
                && EmptyUtil.isEmpty(epmpending.getDocumentType())
                && EmptyUtil.isEmpty(epmpending.getBusinessType())
                && EmptyUtil.isEmpty(epmpending.getProcessType())
                && EmptyUtil.isEmpty(epmpending.getApplicant())
                && CollUtil.isEmpty(epmpending.getTaskDateRange())
        ){
            return epmpendingMapper.selectEpmpendingListNoQuery();
        }
        // 有查询条件
        else {
            return epmpendingMapper.selectEpmpendingList(epmpending);
        }
    }

    /**
     * 查询任务池派单列表
     *
     * @param epmpending 任务池派单（去重）
     * @return 任务池派单
     */
    @Slave
    @Override
    public List<Epmpending> selectEpmpendingListTurnover(Epmpending epmpending)
    {
            return epmpendingMapper.selectEpmpendingListTurnover(epmpending);
    }

    @Slave
    public List<EpmpendingTurn> selectEpmpendingListTurn(EpmpendingTurn epmpendingTurn)
    {
        return epmpendingMapper.selectEpmpendingListTurn(epmpendingTurn);
    }


    /**
     * 新增任务池派单
     *
     * @param epmpending 任务池派单
     * @return 结果
     */
    @Override
    public boolean insertEpmpending(Epmpending epmpending)
    {
        return super.saveOrUpdate(epmpending);
    }

    /**
     * 修改任务池派单
     *
     * @param epmpending 任务池派单
     * @return 结果
     */
    @Override
    public boolean updateEpmpending(Epmpending epmpending)
    {
        return super.saveOrUpdate(epmpending);
    }

    /**
     * 批量删除任务池派单
     *
     * @param ids 需要删除的任务池派单主键
     * @return 结果
     */
    @Override
    public boolean deleteEpmpendingByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除任务池派单信息
     *
     * @param id 任务池派单主键
     * @return 结果
     */
    @Override
    public boolean deleteEpmpendingById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入任务池派单数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importEpmpending(List<Epmpending> dataList, boolean updateSupport, String operName)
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
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public Set<String> selectDistinctDocumentNumber() {
        QueryWrapper<Epmpending> wrapper = new QueryWrapper<>();
        wrapper.select("distinct document_number");
        List<Epmpending> epmpendings = epmpendingMapper.selectList(wrapper);
        HashSet<String> docNumSet = new HashSet<>();
        epmpendings.forEach(item -> {
            docNumSet.add(item.getDocumentNumber());
        });
        return docNumSet;
    }

    /**
     * 单据优先级的增加
     * @author kongjie
     */
    @Override
    public int documentLevelPlus(String documentNumber) {

        return epmpendingMapper.updateLevelByDocumentNumber(documentNumber);
    }

    @Override
    public Epmpending selectEpmpendingByDocumentNumber(String documentId) {
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getDocumentNumber,documentId);
        return epmpendingMapper.selectOne(wrapper);
    }

    @Override
    public int setBillFlagBatch(List<String> documentNumberList, int flag) {
        String documentNumberListStr = StringUtils.join(documentNumberList,',');
        return epmpendingMapper.setBillFlagBatch(documentNumberListStr,flag);
    }

    @Override
    public Boolean isDocumentExists(String documentNumber, Integer pushTimes) {
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getDocumentNumber,documentNumber)
                .eq(Epmpending::getPushTimes,pushTimes);
        List<Epmpending> existList = epmpendingMapper.selectList(wrapper);
        return !existList.isEmpty();
    }

    @Override
    public Boolean setResultCvm2(String documentId, Integer pushTimes, Boolean allPass) {
        String allPassStr = "";
        if (allPass){
            allPassStr = "通过";
        }else{
            allPassStr = "不通过";
        }
        LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber,documentId)
                .eq(Epmpending::getPushTimes, pushTimes)
                .set(Epmpending::getResultCvm2, allPassStr);

        return super.update(null, epmpendingLambdaUpdateWrapper);
    }

    /**
     * 调用提交存储过程+更新turnover（CVM2版本）
     * @param paramMap
     */
    @Transactional
    @Override
    public void doCommitProcedureV2(Map<String,Object> paramMap, List<DocumentAuditResultExpenselineCheckpoint> checkpointList, Epmpending epmpending, EpmpendingFlow epmpendingFlow) {
        try {
            // 调用存储过程
            epmpendingMapper.doCommitProcedure(paramMap);

            // 更新turnover表记录
            Boolean resultFlag = true;
            Set<String> backSet = new LinkedHashSet<>();
            Set<String> passSet = new LinkedHashSet<>();
            for (DocumentAuditResultExpenselineCheckpoint item : checkpointList) {
                // 有一笔驳回，即审核结果为驳回
                if (item.getIsPass() != null && item.getIsPass().equals(0L)) {
                    resultFlag = false;
                    // 退单意见
                    if (item.getBackComm() != null && StringUtils.isNotEmpty(item.getBackComm().trim())) {
                        backSet.add(item.getBackComm().trim());
                    }
                    // 业务规范意见
                    if (item.getBusStanComm() != null && StringUtils.isNotEmpty(item.getBusStanComm().trim())) {
                        backSet.add(item.getBusStanComm().trim());
                    }
                } else {
                    // 业务规范意见
                    if (item.getBusStanComm() != null && StringUtils.isNotEmpty(item.getBusStanComm().trim())) {
                        passSet.add(item.getBusStanComm().trim());
                    }
                }
            }
            String backStr = String.join(";", backSet);
            String passStr = String.join(";", passSet);
            String approveComment = backStr + ((StringUtils.isNotEmpty(backStr) && StringUtils.isNotEmpty(passStr))?";":"") + passStr;
            // 审核结果
            String approveResult = resultFlag ? "Y" : "N";
            // turnover表中插入"共享任务池"记录（完成，开始在领、派、转单中）
            String currentUsrCode = focUserService.getCurrentUsrCode();
            String currentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
            FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
            String currentUser=sysUser.getNickName();
            String currentUserName = StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
            // 岗位code
            String bussNodeDesc = epmpendingFlow.getCurrentNode();
            // bussNodeName
            String bussNodeName = "";
            String bussNodeId = "";
            switch (epmpending.getCurrentNodeId()){
                case "1":
                    bussNodeName = TurnoverConstants.NODE_FIRST_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_FIRST_COMMIT_ID;
                    break;
                case "2":
                    bussNodeName = TurnoverConstants.NODE_SECOND_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_SECOND_COMMIT_ID;
                    break;
                case "3":
                    bussNodeName = TurnoverConstants.NODE_BACK_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_BACK_COMMIT_ID;
                    break;

            }
            boolean isTurnoverUpdated = epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                    epmpending.getId(),
                    epmpending.getDocumentNumber(),     //documentNumber
                    epmpending.getPushTimes(),          //pushTimes
                    bussNodeName,       //bussNodeName
                    bussNodeDesc,       //bussNodeDesc
                    bussNodeId,         //bussNodeId
                    null,               //authorizer
                    null,               //operator
                    currentUsrCodeStr,                //userCode
                    currentUsrCodeStr,  //approver
                    currentUserName,//approverDesc
                    epmpendingFlow.getStartTime(),  //startTimeStr
                    null,               //taskDate
                    new Date(),         //approveTime
                    null,               //createBy
                    currentUsrCodeStr,  //updateBy
                    approveResult,      //approveResult
                    StringUtils.isEmpty(approveComment) ? StringUtils.EMPTY : approveComment,   //approveComment
                    true,               //isFoc
                    epmpending.getSource(), //sourceSystem
                    false   //isAllowedInsert
            );
            if (!isTurnoverUpdated){
                throw new RuntimeException(String.format("turnover状态[%s,%s]修改失败", epmpending.getDocumentNumber(), bussNodeName));
            }
        }catch (Exception e){
            //catch中手动回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new RuntimeException("调用提交存储过程出现异常,"+e.getMessage()+"，请联系管理员");
        }
    }

    /**
     * 调用提交存储过程+更新turnover（CVM1版本）
     * @param paramMap
     */
    @Transactional
//    @Override
    public void doCommitProcedureV1(Map<String,Object> paramMap, Epmpending epmpending, EpmpendingFlow epmpendingFlow, String approveResult, String approveComment) {
        try {
            // 调用存储过程
            epmpendingMapper.doCommitProcedure(paramMap);

            /*
             * 提交的审批结果插入到turnover表
             */
            // bussNodeName
            String bussNodeName = "";
            String bussNodeId = "";
            switch (epmpending.getCurrentNodeId()){
                case "1":
                    bussNodeName = TurnoverConstants.NODE_FIRST_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_FIRST_COMMIT_ID;
                    break;
                case "2":
                    bussNodeName = TurnoverConstants.NODE_SECOND_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_SECOND_COMMIT_ID;
                    break;
                case "3":
                    bussNodeName = TurnoverConstants.NODE_BACK_COMMIT;
                    bussNodeId = TurnoverConstants.NODE_BACK_COMMIT_ID;
                    break;

            }
            boolean isTurnoverUpdated = false;
            if (epmpendingFlow != null) {
                // turnover表中插入"共享任务池"记录（完成，开始在领、派、转单中）
                String currentUsrCode = focUserService.getCurrentUsrCode();
                String currentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                String currentUser=sysUser.getNickName();
                String currentUserName = StringUtils.isNotEmpty(currentUser) ? currentUser:TurnoverConstants.FOC_SYSTEM;
                // 岗位code
                String bussNodeDesc = epmpendingFlow.getCurrentNode();
                isTurnoverUpdated = epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                        epmpending.getId(),
                        epmpending.getDocumentNumber(),     //documentNumber
                        epmpending.getPushTimes(),          //pushTimes
                        bussNodeName,       //bussNodeName
                        bussNodeDesc,       //bussNodeDesc
                        bussNodeId,         //bussNodeId
                        null,               //authorizer
                        null,               //operator
                        currentUsrCodeStr,  //userCode
                        currentUsrCodeStr,  //approver
                        currentUserName,//approverDesc
                        epmpendingFlow.getStartTime(),  //startTimeStr
                        null,               //taskDate
                        new Date(),         //approveTime
                        null,               //createBy
                        currentUsrCodeStr,  //updateBy
                        approveResult,      //approveResult
                        StringUtils.isEmpty(approveComment) ? StringUtils.EMPTY : approveComment,   //approveComment
                        true,               //isFoc
                        epmpending.getSource(),    //sourceSystem
                        false   //isAllowedInsert
                );
            }
            if (!isTurnoverUpdated){
                throw new RuntimeException(String.format("turnover状态[%s,%s]修改失败", epmpending.getDocumentNumber(), bussNodeName));
            }
        }catch (Exception e){
            //catch中手动回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new RuntimeException("调用提交存储过程出现异常,"+e.getMessage()+"，请联系管理员");
        }
    }


    /**
     * 将epmpending、flow表中对应单据的bill_flag和owner_flag设为9
     * @author kongjie
     */
//    @Transactional
    @Override
    public void updateFlagPendingFlow(String documentNumber, Integer pushTimes, String number) {
        log.info("### 进入方法："+"updateFlagPendingFlow"+"["+documentNumber+","+pushTimes+"]");
        // 修改epmpending的双flag
            LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                    .eq(Epmpending::getPushTimes, pushTimes)
                    .set(Epmpending::getBillFlag, number)
                    .set(Epmpending::getOwnerFlag, number);
        super.update(epmpendingLambdaUpdateWrapper);

        // 修改flow
            LambdaUpdateWrapper<EpmpendingFlow> flowLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            flowLambdaUpdateWrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber)
                    .eq(EpmpendingFlow::getPushTimes, pushTimes)
                    .set(EpmpendingFlow::getBillFlag, number)
                    .set(EpmpendingFlow::getOwnerFlag, number);
        epmpendingFlowService.update(null, flowLambdaUpdateWrapper);
    }

    @Override
    public void handleTransDocument(Map<String,Object> paramMap) {
        epmpendingMapper.handleTransDocument(paramMap);
    }

    /**
     * @param param1 审核部
     * @param param2 差旅费用
     * @param param3 C03005-一审
     * @param param4 2 /pmore =>2 /tmore => 6
     * @param param5 t / p
     * @param param6 审核组
     * @return
     */
    @Override
    public List<Epmpending> getDAtas(String param1, String param2, String param3, String param4 ,String param5 ,String param6) {
        List<WorkDocumenMdata> list = null;
        if(param2.equals("0")){
            list =documenMdataService.lambdaQuery()
                    .eq(WorkDocumenMdata::getDocumentDept,param1)
                    .eq(WorkDocumenMdata::getIsDeleted, 0)
                    .eq(WorkDocumenMdata::getDocumentTeam, param6)
                    .list();
            if (CollUtil.isNotEmpty(list)){
                List<String> codes = list.stream().map(WorkDocumenMdata::getDocumentTypeCode).collect(Collectors.toList());
                List<Epmpending>lists;
                if(param5.equals("t")){
                    lists= epmpendingMapper.getDatastt(codes,param3,param4);
                }else {
                    lists = epmpendingMapper.getDataspt(codes,param3,param4);
                }
                return lists;
            }else{
                return ListUtil.empty();
            }
        }
        if(param2.equals("1")){
            if(param1.equals("公司合计")){
                // 获取当前登录人的 userCode
                String currentUsrCode = focUserService.getCurrentUsrCode();
                if (StringUtils.isNotEmpty(currentUsrCode)) {
                    // 用 userCode 去 GettasklistConfig 表中查询
                    LambdaQueryWrapper<GettasklistConfig> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(GettasklistConfig::getUserCode, currentUsrCode)
                            .eq(GettasklistConfig::getIsDeleted, 0);
                    List<GettasklistConfig> configList = gettasklistConfigService.list(wrapper);

                    if (CollUtil.isNotEmpty(configList)) {
                        GettasklistConfig config = configList.getFirst();

                        // 判断 role_id 是否为 100
                        if (config.getRoleId() != null && config.getRoleId().equals(100L)) {
                            // role_id 为 100，全量搜索全部部门
                            list = documenMdataService.lambdaQuery()
                                    .eq(WorkDocumenMdata::getIsDeleted, 0)
                                    .list();
                        } else {
                            // role_id 不为 100，使用 dept_name 字段进行 IN 查询
                            String deptName = config.getDeptName();
                            if (StringUtils.isNotEmpty(deptName)) {
                                // dept_name 格式可能是"销售应收部，运营管理部"这样的逗号分隔
                                List<String> deptNames = Arrays.asList(deptName.split("\\s*,\\s*"));
                                list = documenMdataService.lambdaQuery()
                                        .in(WorkDocumenMdata::getDocumentDept, deptNames)
                                        .eq(WorkDocumenMdata::getIsDeleted, 0)
                                        .list();
                            } else {
                                list = new ArrayList<>();
                            }
                        }
                    } else {
                        // 没有配置数据，使用当前登录人的部门作为搜索条件
                        FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                        if (sysUser != null && StringUtils.isNotEmpty(sysUser.getMyDept())) {
                            list = documenMdataService.lambdaQuery()
                                    .eq(WorkDocumenMdata::getDocumentDept, sysUser.getMyDept())
                                    .eq(WorkDocumenMdata::getIsDeleted, 0)
                                    .list();
                        } else {
                            list = new ArrayList<>();
                        }
                    }
                } else {
                    list = new ArrayList<>();
                }
            } else {
                list = documenMdataService.lambdaQuery().eq(WorkDocumenMdata::getDocumentDept,param1).eq(WorkDocumenMdata::getIsDeleted, 0).list();
            }
            if (CollUtil.isNotEmpty(list)){
                List<String> codes = list.stream().map(WorkDocumenMdata::getDocumentTypeCode).collect(Collectors.toList());
                List<Epmpending>lists;
                if(param5.equals("t")){
                    lists= epmpendingMapper.getDatasta(codes,param4);
                }else {
                    lists = epmpendingMapper.getDataspb(codes,param4);
                }
                return lists;
            }else{
                return ListUtil.empty();
            }
        }
        if(param2.equals("2")){
            list =documenMdataService.lambdaQuery().eq(WorkDocumenMdata::getDocumentDept,param1).eq(WorkDocumenMdata::getIsDeleted, 0).list();
            if (CollUtil.isNotEmpty(list)){
                List<String> codes = list.stream().map(WorkDocumenMdata::getDocumentTypeCode).collect(Collectors.toList());
                List<Epmpending>lists;
                if(param5.equals("t")){
                    lists= epmpendingMapper.getDatastn(codes,param3,param4);
                }else {
                    lists = epmpendingMapper.getDataspn(codes,param3,param4);
                }
                return lists;
            }else{
                return ListUtil.empty();
            }
        }
        list = documenMdataService.lambdaQuery().eq(WorkDocumenMdata::getDocumentTypeDesc, param2).eq(WorkDocumenMdata::getIsDeleted, 0).list();
        if (CollUtil.isNotEmpty(list)) {
            WorkDocumenMdata workDocumenMdata = list.get(0);
            String documentTypeCode = workDocumenMdata.getDocumentTypeCode();
            List<Epmpending> lists;
            if (param5.equals("t")) {
                lists = epmpendingMapper.getDatast(documentTypeCode, param3, param4, param5);
            } else {
                lists = epmpendingMapper.getDatasp(documentTypeCode, param3, param4, param5);
            }
            return lists;
        }else{
            return ListUtil.empty();
        }
    }

    public Map<String,List> getOriginFileByDocumentNumber(String documentNumber, Integer pushTimes){
        Map<String,List> resMap = new HashMap<>();
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getPushTimes, pushTimes)
                .last("limit 1");
        Epmpending epmpending = epmpendingMapper.selectOne(wrapper);
        String originContractUrlJson = epmpending.getOriginContractUrl();
        String originAttachmentUrlJson = epmpending.getOriginAttachmentUrl();
        String originImageUrlJson = epmpending.getOriginImageUrl();
        if (StringUtils.isNotEmpty(originAttachmentUrlJson)){
            resMap.put("originAttachmentUrl",JSON.parseArray(originAttachmentUrlJson));
        }
        if (StringUtils.isNotEmpty(originContractUrlJson)) {
            resMap.put("originContractUrl", JSON.parseArray(originContractUrlJson));
        }
        if (StringUtils.isNotEmpty(originImageUrlJson)) {
            resMap.put("originImageUrl", JSON.parseArray(originImageUrlJson));
        }
        return resMap;
    }

    /**
     * 查询待通知审核的单据（状态为0,1）
     * @author kongjie
     */
    @Slave
    public List<Epmpending> getAuditList(){
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<String> billFlagList = new ArrayList<>();
        billFlagList.add("0");
        billFlagList.add("1");
        epmpendingLambdaQueryWrapper.in(Epmpending::getBillFlag, billFlagList);
        return list(epmpendingLambdaQueryWrapper);
    }

    @Slave
    @Override
    public List<Epmpending> listByDocumentIds(List<String> documentIds) {
        // list为空时，不允许in查询，直接返回空List
        if(CollUtil.isNotEmpty(documentIds)) {
            LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
            epmpendingLambdaQueryWrapper.in(Epmpending::getId, documentIds);
            return super.list(epmpendingLambdaQueryWrapper);
        }
        else {
            return new ArrayList<>();
        }
    }

    @Slave
    @Override
    public List<Epmpending> getDocumentsByFlag(String billFlag) {
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        epmpendingLambdaQueryWrapper.eq(Epmpending::getBillFlag, billFlag);
        return super.list(epmpendingLambdaQueryWrapper);
    }

    @Override
    public List<Epmpending> getDocumentsByFlagList(List<String> billFlagList) {
        if (CollUtil.isNotEmpty(billFlagList)) {
            LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
            epmpendingLambdaQueryWrapper.in(Epmpending::getBillFlag, billFlagList);
            return super.list(epmpendingLambdaQueryWrapper);
        }else{
            return ListUtil.empty();
        }
    }

    @Override
    public List<Epmpending> getEpmpendingListByTimeRange(Date startDate, Date endDate) {
        LambdaQueryWrapper<Epmpending> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Epmpending::getBillFlag, "9")
                .ge(startDate!=null, BaseEntity::getCreateTime, startDate)
                .le(endDate!=null, BaseEntity::getCreateTime, endDate);
        return list(wrapper);
    }

    /**
     * 更新流出任务池时间
     */
    @Override
    public boolean updateApproveTime(String documentNumber, Integer pushTimes) {
        try {
            LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                    .eq(Epmpending::getPushTimes, pushTimes)
                    .set(Epmpending::getApproveTime, DateUtils.getNowDate());
            super.update(null, epmpendingLambdaUpdateWrapper);
            return true;
        }catch(Exception e){
            log.error("提交节点更新流出任务池时间出错");
            return false;
        }
    }

    /**
     * 目前此方法只检查单据状态
     */
    public void reUpdateFlagCommit(String documentNumber, Integer pushTimes){
        log.info(String.format("### 进入方法reUpdateFlagCommit[%s,%s]",documentNumber,pushTimes));
        Epmpending epmpending = getByDocumentNumber(documentNumber, pushTimes);
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
        log.info("Epmpending信息："+JSON.toJSONString(epmpending));
        log.info("EpmpendingFlow信息："+JSON.toJSONString(epmpendingFlow));
//        reUpdateFlagCommit(epmpending, epmpendingFlow);
    }

    /**
     * 当epmpending的双flag为9时，若flow表的双flag不是9，则强制把flow表的双flag更新为9
     * @param epmpending
     * @param epmpendingFlow
     */
    public void reUpdateFlagCommit(Epmpending epmpending, EpmpendingFlow epmpendingFlow){
        if (ObjectUtil.isNotNull(epmpending)) {
            // 最后节点，推送EPM之后，检查是否两边都是9
            if ("9".equals(epmpending.getBillFlag()) && "9".equals(epmpending.getOwnerFlag())) {
                log.info(String.format("pending表双flag已为9"));
                if (!"9".equals(epmpendingFlow.getBillFlag()) || !"9".equals(epmpendingFlow.getOwnerFlag())){
                    log.info(String.format("flow表双flag不为9"));
                    epmpendingFlow.setFocErrorMsg(String.format("状态异常:billFlag异常(为%s,不为9),系统已自动修复为9",epmpendingFlow.getBillFlag()));
                    epmpendingFlow.setBillFlag("9");
                    epmpendingFlow.setOwnerFlag("9");
                    boolean b = epmpendingFlowService.updateById(epmpendingFlow);
                    if (!b){
                        log.error("### reUpdateFlagCommit: updateById(epmpendingFlow)：更新失败");
                    }
                }else {
                    log.info(String.format("flow表双flag已为9"));
                }
            }else{
                log.info(String.format("pending表双flag不为9"));
            }
            // 最后节点，不推送EPM
            if ("3".equals(epmpending.getBillFlag())){
                log.info(String.format("pending表flag已为3"));
                if (!"3".equals(epmpendingFlow.getBillFlag())){
                    log.info(String.format("flow表flag不为3"));
                    epmpendingFlow.setFocErrorMsg(String.format("状态异常:billFlag异常(为%s,不为3),系统已自动修复为3",epmpendingFlow.getBillFlag()));
                    epmpendingFlow.setBillFlag("3");
                    boolean b = epmpendingFlowService.updateById(epmpendingFlow);
                    if (!b){
                        log.error("### reUpdateFlagCommit: updateById(epmpendingFlow)：更新失败");
                    }
                }else{
                    log.info(String.format("flow表flag已为3"));
                }
            }else{
                log.info(String.format("pending表flag不为3"));
            }
        }
    }

    /**
     * 查询(epmpending为9，但是flow不为9)/(epmpending为3，但是flow不为3)的单子
     */
    @Slave
    public List<Epmpending> getUnSyncDocuments(){
        return epmpendingMapper.getUnSyncDocuments();
    }


    @Override
    public Epmpending getByDocumentNumberFlaw(String documentNumber){
        LambdaQueryWrapper<Epmpending> epmpendingWrapper = new LambdaQueryWrapper<>();
        epmpendingWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getIsDeleted,0)
                .orderByAsc(Epmpending::getPushTimes)
                .last("LIMIT 1");
        return baseMapper.selectOne(epmpendingWrapper);
    }

    /**
     * 根据ID列表获取 document_number 和 push_times
     *
     * @param ids ID列表
     * @return 符合条件的记录列表
     */
    @Slave
    @Override
    public List<Map<String, Object>> getDocumentPushTimesByIds(List<String> ids) {
        return baseMapper.getDocumentPushTimesByIds(ids);
    }

    /**
     * 调用存储过程getDocument_XC_create
     *
     * @param documentNumber 单据号
     * @param pushTimes 推送轮次
     */
    @Override
    public void callGetDocumentXCCreate(String documentNumber, Integer pushTimes) {
        baseMapper.callGetDocumentXCCreate(documentNumber, pushTimes,"","","");
    }

    @Override
    public int[] generateFlawBySelectedIds(List<String> ids) {
        List<Map<String, Object>> records = getDocumentPushTimesByIds(ids);
        if (CollUtil.isEmpty(records)) {
            return new int[] {0, 0};
        }
        int success = 0;
        for (Map<String, Object> record : records) {
            String documentNumber = (String) record.get("document_number");
            Integer pushTimes = toIntPushTimes(record.get("push_times"));
            try {
                callGetDocumentXCCreate(documentNumber, pushTimes);
                success++;
                log.info("成功处理单据: {}, 轮次: {}", documentNumber, pushTimes);
            } catch (Exception e) {
                log.error("处理单据失败: {}, 轮次: {}", documentNumber, pushTimes, e);
            }
        }
        return new int[] {records.size(), success};
    }

    @Override
    public int[] generateFlawByApproveTimeRangeRepair(Date startTime, Date endTime) {
        List<Map<String, Object>> records = baseMapper.getDocumentPushTimesForFlawRepairByTimeRange(
                startTime, endTime);
        if (CollUtil.isEmpty(records)) {
            return new int[] {0, 0};
        }
        int success = 0;
        for (Map<String, Object> record : records) {
            String documentNumber = (String) record.get("document_number");
            Integer pushTimes = toIntPushTimes(record.get("push_times"));
            try {
                baseMapper.callGetDocumentXCCreateRepair(documentNumber, pushTimes);
                success++;
                log.info("瑕疵Repair成功: {}, 轮次: {}", documentNumber, pushTimes);
            } catch (Exception e) {
                log.error("瑕疵Repair失败: {}, 轮次: {}", documentNumber, pushTimes, e);
            }
        }
        return new int[] {records.size(), success};
    }

    private static Integer toIntPushTimes(Object pushTimesObj) {
        if (pushTimesObj == null) {
            return null;
        }
        if (pushTimesObj instanceof Number) {
            return ((Number) pushTimesObj).intValue();
        }
        return Integer.parseInt(pushTimesObj.toString());
    }

    public String getName(String documentNumber) {
        String Name ="";
        if (StringUtils.isNotEmpty(documentNumber)) {
            LambdaQueryWrapper<Epmpending> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                    .eq(Epmpending::getIsDeleted, 0)
                    .last("LIMIT 1");
            Epmpending epmpending =getOne(queryWrapper);
            Name =epmpending.getApplicantDesc();
        }
       return Name;
    }


    /**
     * 查询单据开票状态。
     * issuedStatusSummary：去重后的 issuedStatus 拼接（如 0 / 2 / 0,2），与原先 msg 语义一致；
     * bizOrderNos：issuedStatus 不为 2 的行的 bizOrderNo 列表（供作废接口使用）。
     */
    public Map<String, Object> getOrderInfoByDocNo(String documentNumber) {
        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "SDIS2");
        header.put(MuleHeaderContants.SERVICE_NAME, "QueryBatchMasterOrders");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        header.put("Content-Type", "application/json;charset=UTF-8");
        String transId = header.get(MuleHeaderContants.TRANS_ID);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("issuedStatusSummary", "");
        out.put("bizOrderNos", new ArrayList<String>());

        try {
            // 构建请求参数
            Map<Object, Object> paramMap = new LinkedHashMap<>();
            Map<String, Object> page = new LinkedHashMap<>();
            page.put("pageNo", 1);
            page.put("pageSize", 100);
            paramMap.put("page", page);

            List<Map<String, Object>> conditions = new ArrayList<>();
            // 根据单据号查询
            Map<String, Object> condition1 = new LinkedHashMap<>();
            condition1.put("field", "ext25");
            condition1.put("value", documentNumber);
            condition1.put("conditionOP", "eq");
            conditions.add(condition1);

            Map<String, Object> accountTypeCond = new LinkedHashMap<>();
            accountTypeCond.put("conditionOP", "eq");
            accountTypeCond.put("field", "accountType");
            accountTypeCond.put("value", "AR");
            conditions.add(accountTypeCond);

            Map<String, Object> queryLikePageCond = new LinkedHashMap<>();
            queryLikePageCond.put("conditionOP", "eq");
            queryLikePageCond.put("field", "queryLikePage");
            queryLikePageCond.put("value", "true");
            conditions.add(queryLikePageCond);

            paramMap.put("conditions", conditions);
            paramMap.put("sorts", new ArrayList<>());
            paramMap.put("serialNo", documentNumber);
            // 调用接口
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(
                    batchMasterOrdersUrl,
                    requestJson, header, "批量主单据查询", InterfaceType.YL_PYT_SEARCH
            );

            // 解析返回
            JSONObject respJson = JSONUtil.parseObj(respEntity);

            if (respJson.getInt("code") == 1) {
                JSONObject result = respJson.getJSONObject("result");
                JSONArray dataList = result.getJSONArray("data");

                Set<String> statusSet = new LinkedHashSet<>();
                LinkedHashSet<String> cancelBizOrderNos = new LinkedHashSet<>();

                if (dataList != null && !dataList.isEmpty()) {
                    for (int i = 0; i < dataList.size(); i++) {
                        JSONObject data = dataList.getJSONObject(i);
                        String issuedStatus = data.getStr("issuedStatus");
                        if (StringUtils.isNotEmpty(issuedStatus)) {
                            statusSet.add(issuedStatus);
                        }
                        if (!"2".equals(issuedStatus)) {
                            String bizOrderNo = data.getStr("bizOrderNo");
                            if (StringUtils.isNotEmpty(bizOrderNo)) {
                                cancelBizOrderNos.add(bizOrderNo);
                            }
                        }
                    }
                }

                out.put("issuedStatusSummary", String.join(",", statusSet));
                out.put("bizOrderNos", new ArrayList<>(cancelBizOrderNos));
                return out;
            }

            return out;

        } catch (Exception e) {
            log.error("批量主单据查询异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("查询单据信息异常，transId:" + transId);
        }
    }

    /**
     * 票易通 查询单据信息
     */

    public String getBatchMasterOrderByBatchNo(String salesbillNoBatch, String documentNumber) {
        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "SDIS2");
        header.put(MuleHeaderContants.SERVICE_NAME, "QueryBatchMasterOrders");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        header.put("Content-Type", "application/json;charset=UTF-8");
        String transId = header.get(MuleHeaderContants.TRANS_ID);

        try {
            // 构建请求参数
            Map<Object, Object> paramMap = new LinkedHashMap<>();
            Map<String, Object> page = new LinkedHashMap<>();
            page.put("pageNo", 1);
            page.put("pageSize", 10);
            paramMap.put("page", page);



            List<Map<String, Object>> conditions = new ArrayList<>();
            Map<String, Object> condition1 = new LinkedHashMap<>();
            condition1.put("field", "bizOrderNo");
            condition1.put("conditionOp", "in");

            // ===================== 核心改造：逗号分割字符串 → 数组 =====================
            String[] bizOrderNos = salesbillNoBatch.split(",");
            condition1.put("values", bizOrderNos);
            conditions.add(condition1);
            paramMap.put("conditions", conditions);
            paramMap.put("sorts", new ArrayList<>());
            // ESB body 中增加 serialNo（对应前端传入的 documentNumber）
            paramMap.put("serialNo", documentNumber);
            // 调用接口
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(
                    batchMasterOrdersUrl,
                    requestJson, header, "批量主单据查询", InterfaceType.YL_PYT_SEARCH
            );

            // 解析返回
            JSONObject respJson = JSONUtil.parseObj(respEntity);

            if (respJson.getInt("code") == 1) {
                JSONObject result = respJson.getJSONObject("result");
                JSONArray dataList = result.getJSONArray("data");

                Set<String> statusSet = new HashSet<>();

                if (dataList != null && !dataList.isEmpty()) {
                    for (int i = 0; i < dataList.size(); i++) {
                        JSONObject data = dataList.getJSONObject(i);
                        String issuedStatus = data.getStr("issuedStatus");
                        statusSet.add(issuedStatus);
                    }
                }

                return String.join(",", statusSet);
            }

            return "";

        } catch (Exception e) {
            log.error("批量主单据查询异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("查询单据信息异常，transId:" + transId);
        }
    }


    /**
     * 票易通 SSO 单点登录获取 accessToken
     */
    // 直连 票易通 SSO 获取 token
    public Map<String, String> getSsoToken(String userLoginName) {
        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "SDIS2");
        header.put(MuleHeaderContants.SERVICE_NAME, "accessToken");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        String transId = header.get(MuleHeaderContants.TRANS_ID);

        try {
            Map<String, Object> paramMap = new LinkedHashMap<>();
            paramMap.put("appId", pytAppId);
            paramMap.put("appSecret", pytAppSecret);
            paramMap.put("tenantCode", "wilmar");
            paramMap.put("userLoginName", userLoginName);
            paramMap.put("serialNo", uuid);

            // 调用 httpMuleService
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respJson = httpMuleService.doPost(
                            accessTokenUrl,
                    requestJson, header, "获取SSO Token", InterfaceType.GET_INVOICE_TOKEN
            );

            Map<String, Object> respMap = JSONUtil.toBean(respJson, Map.class);

            // 成功
            if ("1".equals(respMap.get("code"))) {
                Map<String, Object> result = (Map<String, Object>) respMap.get("result");
                String accessToken = String.valueOf(result.get("accessToken"));

                Map<String, String> res = new LinkedHashMap<>();
                res.put("accessToken", accessToken);
                return res;
            }

            log.error("票易通SSO失败，trans_id:{}, 返回：{}", transId, respJson);
            return new LinkedHashMap<>();

        } catch (Exception e) {
            log.error("票易通SSO异常，trans_id:{}", transId, e);
            throw new ServiceException("调用票易通SSO接口失败");
        }
    }

    /**
     * 票易通 SaaS 跳转完整 URL（含 token）。billType=customerBizOrderCategory，ext25=documentNumber。
     * seller-preinvoice：cu_flag 后仅拼接编码后的 billType；ext25、token 放在 hash。
     * SELLERBILLMANAGEMENT：query 上 billType + ext25 + token。
     * mode：sellerBill=销货清单管理；preinvoice=预制发票（AR15+E）
     */
    public String buildPiaoyitongJumpUrl(String documentNumber, Integer pushTimes, String userLoginName, String mode) {
        Epmpending ep = getByDocumentNumber(documentNumber, pushTimes);
        if (ep == null) {
            throw new ServiceException("单据不存在");
        }
        Map<String, String> tokenMap = getSsoToken(userLoginName);
        String token = tokenMap != null ? tokenMap.get("accessToken") : null;
        if (StringUtils.isEmpty(token)) {
            throw new ServiceException("获取票易通SSO token失败");
        }
        String billType = ep.getCustomerBizOrderCategory();
        String ext25 = ep.getDocumentNumber();
        if (StringUtils.isEmpty(billType) || StringUtils.isEmpty(ext25)) {
            throw new ServiceException("票易通跳转参数不完整");
        }
        String encodedBillType = URLEncoder.encode(billType, StandardCharsets.UTF_8);
        String encodedExt25 = URLEncoder.encode(ext25, StandardCharsets.UTF_8);
        boolean preinvoice = "preinvoice".equalsIgnoreCase(mode);
        String mCode = preinvoice ? "seller-preinvoice" : "SELLERBILLMANAGEMENT";
        if (preinvoice) {
            // 1. 先拼接：billType + #
            String billTypeWithHash = billType + "#";

            // 2. 整体做 URL 编码（包含 #）
            String encodedBillTypeWithHash = URLEncoder.encode(billTypeWithHash, StandardCharsets.UTF_8);

            // 3. 拼接最终 URL
            return  pytSaasBaseUrl
                    + "?m_code=" + mCode
                    + "&sso=1"
                    + "&cu_flag=1"
                    + "&" + encodedBillTypeWithHash
                    + "ext25=" + encodedExt25
                    + "&token=" + token;
        }
        return pytSaasBaseUrl + "?m_code=" + mCode + "&sso=1&cu_flag=1&billType=" + encodedBillType
                + "&ext25=" + encodedExt25 + "&token=" + token;
    }

    /**
     * 业务单作废（YL21003）
     */
    public Map<String, String> bizOrderCancel(List<String> bizOrderNos, String documentNumber) {
        String uuid = IdUtil.fastUUID();
        Map<String, String> header = new LinkedHashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, "FOC");
        header.put(MuleHeaderContants.TARGET_SYS_ID, "SDIS2");
        header.put(MuleHeaderContants.SERVICE_NAME, "bizOrderCancel");
        header.put(MuleHeaderContants.TRANS_ID, uuid);
        header.put("Content-Type", "application/json;charset=UTF-8");
        String transId = header.get(MuleHeaderContants.TRANS_ID);

        try {
            // 构建请求参数
            Map<String, Object> paramMap = new LinkedHashMap<>();
            paramMap.put("bizOrderNos", bizOrderNos);
            // ESB body 中增加 serialNo（对应前端传入的 documentNumber）
            paramMap.put("serialNo", documentNumber);
            paramMap.put("accountType", "AR");
            paramMap.put("remark", "业务数据有误");

            // 调用接口
            String requestJson = JSONUtil.toJsonStr(paramMap);
            String respEntity = httpMuleService.doPost(
                    bizOrderCancelUrl,
                    requestJson, header, "业务单作废", InterfaceType.YL_PYT_CANCEL
            );

            JSONObject respJson = JSONUtil.parseObj(respEntity);
            String code = respJson.getStr("code");
            String message = respJson.getStr("message");
            String errMsg = "";
            JSONArray errors = respJson.getJSONArray("errors");
            if (errors != null && !errors.isEmpty()) {
                JSONObject errorObj = errors.getJSONObject(0);
                errMsg = errorObj.getStr("message");
            }

            // 组装返回
            Map<String, String> res = new HashMap<>();
            res.put("code", code);
            res.put("message", message);
            res.put("errMsg", errMsg);
            return res;

        } catch (Exception e) {
            log.error("业务单作废异常，trans_id:{}, e: ", transId, e);
            throw new ServiceException("业务单作废异常：" + e.getMessage());
        }
    }


}
