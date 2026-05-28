package cn.wilmar.work.service.impl;

import cn.wilmar.work.constant.TurnoverConstants;
import cn.wilmar.work.domain.Epmpending;
import cn.wilmar.work.domain.WorkJsonLog;
import cn.wilmar.work.domain.vo.AuditComfirmVO;
import cn.wilmar.work.service.IEpmpendingTurnoverService;
import cn.wilmar.work.service.log.WorkLogService;
import cn.wilmar.work.service.user.FocUserService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.http.HttpMuleUtil;
import com.ruoyi.system.api.RemoteFopSystemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author kongjie
 * @version 1.0
 * @description: 通知审核
 * @date 2024/8/20 8:43
 */
@Slf4j
@Service
public class AuditConfirmService {

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Value("${mule.url.auditConfirm}")
    private String auditConfirmUrl;

    /**
     * 通知cvm2智能审核(接口4)（异步）
     * @author kongjie
     */
    @Async
    public String auditCvm2(Epmpending epmpending){
        try {
            String documentNumber = epmpending.getDocumentNumber();
            Integer pushTimes = epmpending.getPushTimes();

            AuditComfirmVO auditComfirmVO = new AuditComfirmVO();
            auditComfirmVO.setSource(epmpending.getSource());
            auditComfirmVO.setDocumentNumber(epmpending.getDocumentNumber());
            List<AuditComfirmVO> auditComfirmVOList = new ArrayList<>();
            auditComfirmVOList.add(auditComfirmVO);
            String body = com.alibaba.fastjson.JSON.toJSONString(auditComfirmVOList);

            // 保存接口4的json日志
            WorkJsonLog focLog = new WorkJsonLog();
            focLog.setJsonType("4");
            focLog.setJsonOutText(body);
            focLog.setDocumentNumber(documentNumber);
            focLog.setPushTimes(pushTimes);

            Map header = new HashMap<>();
            header.put("source_sys_id", "FOC");
            String resultStr = HttpMuleUtil.doPost(auditConfirmUrl, body, header);
            focLog.setJsonInText(resultStr);
            com.alibaba.fastjson.JSONObject resultJson = com.alibaba.fastjson.JSONObject.parseObject(resultStr);

            if (resultJson.getBoolean("isSuccess") != null) {
                // 通知审核成功
                if (resultJson.getBoolean("isSuccess")) {
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("通知审核成功");
                    workLogService.saveJsonLog(focLog);
                    // 全部通知成功, 将任务池中单据的bill_flag设置为1
                    Epmpending epmpending1 = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);

                    LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, epmpending.getDocumentNumber())
                            .eq(Epmpending::getPushTimes, pushTimes)
                            .set(Epmpending::getBillFlag, "1");
                    epmpendingService.update(null, epmpendingLambdaUpdateWrapper);

                    // turnover表中插入"通知智能审核"节点（开始）
                    String currentUsrCode = focUserService.getCurrentUsrCode();
                    String crrentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
//                    FopSysUser sysUser = remoteFopSystemService.getUserByUserCode(currentUsrCode, SecurityConstants.INNER).getData();
                    String currentUserName=TurnoverConstants.FOC_SYSTEM;
                    epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                            epmpending1.getId(),
                            documentNumber,
                            pushTimes,
                            TurnoverConstants.NODE_AUDIT,
                            null,
                            "-1",
                            null,
                            currentUserName,
                            currentUserName,
                            currentUserName,
                            currentUserName,
                            null,
                            new Date(),
                            new Date(),
                            crrentUsrCodeStr,
                            crrentUsrCodeStr,
                            null,
                            null,
                            true,
                            epmpending.getSource(),
                            true
                    );
                    return "通知审核成功";
                }
                // 通知审核异常
                else {
                    String code = resultJson.getString("code");
                    String error = resultJson.getString("error");
                    focLog.setIsSuccess(false);
                    // 1001:部分单据未找到,转人工
                    if ("1001".equals(code)) {
                        focLog.setJsonResultText("cvm不存在该单据，自动转人工处理");
                        workLogService.saveJsonLog(focLog);
                        // 将该单据的is_cvm2置为0  bill_flag置为2
                        LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                        epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, epmpending.getDocumentNumber())
                                .eq(Epmpending::getPushTimes, pushTimes)
                                .set(Epmpending::getResultCvm2, "不通过")
                                .set(Epmpending::getBillFlag, "2");
                        epmpendingService.update(null, epmpendingLambdaUpdateWrapper);

                        return "通知审核成功";
                    }
                    else if ("1002".equals(code)) {
                        focLog.setJsonResultText("通知审核失败，原因：" + error);
                        workLogService.saveJsonLog(focLog);
                        throw new ServiceException("通知审核失败，原因：" + error);
                    }
                    else {
                        focLog.setJsonResultText("通知审核失败，原因未知，返回报文：" + resultStr);
                        workLogService.saveJsonLog(focLog);
                        throw new ServiceException("通知审核失败，原因未知，返回报文：" + resultStr);
                    }
                }
            } else {
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("通知审核失败，返回报文：" + resultStr);
                workLogService.saveJsonLog(focLog);
                throw new ServiceException("通知审核调用失败，返回报文：" + resultStr);
            }
        }catch (Exception e){
            log.error("auditCvm2 方法出现异常"+e.getMessage());
            return e.getMessage();
        }
    }


}
