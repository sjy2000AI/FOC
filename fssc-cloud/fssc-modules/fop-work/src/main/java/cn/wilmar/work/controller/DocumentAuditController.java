package cn.wilmar.work.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.constant.BillFlagConstants;
import cn.wilmar.work.constant.TurnoverConstants;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.AuditResultVO;
import cn.wilmar.work.domain.vo.SpilitVo;
import cn.wilmar.work.mapper.DocumentAuditResultCheckpointPathvalueMapper;
import cn.wilmar.work.rabbitmq.AuditResultS3Prosucer;
import cn.wilmar.work.service.*;
import cn.wilmar.work.service.impl.*;
import cn.wilmar.work.service.log.WorkLogService;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.web.domain.AjaxResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.utils.StringUtils;
import static cn.wilmar.work.constant.DocumentAuditParseConstants.IMAGE_KEY;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author kongjie
 * @version 1.0
 * @description: 嘉中cvm调用的接口
 * @date 2023/12/28 14:38
 */
@Api("智能审核结果解析")
@Slf4j
@RestController
@RequestMapping("/DocumentAuditResult")
public class DocumentAuditController {

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private DocumentAuditResultCheckpointPathvalueServiceImpl pathvalueService;

    @Autowired
    private DocumentAuditResultCheckpointPathvalueMapper documentAuditResultCheckpointPathvalueMapper;

    @Autowired
    private DocumentAuditService documentAuditService;

    @Autowired
    private SpilitDataConfigServiceImpl spilitDataConfigService;

    @Autowired
    private IAuditReflectService auditReflectService;

    @Autowired
    private AuditResultS3Prosucer auditResultS3Prosucer;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    /**
     * cvm智能审核结果回传 (接口5)
     * 使用 documentNumber + pushTimes 组合形成一个单据的唯一key
     * 基于这个unique key，重复的审核结果不得重新入内
     *
     * @author KongJie
     */
    @ApiOperation("cvm2智能审核结果")
    @PostMapping(value = "/cvm", produces = "application/json;charset=UTF-8")
    public AjaxResult invokeByCvm(@RequestBody AuditResultVO auditResultVO) {
        log.info("### 进入方法：invokeByCvm[接收CVM报文s3地址并丢给rabbitmq]");
        log.info(JSON.toJSONString(auditResultVO));
        try {
            // 保存接口10的json日志
            WorkJsonLog focLog = new WorkJsonLog();
            focLog.setJsonType("5-1");
            focLog.setDocumentNumber(auditResultVO.getDocumentNumber());
            focLog.setIsSuccess(auditResultVO.getSuccessful());
            focLog.setJsonInText(JSON.toJSONString(auditResultVO));
            // 规则运行成功
            if (auditResultVO.getSuccessful()) {
                // 将S3地址直接丢给rabbitmq
                RabbitmqMessageEntity<String> messageEntity = new RabbitmqMessageEntity<>();
                messageEntity.setMessageId(IdUtil.fastUUID());
                messageEntity.setTimestamp(DateUtil.now());
                messageEntity.setServiceName("cvm审核结果(S3)保存");
                messageEntity.setServiceUri("/work/DocumentAuditResult/cvm");
                messageEntity.setSource(SystemIdConstants.CVM);
                // s3地址
                messageEntity.setData(auditResultVO.getData());
                auditResultS3Prosucer.sendAuditresultMQ(messageEntity);
                AjaxResult r = new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true);
                focLog.setJsonOutText(JSON.toJSONString(r));
                focLog.setJsonResultText(JSON.toJSONString(r));
                return r;
            }
            // 规则运行失败
            else {
                focLog.setJsonOutText("CVM规则运行失败");
                focLog.setJsonResultText("CVM规则运行失败");
                throw new CustomException("CVM规则运行失败");
            }
        }catch (Exception e){
            // 将单据强制转人工操作
            Epmpending epmpending = epmpendingService.getByDocumentNumber(auditResultVO.getDocumentNumber());
            if (epmpending != null && StringUtils.isNotEmpty(epmpending.getId())&&BillFlagConstants.BILL_FLAG_NOTICE.equals(epmpending.getBillFlag())) {
                LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                epmpendingLambdaUpdateWrapper.eq(Epmpending::getId, epmpending.getId())
                                .set(Epmpending::getBillFlag, BillFlagConstants.BILL_FLAG_ACCEPT)
                                .set(Epmpending::getResultCvm2, BillFlagConstants.BILL_FLAG_CVM);
                epmpendingService.update(null, epmpendingLambdaUpdateWrapper);

                String documentNumber = auditResultVO.getDocumentNumber();
                Integer pushTimes = epmpending.getPushTimes();
                // 保存接口5的json日志
                WorkJsonLog focLog = new WorkJsonLog();
                focLog.setJsonType("5");
                focLog.setJsonInText(JSON.toJSONString(auditResultVO));
                focLog.setDocumentNumber(documentNumber);
                focLog.setPushTimes(pushTimes);
                focLog.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.SUCCESS, "接收成功", null, true)));
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("CVM智能审核失败,转人工处理 "+JSON.toJSONString(auditResultVO));
                workLogService.saveJsonLog(focLog);
                return new AjaxResult(HttpStatus.SUCCESS, "CVM智能审核失败,转人工处理", null, true);
            }
            else{
                String documentNumber = auditResultVO.getDocumentNumber();
                Integer pushTimes = epmpending.getPushTimes();
                WorkJsonLog focLog = new WorkJsonLog();
                focLog.setJsonType("5");
                focLog.setJsonInText(JSON.toJSONString(auditResultVO));
                focLog.setDocumentNumber(documentNumber);
                focLog.setPushTimes(pushTimes);
                focLog.setJsonOutText(JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, "FOC不存在该单据", null, false)));
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("FOC不存在该单据");
                return new AjaxResult(HttpStatus.ERROR, "FOC不存在该单据", null, false);
            }

        }
    }

    @ApiOperation("cvm2智能审核结果（调试接口）")
    @PostMapping(value = "/cvm2")
    public AjaxResult invokeByCvm2(@RequestBody JSONObject resJson) {
        documentAuditService.saveAuditResult(null, resJson);
        return AjaxResult.success();
    }

    /**
     * 获取附件名的指定方式
     * 定位方式：(第二个/的位置,最后一个.的位置)
     */
    private String attachmentNameSub(String parentStr) {
        char indexCh = '/';
        int firstIndex = parentStr.indexOf(indexCh);
        int secondIndex = -1;
        // 如果找到了第一个'/'，则继续寻找第二个
        if (firstIndex != -1) {
            secondIndex = parentStr.indexOf(indexCh, firstIndex + 1);

            // 输出第二个'/'的位置
            if (secondIndex != -1) {
                log.info("第二个'/'的位置是: " + secondIndex);
//                System.out.println("第二个'/'的位置是: " + secondIndex);
            } else {
                log.info("字符串中没有第二个'/'。");
//                System.out.println("字符串中没有第二个'/'。");
            }
        } else {
            log.info("字符串中没有'/'。");
//            System.out.println("字符串中没有'/'。");
        }
        return parentStr.substring(secondIndex + 1, parentStr.lastIndexOf('.'));
    }

    @ApiOperation("根据checkpointId获取pathValue数组")
    @PostMapping("/pathvalue")
    public R getPathvalueList(@RequestBody SpilitVo spilitVo) {
        // 字段映射转换器Map
        Map<String, String> fieldReflectMap = auditReflectService.parseReflectMap();
        Epmpending epmpending = epmpendingService.getByDocumentNumber(spilitVo.getDocumentNumber(), spilitVo.getPushTimes());
        Date time = epmpending.getCreateTime();
        // 定义日期格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedTime = sdf.format(time);
        String name = "work_document_audit_result_checkpoint_pathvalue";
        SpilitDataConfig spilitDataConfig = spilitDataConfigService.findConfigsByTime(formattedTime, name);
        String newName=spilitDataConfig.getDataTableName();
        List<DocumentAuditResultCheckpointPathvalue> pathvalueList = documentAuditResultCheckpointPathvalueMapper.getPathvalueListByCheckpointId(spilitVo.getCheckpointId(),newName);

        // 如果找不到映射，则显示
        List<DocumentAuditResultCheckpointPathvalue> pathvalueVisibleList = new ArrayList<>();
        for (DocumentAuditResultCheckpointPathvalue item : pathvalueList) {
            if (fieldReflectMap.containsKey(item.getPathField())) {
                item.setPathField(fieldReflectMap.get(item.getPathField()));
            }
            // 如果该pathvalue标记为红色的话，也默认展示
            if (item.getIsMarked() != null && item.getIsMarked()) {
                pathvalueVisibleList.add(item);
            }
        }
        // 用Collectors对数组进行分类
        Map<String, List<DocumentAuditResultCheckpointPathvalue>> firstMap = pathvalueVisibleList.stream().collect(Collectors.groupingBy(DocumentAuditResultCheckpointPathvalue::getItemKey));
        List<Map<String, Object>> itemKeyMapList = new ArrayList<>();

        for (String s : firstMap.keySet()) {
            List<DocumentAuditResultCheckpointPathvalue> secondList = (List<DocumentAuditResultCheckpointPathvalue>) firstMap.get(s);
            Map<Integer, List<DocumentAuditResultCheckpointPathvalue>> secondMap = secondList.stream().collect(Collectors.groupingBy(DocumentAuditResultCheckpointPathvalue::getTimes));
            List<Map<String, Object>> timesMapList = new ArrayList<>();
            // 处理二层map
            for (Integer i : secondMap.keySet()) {
                // 将imagekey放在第一个
                List<DocumentAuditResultCheckpointPathvalue> cpList = secondMap.get(i);
                List<DocumentAuditResultCheckpointPathvalue> imageList = new ArrayList<>();
                List<DocumentAuditResultCheckpointPathvalue> noImageList = new ArrayList<>();
                for (DocumentAuditResultCheckpointPathvalue item : cpList) {
                    if (IMAGE_KEY.equals(item.getPathField())){
                        imageList.add(item);
                    }else{
                        noImageList.add(item);
                    }
                }
                // imageList在前，noImageList在后
                imageList.addAll(noImageList);
                cpList = imageList;

                Map<String, Object> timesMap = new HashMap<>();
                timesMap.put("times", i.toString());
                timesMap.put("list", cpList);
                timesMapList.add(timesMap);
            }
            Map<String, Object> itemKeyMap = new HashMap<>();
            itemKeyMap.put("itemKey", s);
            itemKeyMap.put("value", timesMapList);
            itemKeyMapList.add(itemKeyMap);
        }
        return R.ok(itemKeyMapList);
    }

}
