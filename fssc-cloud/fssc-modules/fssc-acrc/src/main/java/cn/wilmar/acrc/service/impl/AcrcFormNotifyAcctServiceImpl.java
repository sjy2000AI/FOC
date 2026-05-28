package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.NotifyAcctConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcFormNotifyAcctMapper;
import cn.wilmar.acrc.rabbitmq.AcrcNotifyAcctProducer;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcNotifyAcctConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.file.api.domain.SysFile;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_notify_acct(通知对账结算信息表)】的数据库操作Service实现
 * @createDate 2025-03-18 17:33:54
 */
@Slf4j
@Service
public class AcrcFormNotifyAcctServiceImpl extends ServiceImpl<AcrcFormNotifyAcctMapper, AcrcFormNotifyAcct>
        implements IAcrcFormNotifyAcctService {

    private final ICommCcpHeadService commCcpHeadService;

    private final IProcessService processService;

    private final AcrcNotifyAcctProducer acrcNotifyAcctProducer;

    private final AcrcFormNotifyAcctMapper notifyAcctMapper;

    private final IAcrcCustDataService acrcCustDataService;

    private final RedisService redisService;

    private final RemoteFileService fileService;

    private final RemoteUserService userService;

    private final IAcrcMdmService acrcMdmService;


    @Autowired
    public AcrcFormNotifyAcctServiceImpl(ICommCcpHeadService commCcpHeadService, IProcessService processService, AcrcNotifyAcctProducer acrcNotifyAcctProducer, AcrcFormNotifyAcctMapper notifyAcctMapper, IAcrcCustDataService acrcCustDataService, RedisService redisService, RemoteFileService fileService, RemoteUserService userService, IAcrcMdmService acrcMdmService) {
        this.commCcpHeadService = commCcpHeadService;
        this.processService = processService;
        this.acrcNotifyAcctProducer = acrcNotifyAcctProducer;
        this.notifyAcctMapper = notifyAcctMapper;
        this.acrcCustDataService = acrcCustDataService;
        this.redisService = redisService;
        this.fileService = fileService;
        this.userService = userService;
        this.acrcMdmService = acrcMdmService;
    }

    @Transactional
    @Override
    public CommFormSaveRespDto submitForm(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(acrcFormNotifyAcctVO, nodeType);
        boolean flag;
        CommCcpHead head = acrcFormNotifyAcctVO.getHead();
        //首次提交流程，nodeType=0并且流程号为空
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            //业务员
            List<String> approvers = new ArrayList<>();
            if (StringUtils.isNotEmpty(head.getSaleEmployees())) {
                approvers.add(head.getSaleEmployees());
            }
            flag = processService.startProc(head, approvers);
        } else {
            flag = processService.resubmit(head.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(head.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("通知对账流程提交失败!");
    }

    @Transactional
    @Override
    public CommFormSaveRespDto saveForm(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = acrcFormNotifyAcctVO.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcFormNotifyAcct notifyAcct = acrcFormNotifyAcctVO.getNotifyAcct();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR02.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            notifyAcct.setBusinessId(businessId);
            head.setBusinessId(businessId);
        }
        //业务员赋值
        if (StringUtils.isEmpty(head.getSaleEmployees())) {
            String salesEmployee = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
            head.setSaleEmployees(salesEmployee);
        }
        commFormSaveRespDto.setBusinessId(businessId);

        //保存通知对账表单信息
        boolean flag = SpringUtils.getAopProxy(this).saveOrUpdate(notifyAcct);
        //首次提交流程才需要保存草稿
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
        } else {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (flag) {
            return commFormSaveRespDto;
        }
        throw new ServiceException("通知对账表单数据保存失败!");
    }

    @Slave
    @Override
    public AcrcFormNotifyAcctVO getFormData(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        //获取当前人
        R<SysUser> userByAd = userService.getUserByAd(commCcpHead.getCreateBy(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            SysUser sysUser = userByAd.getData();
            commCcpHead.setCreateByTxt(sysUser.getUserFullName());
        } else {
            //后台系统账号
            MasterData backendAccount = BatchFormUtils.getBackendAccount();
            if (StringUtils.equals(commCcpHead.getCreateBy(), backendAccount.getValue())) {
                commCcpHead.setCreateByTxt(backendAccount.getLabel());
            }
        }
        AcrcFormNotifyAcct acrcFormNotifyAcct = getOne(Wrappers.<AcrcFormNotifyAcct>lambdaQuery().eq(AcrcFormNotifyAcct::getBusinessId, businessId));
        AcrcFormNotifyAcctVO acrcFormNotifyAcctVO = new AcrcFormNotifyAcctVO();
        acrcFormNotifyAcctVO.setHead(commCcpHead);
        //对账信息来源
        String balanceAccountSource = acrcFormNotifyAcct.getBalanceAccountSource();
        if (StringUtils.isNotEmpty(balanceAccountSource)) {
            List<MasterData> balanceAccountSourceList = acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_SOURCE);
            //获取对账信息来源描述
            acrcFormNotifyAcct.setBalanceAccountSourceTxt(
                    balanceAccountSourceList.stream().filter(item -> ObjectUtil.equals(balanceAccountSource, item.getValue())).findFirst().orElse(new MasterData()).getLabel()
            );
        }
        acrcFormNotifyAcctVO.setNotifyAcct(acrcFormNotifyAcct);
        return acrcFormNotifyAcctVO;
    }

    @Transactional
    @Override
    public void AutoSubmit(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO) {
        CommCcpHead head = acrcFormNotifyAcctVO.getHead();
        //设置业务类型为AR0201-手动发起通知对账
        head.setBusinessType(AcrcProcTypeEnum.AR0201.getProcType());
        SpringUtils.getAopProxy(this).submitForm(acrcFormNotifyAcctVO, OaNodeType.CREATE.getCode());
    }

    @Override
    public AcctDataCheckDTO checkAcctData(MultipartFile file, String salesOrg, String bu, String customer) {
        //校验模板是否正确
//        acrcCustDataService.checkTemplateVersion(file);
        //读取收退货数据
        try {
            ExcelUtil<CustDataTemplate> util = new ExcelUtil<>(CustDataTemplate.class);
            //从第二行开始读取数据
            List<CustDataTemplate> stList = util.importEasyExcel(file.getInputStream(), 0, AcrcRuleConstant.CUST_DATA_EXCEL_START_ROW);
            //对账批次号
            List<String> batchNoList = new ArrayList<>();
            //数据检查
            stList.forEach(item -> {
                if (StringUtils.isNotBlank(item.getBatchNo()) && !batchNoList.contains(item.getBatchNo())) {
                    batchNoList.add(item.getBatchNo());
                }
                item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
                item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            });
            //读取票折费用数据
            ExcelUtil<AcrcFormDiscountFeeDTO> util2 = new ExcelUtil<>(AcrcFormDiscountFeeDTO.class);
            List<AcrcFormDiscountFeeDTO> dfList = util2.importEasyExcel(file.getInputStream(), 1, AcrcRuleConstant.CUST_DATA_EXCEL_START_ROW);
            dfList.forEach(item -> {
                if (StringUtils.isNotBlank(item.getBatchNo()) && !batchNoList.contains(item.getBatchNo())) {
                    batchNoList.add(item.getBatchNo());
                }
                item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
                item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            });
            AcrcCustDataFormDTO acrcCustDataForm = new AcrcCustDataFormDTO();
            acrcCustDataForm.setStExcelList(stList);
            acrcCustDataForm.setDfExcelList(dfList);
            //将acrcCustDataForm缓存起来供接下来继续上传使用
            R<SysFile> rSysFile = fileService.upload(file);
            if (rSysFile.getCode() == Constants.FAIL) {
                throw new ServiceException("上传文件失败：" + rSysFile.getMsg());
            }
            String uuid = IdUtil.fastUUID();
            redisService.setCacheObject(NotifyAcctConstant.ACCT_DATA_CACHE_KEY + uuid, acrcCustDataForm, 10L, TimeUnit.MINUTES);
            redisService.setCacheObject(NotifyAcctConstant.ACCT_FILE_CACHE_KEY + uuid, rSysFile.getData(), 10L, TimeUnit.MINUTES);
            AcctDataCheckDTO dto = new AcctDataCheckDTO();
            dto.setBatchNo(String.join(",", batchNoList));
            dto.setAcctDataKey(uuid);
            dto.setSysFile(rSysFile.getData());
            return dto;
        } catch (Exception e) {
            throw new ServiceException("校验上传的对账数据出现异常!");
        }
    }

    @Override
    public ReturnMsg importAcctData(String dataKey, String salesOrg, String bu, String customer, FileFormInfo fileFormInfo) {
        ReturnMsg returnMsg = new ReturnMsg();
        //根据dataKey去查询缓存的Excel解析后的数据
        JSONObject jsonObject = redisService.getCacheObject(NotifyAcctConstant.ACCT_DATA_CACHE_KEY + dataKey);
        if (ObjectUtil.isNull(jsonObject)) {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage("导入数据异常，缓存的数据丢失!");
        }
        AcrcCustDataFormDTO acrcCustDataForm = jsonObject.to(AcrcCustDataFormDTO.class);
        List<CustDataTemplate> stList = acrcCustDataForm.getStExcelList();
        List<AcrcFormDiscountFeeDTO> dfList = acrcCustDataForm.getDfExcelList();
        List<String> batchNoList = new ArrayList<>();
        //数据检查
        List<String> stCustomerCheckList = new ArrayList<>();
        stList.forEach(item -> {
            //校验上传模板的销售组织+事业部+客户必须与表单一样
            if ((ObjectUtil.notEqual(salesOrg, item.getGsdm())
                    || ObjectUtil.notEqual(bu, item.getBu())
                    || ObjectUtil.notEqual(customer, item.getSudf())) && !stCustomerCheckList.contains(item.getSudf())) {
                stCustomerCheckList.add(item.getSudf());
            }
            if (StringUtils.isNotBlank(item.getBatchNo()) && !batchNoList.contains(item.getBatchNo())) {
                batchNoList.add(item.getBatchNo());
            }
            item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
        });
        List<String> dfCustomerCheckList = new ArrayList<>();
        dfList.forEach(item -> {
            //校验上传模板的销售组织+事业部+客户必须与表单一样
            //校验上传模板的销售组织+事业部+客户必须与表单一样
            if ((ObjectUtil.notEqual(salesOrg, item.getGsdm())
                    || ObjectUtil.notEqual(bu, item.getBu())
                    || ObjectUtil.notEqual(customer, item.getSudf())) && !dfCustomerCheckList.contains(item.getSudf())) {
                dfCustomerCheckList.add(item.getSudf());
            }
            if (StringUtils.isNotBlank(item.getBatchNo()) && !batchNoList.contains(item.getBatchNo())) {
                batchNoList.add(item.getBatchNo());
            }
            item.setSudf(AcrcRuleUtil.addPreZero(item.getSudf(), AcrcRuleConstant.CUSTOMER_LENGTH));
            item.setSodf(AcrcRuleUtil.addPreZero(item.getSodf(), AcrcRuleConstant.CUSTOMER_LENGTH));
        });
        StringBuilder checkMsg = new StringBuilder();
        if (!stCustomerCheckList.isEmpty()) {
            checkMsg.append("上传的收退货数据中客户信息与流程中不符，请修改。");
        }
        if (!dfCustomerCheckList.isEmpty()) {
            checkMsg.append("上传的收退货数据中客户信息与流程中不符，请修改。");
        }
        if (!checkMsg.isEmpty()) {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage(checkMsg.toString());
            return returnMsg;
        }
        //上传成功后，emMsg字段存的是对账批次号
        returnMsg = acrcCustDataService.checkAndUpload(acrcCustDataForm);
        if (batchNoList.isEmpty()) {
            batchNoList.add(returnMsg.getEmMsg());
        }
        if (StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType())) {
            //多次上传客户对账数据需显示多个对账批次号（用分号隔开），将对账批次号更新到业务表
            String businessId = fileFormInfo.getBusinessId();
            if (StringUtils.isNotBlank(businessId)) {
                // 获取新批次号并查询现有数据
                String newBatchNo = batchNoList.getFirst();
                // 查询现有批次号
                AcrcFormNotifyAcct acrcFormNotifyAcct = getOne(
                        Wrappers.<AcrcFormNotifyAcct>lambdaQuery()
                                .select(AcrcFormNotifyAcct::getBatchNo)
                                .eq(AcrcFormNotifyAcct::getBusinessId, businessId)
                );

                String existingBatchNo = null;
                if (acrcFormNotifyAcct != null) {
                    existingBatchNo = acrcFormNotifyAcct.getBatchNo();
                }

                // 计算目标批次号（避免重复拼接）
                String targetBatchNo;
                if (StringUtils.isEmpty(existingBatchNo)) {
                    targetBatchNo = newBatchNo;
                } else if (existingBatchNo.contains(newBatchNo)) {
                    targetBatchNo = existingBatchNo;
                } else {
                    targetBatchNo = existingBatchNo + "," + newBatchNo;
                }

                // 仅当批次号变化时执行更新
                if (targetBatchNo != null && !targetBatchNo.equals(existingBatchNo)) {
                    update(Wrappers.<AcrcFormNotifyAcct>lambdaUpdate()
                            .set(AcrcFormNotifyAcct::getBatchNo, targetBatchNo)
                            .eq(AcrcFormNotifyAcct::getBusinessId, businessId));
                }
            }
            //在checkAcctData方法中已经换成了SysFile对象，这里取出来用
            JSONObject sysObject = redisService.getCacheObject(NotifyAcctConstant.ACCT_FILE_CACHE_KEY + dataKey);
            if (ObjectUtil.isNotNull(sysObject)) {
                SysFile sysFile = sysObject.to(SysFile.class);
                //成功后把上传的附件保存起来
                fileFormInfo.setFileKey(sysFile.getFileKey());
                fileFormInfo.setFileName(sysFile.getName());
                fileFormInfo.setFileUrl(sysFile.getUrl());
                ValidateList<FileFormInfo> fileList = new ValidateList<>();
                fileList.add(fileFormInfo);
                R<Boolean> result = fileService.saveFile(fileList, SecurityConstants.INNER);
                if (Boolean.FALSE.equals(result.getData())) {
                    throw new ServiceException("文件上传成功后，保存文件失败！");
                }
            }
        }
        return returnMsg;
    }

    @Override
    public void sendNotifyAcctToMQ(AcrcRuleForm acrcRuleForm) {
        RabbitmqMessageEntity<AcrcRuleForm> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("自动发起通知对账");
        messageEntity.setRoutingKey(RabbitmqAcrcNotifyAcctConfig.ROUTING_KEY_NOTIFY_ACCT);
        messageEntity.setData(acrcRuleForm);
        acrcNotifyAcctProducer.sendMessage(messageEntity);
    }

    @Override
    public boolean clearUnsettledPeriod(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO) {
        CommCcpHead head = acrcFormNotifyAcctVO.getHead();
        //根据销售组织、事业部、客户查询查询“本期是否结算”选择“否-暂缓结算”的单据
        List<CommCcpHead> headList = commCcpHeadService.list(Wrappers.<CommCcpHead>lambdaQuery()
                //发起了流程的单据
                .ge(CommCcpHead::getFlowInstanceId, 0)
                .eq(CommCcpHead::getSalesOrg, head.getSalesOrg())
                .eq(CommCcpHead::getBu, head.getBu())
                .eq(CommCcpHead::getCustomer, head.getCustomer())
                .eq(CommCcpHead::getProcType, AcrcProcTypeEnum.AR02.getProcType())
        );
        if (CollUtil.isNotEmpty(headList)) {
            List<String> busList = headList.stream().map(CommCcpHead::getBusinessId).toList();
            update(Wrappers.<AcrcFormNotifyAcct>lambdaUpdate()
                    .set(AcrcFormNotifyAcct::getUnsettledDatePeriod, null)
                    .in(AcrcFormNotifyAcct::getBusinessId, busList));
        }
        return true;
    }

    @Override
    public boolean updateUnsettledPeriod(AcrcFormNotifyAcct notifyAcct) {
        return update(
                Wrappers.<AcrcFormNotifyAcct>lambdaUpdate()
                        .set(StringUtils.isNotEmpty(notifyAcct.getUnsettledDatePeriod()), AcrcFormNotifyAcct::getUnsettledDatePeriod, notifyAcct.getUnsettledDatePeriod())
                        .eq(AcrcFormNotifyAcct::getBusinessId, notifyAcct.getBusinessId())
        );
    }

    @Slave
    @Override
    public String getUnsettledPeriod(String salesOrg, String bu, String customer) {
        List<AcrcFormNotifyAcct> notifyAcctList = notifyAcctMapper.getUnsettledPeriod(salesOrg, bu, customer);
        List<String> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(notifyAcctList)) {
            notifyAcctList.forEach(item -> {
                String billDate = DateUtil.format(item.getBillDate(), "yyyy-MM-dd");
                if (StringUtils.isNotEmpty(billDate)) {
                    list.add(StringUtils.format("{}:{}", billDate, StringUtils.trim(item.getSettlementPeriod())));
                }
            });
        }
        return list.isEmpty() ? "" : String.join(";", list.stream().distinct().toList());
    }
}




