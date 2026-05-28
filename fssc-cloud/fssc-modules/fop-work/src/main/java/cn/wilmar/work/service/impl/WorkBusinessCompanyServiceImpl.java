package cn.wilmar.work.service.impl;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import cn.wilmar.work.domain.*;
import cn.wilmar.work.mapper.EpmpendingMapper;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.user.FocUserService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkBusinessCompanyMapper;
import cn.wilmar.work.service.IWorkBusinessCompanyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import javax.annotation.Resource;

/**
 * 上线企业Service业务层处理
 *
 * @author shijunyi
 * @date 2026-01-16
 */
@Service
public class WorkBusinessCompanyServiceImpl extends ServiceImpl<WorkBusinessCompanyMapper, WorkBusinessCompany> implements IWorkBusinessCompanyService
{
    @Autowired
    private WorkBusinessCompanyMapper workBusinessCompanyMapper;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;
    @Resource
    private RemoteFopSystemService remoteFopUserService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    @Value("${epm.url.companyUrl}")
    private String companyUrl;

    private static final Logger log = LoggerFactory.getLogger(WorkBusinessCompanyServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 上线企业主键
     * @return 上线企业
     */
    @Slave
    @Override
    public WorkBusinessCompany selectWorkBusinessCompanyById(String id) {
        LambdaQueryWrapper<WorkBusinessCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkBusinessCompany::getId, id)
            .orderByDesc(WorkBusinessCompany::getCreateTime)
            .last("limit 1");
        WorkBusinessCompany workBusinessCompany =workBusinessCompanyMapper.selectOne(wrapper);
        if(workBusinessCompany !=null){
            List<CompanyInfo> companyInfos = workBusinessCompanyMapper.getComInfos(workBusinessCompany.getBusinessId());
            workBusinessCompany.setInfos(companyInfos);
        }
        if(workBusinessCompany !=null){
            List<FocCompanyInfo> focCompanyInfos = workBusinessCompanyMapper.getInfos(workBusinessCompany.getBusinessId());
            workBusinessCompany.setFocInfos(focCompanyInfos);
        }
        return workBusinessCompany;
    }

    /**
     * 查询列表
     *
     * @param workBusinessCompany 上线企业
     * @return 上线企业
     */
    @Slave
    @Override
    public List<WorkBusinessCompany> selectWorkBusinessCompanyList(WorkBusinessCompany workBusinessCompany) {
        return workBusinessCompanyMapper.selectWorkBusinessCompanyList(workBusinessCompany);
    }

    /**
     * 新增
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    @Override
    public boolean insertWorkBusinessCompany(WorkBusinessCompany workBusinessCompany) {
        workBusinessCompany.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workBusinessCompany);
    }

    private static final Map<String, String> REASON_TYPE_MAP;

    // 静态代码块初始化字典（仅加载一次）
    static {
        Map<String, String> map = new HashMap<>();
        map.put("APPEAL_CONFIRM_TYPE_01", "上线公司错误");
        map.put("APPEAL_CONFIRM_TYPE_02", "共享瑕疵");
        map.put("APPEAL_CONFIRM_TYPE_03", "系统问题");
        map.put("APPEAL_CONFIRM_TYPE_04", "客服指导有误");
        map.put("APPEAL_CONFIRM_TYPE_05", "标准/执行时间差");
        map.put("APPEAL_CONFIRM_TYPE_06", "优化标准");
        map.put("APPEAL_CONFIRM_TYPE_07", "特殊业务/一单议");
        map.put("APPEAL_CONFIRM_TYPE_08", "其他");
        // 封装为不可变Map，防止后续被修改
        REASON_TYPE_MAP = Collections.unmodifiableMap(map);
    }

    /**
     * 暂存
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    @Override
    public boolean updateWorkBusinessCompany(WorkBusinessCompany workBusinessCompany)
    {
        String reasonType = workBusinessCompany.getReasonType();
        if (StringUtils.isNotBlank(reasonType) && REASON_TYPE_MAP.containsKey(reasonType)) {
            workBusinessCompany.setReasonTypeTxt(REASON_TYPE_MAP.get(reasonType));
        } else {
            workBusinessCompany.setReasonTypeTxt("未知原因");
        }
        workBusinessCompany.setUpdateTime(DateUtils.getNowDate());
        List<FocCompanyInfo> focCompanyInfos = workBusinessCompany.getFocInfos();
        for (FocCompanyInfo focCompanyInfo : focCompanyInfos) {
            focCompanyInfo.setDocumentNumber(workBusinessCompany.getBusinessId());
            String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
            FopSysUser sysUser = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
            focCompanyInfo.setOriginAttachmentCreateAt(DateUtils.getNowDate());
            focCompanyInfo.setOriginAttachmentCreateBy(sysUser.getUserCode());
            focCompanyInfo.setOriginAttachmentCreateByTxt(sysUser.getNickName());
            focCompanyInfo.setCreateBy(sysUser.getNickName());
            workBusinessCompanyMapper.addFile(focCompanyInfo);
        }
        return super.saveOrUpdate(workBusinessCompany);
    }

    /**
     * 直接提交
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWorkBusinessCompanyDic(WorkBusinessCompany workBusinessCompany) {
        // 1. 保存主表
        boolean saveMainTableSuccess = saveWorkBusinessCompanyMainTable(workBusinessCompany);
        if (!saveMainTableSuccess) {
            log.error("主表保存失败，单据号：{}", workBusinessCompany.getBusinessId());
            throw new ServiceException("主表保存失败，终止流程");
        }

        try {
            String xcNode = workBusinessCompany.getXcNodeName();
            if (StringUtils.isNotBlank(xcNode)) {
                // 拆分并去除空格，转换为列表便于遍历
                List<String> xcNodeList = Arrays.stream(xcNode.split(","))
                        .map(String::trim)
                        .toList();

                // 原有逻辑：包含4时发送邮件
                if (xcNodeList.contains("4")) {
                    remoteFopSystemService.sendEmail(workBusinessCompany.getBusinessId(),
                            workBusinessCompany.getApplicantTxt(), SecurityConstants.INNER);
                }

                // 新增逻辑：遍历xcNode列表，包含1/2/3时分别调用存储过程
                // 定义需要触发调用的节点集合
                Set<String> triggerNodes = new HashSet<>(Arrays.asList("1", "2", "3"));
                for (String node : xcNodeList) {
                    if (triggerNodes.contains(node)) {
                        callDocumentCommitSchemaProcedure(workBusinessCompany, node);
                    }
                }
            }

            List<FocCompanyInfo> allFocInfos = workBusinessCompanyMapper.getInfos(workBusinessCompany.getBusinessId());
            // 把完整附件列表 set 回去，传给 ESB
            workBusinessCompany.setFocInfos(allFocInfos);

            // 2. 调用ESB接口（抽离后的方法）
            callEsbApi(workBusinessCompany);

            // 3. 接口调用成功，更新标记
            updateFlag(workBusinessCompany.getBusinessId(), "9");
            log.info("ESB接口调用成功，单据号：{}，流程处理完成", workBusinessCompany.getBusinessId());


        } catch (Exception e) {
            // 统一异常处理：记录日志并抛出异常触发回滚
            String errorMsg = String.format("异常信息：%s",
                    e.getMessage());
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }

        // 所有流程成功，返回true
        return true;
    }

    /**
     * 调用存储过程 getDocument_XC_commit_schema_NW
     * @param workBusinessCompany 业务对象
     * @param node 当前匹配的节点值（1/2/3）
     */
    private void callDocumentCommitSchemaProcedure(WorkBusinessCompany workBusinessCompany, String node) {
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        FopSysUser sysUser = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        // 封装存储过程调用参数
        String appealBusinessId = workBusinessCompany.getAppealBusinessId();
        String nickName = sysUser != null ? sysUser.getNickName() : "未知用户";
        String pushTimes = String.valueOf(workBusinessCompany.getPushTimes());
        String addtion = workBusinessCompany.getAddtion();
        String reasonTypeTxt = workBusinessCompany.getReasonTypeTxt();
        String rejectSubTypeTxt = workBusinessCompany.getRejectSubTypeTxt();
        String approveComments = workBusinessCompany.getApproveComments();
        String businessId = workBusinessCompany.getBusinessId();
        try {
            // 1. 输出存储过程调用参数（核心）
            log.info("调用存储过程callDocumentXcCommitSchemaNw - 参数：{}", JSON.toJSONString(new Object[]{
                    "2", appealBusinessId, nickName, node, pushTimes, "0",
                    "", "", "", "共享瑕疵", addtion, reasonTypeTxt, rejectSubTypeTxt,
                    approveComments, businessId
            }));

            // 调用存储过程
            List<Map<String, Object>> resultList = workBusinessCompanyMapper.callDocumentXcCommitSchemaNw(
                    "2", appealBusinessId, nickName, node, pushTimes, "0",
                    "", "", "", "共享瑕疵", addtion, reasonTypeTxt, rejectSubTypeTxt,
                    approveComments, businessId
            );

            // 核心逻辑：判断返回结果——无返回值=成功，有返回值=失败
            if (CollectionUtils.isEmpty(resultList)) {
                log.info("存储过程调用成功，单据号：{}，触发节点：{}", workBusinessCompany.getAppealBusinessId(), node);
            } else {
                // 解析失败信息（根据存储过程返回的字段调整key）
                String errorMsg = "重复生成单据号";
                log.error("该业务单已存在相同瑕疵责任节点且流程未完成的瑕疵单据,单据号：{}",
                        workBusinessCompany.getAppealBusinessId());
                throw new ServiceException(errorMsg);
            }
        } catch (Exception e) {
            String errorMsg = String.format("该业务单已存在相同瑕疵责任节点且流程未完成的瑕疵单据，单据号：%s，触发节点：%s",
                    workBusinessCompany.getAppealBusinessId(), node);
            log.error(errorMsg, e);
            throw new ServiceException(errorMsg);
        }
    }

    /**
     * 抽离的独立方法：调用ESB接口（请求OA）
     */
    private void callEsbApi(WorkBusinessCompany workBusinessCompany) {

        // 构建请求头
        Map<String, String> header = new HashMap<>();
        header.put("SOURCE_SYS_ID", "FOC");

        // 组装请求体
        List<FocCompanyInfo> focCompanyInfos = workBusinessCompany.getFocInfos();
        String body = buildEsbRequestBody(workBusinessCompany, focCompanyInfos);

        // 调用ESB接口
        String resultStr = HttpMuleUtil.doPost(companyUrl, body, header);
        log.info("ESB url：{}", companyUrl);
        System.out.println("ESB url"+ companyUrl);
        log.info("ESB 返回内容：{}", resultStr);
        System.out.println("ESB 返回内容所有"+ resultStr);
        // 解析响应
        JSONObject resultJson = JSONObject.parseObject(resultStr);
        Integer code = resultJson.getInteger("code");
        String msg = resultJson.getString("msg");

        // 处理响应结果：code=0代表成功
        if (code == null || !code.equals(0)) {
            String errorMsg = String.format("ESB接口调用失败，单据号：%s，响应码：%s，错误信息：%s",
                    workBusinessCompany.getBusinessId(), code, msg);
            throw new RuntimeException(errorMsg);
        }
    }

    @Override
    public void updateFlag(String businessId, String number) {
       LambdaUpdateWrapper<WorkBusinessCompany> workBusinessCompanyLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
       workBusinessCompanyLambdaUpdateWrapper.eq(WorkBusinessCompany::getBusinessId, businessId)
               .eq(WorkBusinessCompany::getIsDeleted,0)
               .set(WorkBusinessCompany::getBillFlag, number);
        super.update(workBusinessCompanyLambdaUpdateWrapper);
    }

    /**
     * 独立方法：保存主表及附件信息
     * @param workBusinessCompany 业务单据对象
     * @return 保存结果（true=成功，false=失败）
     */
    private boolean saveWorkBusinessCompanyMainTable(WorkBusinessCompany workBusinessCompany) {
        try {
            // 1. 赋值reasonTypeTxt
            String reasonType = workBusinessCompany.getReasonType();
            if (StringUtils.isNotBlank(reasonType) && REASON_TYPE_MAP.containsKey(reasonType)) {
                workBusinessCompany.setReasonTypeTxt(REASON_TYPE_MAP.get(reasonType));
            } else {
                workBusinessCompany.setReasonTypeTxt("未知原因");
            }
            workBusinessCompany.setUpdateTime(DateUtils.getNowDate());

            // 2. 处理附件信息
            List<FocCompanyInfo> focCompanyInfos = workBusinessCompany.getFocInfos();
            if (focCompanyInfos != null && !focCompanyInfos.isEmpty()) {
                String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
                FopSysUser sysUser = remoteFopSystemService.getUserByUsername(userName, SecurityConstants.INNER).getData();
                for (FocCompanyInfo focCompanyInfo : focCompanyInfos) {
                    focCompanyInfo.setDocumentNumber(workBusinessCompany.getBusinessId());
                    focCompanyInfo.setOriginAttachmentCreateAt(DateUtils.getNowDate());
                    focCompanyInfo.setOriginAttachmentCreateBy(sysUser.getUserCode());
                    focCompanyInfo.setOriginAttachmentCreateByTxt(sysUser.getNickName());
                    focCompanyInfo.setCreateBy(sysUser.getNickName());
                    workBusinessCompanyMapper.addFile(focCompanyInfo);
                }
            }
            // 3. 保存主表
            return super.saveOrUpdate(workBusinessCompany);
        } catch (Exception e) {
            log.error("保存主表失败，单据号：{}，异常信息：", workBusinessCompany.getBusinessId(), e);
            return false;
        }
    }

    /**
     * 独立方法：组装ESB接口请求体
     */
    private String buildEsbRequestBody(WorkBusinessCompany workBusinessCompany, List<FocCompanyInfo> focCompanyInfos) {
        String userCode = focUserService.getCurrentUsrCode();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String currentTime = LocalDateTime.now().format(formatter);
        String auditSupRs = workBusinessCompany.getIsAppeal();
        String auditSupRsTxt = "APPEAL_CONFIRM_01".equals(auditSupRs) ? "同意" :
                "APPEAL_CONFIRM_02".equals(auditSupRs) ? "不同意" : "";

        // 抽离后的方法调用
        String approverDescStr = getApproverDescStr(workBusinessCompany);
        Map<String, Object> requestBodyMap = new LinkedHashMap<>();
        // 基础字段
        requestBodyMap.put("sourceSystem", "FOC");
        requestBodyMap.put("businessId", nullToEmptyString(workBusinessCompany.getBusinessId()));
        requestBodyMap.put("approvers", nullToEmptyString(userCode));
        requestBodyMap.put("taskInstanceId", nullToEmptyString(workBusinessCompany.getTaskInstanceId()));
        requestBodyMap.put("approveAt",currentTime);
        requestBodyMap.put("approveStatus", "1");
        requestBodyMap.put("auditSupRs", nullToEmptyString(auditSupRs));
        requestBodyMap.put("auditSupRsTxt", nullToEmptyString(auditSupRsTxt));
        requestBodyMap.put("auditSupRsType", nullToEmptyString(workBusinessCompany.getReasonType()));
        requestBodyMap.put("auditSupRsTypeTxt", nullToEmptyString(workBusinessCompany.getReasonTypeTxt()));
        requestBodyMap.put("comments", nullToEmptyString(workBusinessCompany.getAddtion()));
        requestBodyMap.put("defectPersonsTxt", nullToEmptyString(approverDescStr));

        // 附件信息
        List<Map<String, Object>> attachInfoList = new ArrayList<>();
        if (focCompanyInfos != null && !focCompanyInfos.isEmpty()) {
            for (FocCompanyInfo info : focCompanyInfos) {
                Map<String, Object> attachInfo = new LinkedHashMap<>();
                attachInfo.put("fileName", info.getOriginAttachmentName());
                attachInfo.put("filePath", info.getOriginAttachmentKey());
                attachInfo.put("fileSize", "0");
                attachInfo.put("createAt", info.getOriginAttachmentCreateAt());
                attachInfo.put("createBy", info.getOriginAttachmentCreateBy());
                attachInfoList.add(attachInfo);
            }
        }
        requestBodyMap.put("attachments", attachInfoList);

        return JSON.toJSONString(requestBodyMap, JSONWriter.Feature.WriteMapNullValue);
    }

    /**
     * 工具方法：将 null 值转换为空字符串，非 null 值保持原样
     * @param value 原始值
     * @return 处理后的值（null -> ""，非 null -> 原值）
     */
    private static Object nullToEmptyString(Object value) {
        return value == null ? "" : value;
    }
    /**
     * 抽离的独立方法：获取拼接后的 approverDesc 字符串
     */
    private String getApproverDescStr(WorkBusinessCompany workBusinessCompany) {
        String xcNode = workBusinessCompany.getXcNodeName();
        Integer pushTimes = workBusinessCompany.getPushTimes();
        String documentNumber = workBusinessCompany.getAppealBusinessId();

        if (pushTimes == null) {
            pushTimes = -1;
        }

        // 🔥 关键新增逻辑：pushTimes 轮次减 1（排除默认值 -1 的情况）
        Integer queryPushTimes = pushTimes;
        if (pushTimes != -1) {
            queryPushTimes = pushTimes - 1;
        }

        // xcNode 为空 → 直接返回 null
        if (StringUtils.isBlank(xcNode)) {
            return null;
        }

        List<String> nodeList = Arrays.stream(xcNode.split(","))
                .map(String::trim)
                .filter(node -> !"4".equals(node))
                .collect(Collectors.toList());

        // 过滤后没有节点 → 返回 null
        if (nodeList.isEmpty()) {
            return null;
        }

        StringBuilder approverDescBuilder = new StringBuilder();

        // 遍历查询
        for (String node : nodeList) {
            LambdaQueryWrapper<EpmpendingTurnover> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EpmpendingTurnover::getDocumentNumber, documentNumber);
            // 🔥 关键修改：使用减1后的 queryPushTimes 作为查询条件
            wrapper.eq(EpmpendingTurnover::getPushTimes, queryPushTimes);
            wrapper.eq(EpmpendingTurnover::getBussNodeId, node);

            EpmpendingTurnover turnover = epmpendingTurnoverService.getOne(wrapper);
            if (turnover != null && StringUtils.isNotBlank(turnover.getApproverDesc())) {
                if (approverDescBuilder.length() > 0) {
                    approverDescBuilder.append(",");
                }
                approverDescBuilder.append(turnover.getApproverDesc());
            }
        }

        // 最终判断：如果拼接结果为空，返回 null；否则返回拼接字符串
        String result = approverDescBuilder.toString();
        return StringUtils.isBlank(result) ? null : result;
    }


    /**
     * 批量删除
     *
     * @param ids 需要删除的上线企业主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBusinessCompanyByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 上线企业主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkBusinessCompanyById(String id)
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
    public String importWorkBusinessCompany(List<WorkBusinessCompany> dataList, boolean updateSupport, String operName)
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

    @Override
    public boolean isDocumentExists(String documentNumber) {
        LambdaQueryWrapper<WorkBusinessCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkBusinessCompany::getBusinessId,documentNumber)
                .eq(WorkBusinessCompany::getIsDeleted,0);
        List<WorkBusinessCompany> existList = workBusinessCompanyMapper.selectList(wrapper);
        return !existList.isEmpty();
    }

    /**
     * 计算本月申诉审批通过率
     * @return 整数百分比字符串（如85表示85%，无数据返回0）
     */
    @Override
    public String calcMonthlyPassRate() {
        String userName= SecurityUtils.getUsername();
        FopSysUser user=new FopSysUser();
        if (userName!=null){
            user=remoteFopUserService.getUserByUsername(userName, SecurityConstants.INNER).getData();
        }
        String userCode = user.getUserCode();
        System.out.println("1111"+userCode);
        LambdaQueryWrapper<WorkBusinessCompany> wrapper = new LambdaQueryWrapper<>();

        // 1. 构建本月时间范围：当月1号00:00:00 至 下月1号00:00:00（左闭右开，精准过滤本月数据）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = YearMonth.now().atDay(1).atStartOfDay();
        LocalDateTime monthEnd = YearMonth.now().plusMonths(1).atDay(1).atStartOfDay();
        // 转换为Date类型，适配实体类createAt(Date)字段
        Date startDate = Date.from(monthStart.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(monthEnd.atZone(ZoneId.systemDefault()).toInstant());

        // 2. 过滤条件：createAt在本月内（核心：使用createAt字段过滤）
        wrapper.ge(WorkBusinessCompany::getCreateAt, startDate)
                .lt(WorkBusinessCompany::getCreateAt, endDate)
                .eq(WorkBusinessCompany::getIsDeleted,0)
                .eq(WorkBusinessCompany::getApprovers,userCode);

        // 3. 统计本月总数据量（createAt为本月的所有数据）
        long totalCount = this.count(wrapper);
        // 无本月数据时，直接返回"0"（避免除0异常）
        if (totalCount == 0) {
            return "0";
        }

        // 4. 统计本月通过数据量：叠加isAppeal=APPEAL_CONFIRM_01条件（同意=通过）
        wrapper.eq(WorkBusinessCompany::getIsAppeal, "APPEAL_CONFIRM_01").
        eq(WorkBusinessCompany::getBillFlag,"9");
        long passCount = this.count(wrapper);

        // 5. 计算通过率（通过数/总数*100），直接取整（自动舍弃小数，如85.9→85，85.1→85）
        int passRate = (int) ((double) passCount / totalCount * 100);

        // 6. 返回整数形式的字符串（如85、100、0）
        return String.valueOf(passRate);
    }

    @Override
    public void delFile(String id) {
        workBusinessCompanyMapper.delFile(id);
    }


    @Override
    public List<Integer> getFlawPushTimesByDocumentNumber(String documentNumber) {
        // 查询 Epmpending 表中符合条件的数据项列表（isDeleted = 0）
        List<Epmpending> list = epmpendingMapper.selectList(
                new LambdaQueryWrapper<Epmpending>()
                        .eq(Epmpending::getDocumentNumber, documentNumber)
                        .eq(Epmpending::getIsDeleted, 0)
        );

        // 提取不重复的 pushTimes 并转换为整数
        Set<Integer> uniquePushTimes = list.stream()
                .map(Epmpending::getFlawPushTimes)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 返回排序后的结果
        return uniquePushTimes.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * 获取瑕疵责任节点下拉选项
     *
     * @param flawPushTimes 瑕疵推送轮次
     * @param documentNumber 单据号
     * @return List<Map<String, Object>> 节点下拉列表
     */
    @Override
    public List<Map<String, Object>> getFlawNodeOptions(String flawPushTimes, String documentNumber) {
        // 1. 调用Mapper层方法执行存储过程
        String nodeListResult = workBusinessCompanyMapper.getDocumentXCNodeList(documentNumber, flawPushTimes);
        // 2. 按分号分割字符串
        String[] nodeArray = nodeListResult.split(";");
        // 3. 过滤空白项并构造下拉列表格式
        return Arrays.stream(nodeArray)
                .map(String::trim)
                .filter(node -> !node.isEmpty())
                .map(node -> {
                    Map<String, Object> resultMap = new HashMap<>();
                    // 特殊处理：为一审、二审、退单设置对应的value值
                    String value = switch (node) {
                        case "一审" -> "1";
                        case "二审" -> "2";
                        case "退单" -> "3";
                        default -> node;
                    };
                    resultMap.put("value", node);
                    resultMap.put("label", node);
                    return resultMap;
                })
                .collect(Collectors.toList());
    }
}
