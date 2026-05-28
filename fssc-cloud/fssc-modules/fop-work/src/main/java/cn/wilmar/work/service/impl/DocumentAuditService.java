package cn.wilmar.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpUtil;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.work.constant.TurnoverConstants;
import cn.wilmar.work.service.user.FocUserService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;

import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import cn.wilmar.work.domain.*;
import cn.wilmar.work.domain.vo.PathValueLocate;
import cn.wilmar.work.service.*;
import cn.wilmar.work.service.log.WorkLogService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.wilmar.work.constant.DocumentAuditParseConstants.IMAGE_KEY;

/**
 * 解析cvm2审核结果 service
 * @author kongjie
 */
@Slf4j
@Service
public class DocumentAuditService {
    @Autowired
    private DocumentAuditResultHeaderServiceImpl headerService;

    @Autowired
    private SpilitDataConfigServiceImpl spilitDataConfigService;

    @Autowired
    private DocumentAuditResultExpenselineServiceImpl expenselineService;

    @Autowired
    private DocumentAuditResultExpenselineCheckpointServiceImpl checkpointService;

    @Autowired
    private DocumentAuditResultCheckpointRunstepsServiceImpl runstepsService;

    @Autowired
    private DocumentAuditResultCheckpointTurnoverServiceImpl turnoverService;

    @Autowired
    private DocumentAuditResultCheckpointPathvalueServiceImpl pathvalueService;

    @Autowired
    private DocumentAuditResultOcrServiceImpl resultOcrService;

    @Autowired
    private DocumentAuditResultOcrdetailServiceImpl resultOcrdetailService;

    @Autowired
    private DocumentAuditResultExpenselineOcrLinkServiceImpl ocrLinkService;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private IDocumentAuditResultHeaderService documentAuditResultHeaderService;

    @Autowired
    private IDocumentAuditResultExpenselineCheckpointService expenselineCheckpointService;

    @Autowired
    private IDocumentAuditResultOcrService ocrService;

    @Autowired
    private IDocumentAuditResultOcrdetailService ocrdetailService;

    @Autowired
    private EpmpendingServiceImpl epmpendingService;

    @Autowired
    private RemoteFileService remoteFileService;

    @Autowired
    private IEpmpendingTurnoverService epmpendingTurnoverService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private DocumenSpilitServiceImpl documenSpilitService;

    private static final String name = "work_document_audit_result_checkpoint_pathvalue";
    private static final String nameStep = "work_document_audit_result_checkpoint_runsteps";

    private static final String nameExpense = "work_document_audit_result_expenseline";

    // 附件类型的转换Map
    private static final Map<String, String> ocrTypeMap = new HashMap<>();

    static {
        ocrTypeMap.put("invoice", "发票");
    }

    /**
     * ruleName转换
     *
     * @author kongjie
     */
    private static String getRuleName(String rulename, String sceneNameSafe) {
        if (sceneNameSafe == null) {
            return rulename;
        } else {
            return (sceneNameSafe + "/" + rulename);
        }
    }

    /**
     * 对path字符串进行转化 TODO 这里的情况是否列全了存疑？
     *
     * @author kongjie
     * @date 2024年3月14日
     */
    private List<String> parsePathStr(String rawPathStr) {
        if (StringUtils.isNotEmpty(rawPathStr)) {
            List<String> resStrList = new ArrayList<>();
            for (String s : rawPathStr.split(",")) {
                String resStr = null;
                if (StringUtils.isNotEmpty(s)) {
                    // 如 "report_smartValidateResult[*].invoiceNumberPrintedNumberCheck", 取出最后一个'.'后面的字段名
                    if (s.contains(".")) {
                        resStr = s.substring(s.lastIndexOf(".") + 1);
                        // 不含有'.'的，如 "$reimburseName"，取出第一个'$'后面的字段名
                    } else if (s.contains("$")) {
                        resStr = s.substring(s.indexOf("$") + 1);
                        // 其他情况取源数据
                    } else {
                        resStr = s;
                    }
                    resStrList.add(resStr);
                }
            }
            return resStrList;
        }
        else{
            // 返回空列表
            return new ArrayList<>();
        }
    }

    /**
     * 处理resultValue的方法
     *
     * @author kongjie
     */
    private List<String> parseResultValue(String ResultValue, List<String> redList) {
        // 去除字符串中多余的'[',']','{','}'
        List<Character> blackCharList = Arrays.asList('[', ']', '{', '}');
        List<Character> valueList = new ArrayList<>();
        for (int i = 0; i < ResultValue.length(); i++) {
            char c = ResultValue.charAt(i);
            if (!blackCharList.contains(c)) {
                valueList.add(c);
            }
        }
        // 使用Java 8的Stream API将List<Character>转换为String
        String rawResultValue = valueList.stream()
                .map(Object::toString) // 将Character转换为String
                .collect(Collectors.joining()); // 使用joining收集器合

        List<String> blackList = Arrays.asList("id", "create_time", "create_date", "createAt", "createBy", "createByTxt", "update_time", "update_date", "pk1", "pk2");
        String[] splitList = rawResultValue.split(",");
        List<String> rvList = new ArrayList<>();
        for (String item : splitList) {
            item = item.trim();
            if (!(item.endsWith("=") || item.endsWith("-"))) {
                if (redList != null && !redList.isEmpty() && !redList.contains(item.substring(0, item.indexOf("=")))) {
                    // 不在黑名单中
                    if (!blackList.contains(item.substring(0, item.indexOf("=")))) {
                        rvList.add(item);
                    }
                }
            }
        }
        return rvList;
    }

    /**
     * 处理resultValue的方法1
     *
     * @author kongjie
     */
    private List<PathValueLocate> parseResultValue1(String resultValueStr, List<String> redList) throws Exception {
        try {
            // 为了转化为JsonObject
            String resultValueJson = "{\"data\":" + resultValueStr + "}";
            JSONObject jsonObject = JSONObject.parseObject(resultValueJson);
            Object data = jsonObject.get("data");
            // 计次
            Integer times = 0;
            // 返回数组
            List<PathValueLocate> resList = new ArrayList<>();
            // 数组类型
            if (data instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) data;
                Object firstObj = jsonArray.get(0);
                // JSONArray里面为空列表
                if (firstObj == null) {
                    return null;
                }
                // JSONArray里面还套JSONArray
                else if (firstObj instanceof JSONArray) {
                    JSONArray firstJsonArray = (JSONArray) firstObj;
                    Object secondObj = firstJsonArray.get(0);
                    if (secondObj == null) {
                        return null;
                    } else if (secondObj instanceof JSONArray) {
                        throw new ServiceException("resultValue为列表时，最多套两层列表[[{...}]]");
                    }
                    // 里面是具体对象
                    else {
                        for (int i = 0; i < firstJsonArray.size(); i++) {
                            JSONObject item = firstJsonArray.getJSONObject(i);
                            for (String k : item.keySet()) {
                                String v;
                                if (item.get(k) instanceof JSONObject) {
                                    v = item.getJSONObject(k).toJSONString();
                                } else if (item.get(k) instanceof JSONArray) {
                                    v = item.getJSONArray(k).toJSONString();
                                } else {
                                    v = item.getString(k);
                                }
                                resList.add(new PathValueLocate(times, k.trim(), v.trim()));
                            }
                            times++;
                        }
                    }
                }
                // JSONArray里面就是对象了
                else {
                    for (int i = 0; i < jsonArray.size(); i++) {
                        JSONObject item = jsonArray.getJSONObject(i);
                        for (String k : item.keySet()) {
                            String v;
                            if (item.get(k) instanceof JSONObject) {
                                v = item.getJSONObject(k).toJSONString();
                            } else if (item.get(k) instanceof JSONArray) {
                                v = item.getJSONArray(k).toJSONString();
                            } else {
                                v = item.getString(k);
                            }
                            resList.add(new PathValueLocate(times, k.trim(), v.trim()));
                        }
                        times++;
                    }
                }
            }
            // JSONObject类型
            else if (data instanceof JSONObject) {
                JSONObject jsonData = (JSONObject) data;
                for (String k : jsonData.keySet()) {
                    String v;
                    if (jsonData.get(k) instanceof JSONObject) {
                        v = jsonData.getJSONObject(k).toJSONString();
                    } else if (jsonData.get(k) instanceof JSONArray) {
                        v = jsonData.getJSONArray(k).toJSONString();
                    } else {
                        v = jsonData.getString(k);
                    }
                    resList.add(new PathValueLocate(times, k.trim(), v.trim()));
                }
            }
            // 其余按照字符串来处理
            else {
                resList.add(new PathValueLocate(times, null, data.toString()));
            }
            // 去除白名单和红名单
            List<String> blackList = Arrays.asList("id", "create_time", "create_date", "createAt", "createBy", "createByTxt", "update_time", "update_date", "pk1", "pk2");
            List<PathValueLocate> resRemoveBlackList = new ArrayList<>();
            for (PathValueLocate item : resList) {
                // 对于value为空的元素，则去除掉
                if (item.getValue() != null && StringUtils.isNotEmpty(item.getValue())) {
                    // 对于在黑名单中的元素，则去除掉
                    if (!(blackList.contains(item.getField()))) {
                        resRemoveBlackList.add(item);
                    }
                }
            }
            // 返回的是去除掉黑名单后的List
            return resRemoveBlackList;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 根据单据号和推送次数获取对应的数据表名
     *
     * @param documentNumber 单据号
     * @param pushTimes      推送次数
     * @return 数据表名
     */
    public String getDataTableNameByDocument(String documentNumber, int pushTimes,String name) {
        // 查询 Epmpending 记录
        LambdaQueryWrapper<Epmpending> epmpendingLambdaQueryWrapper = new LambdaQueryWrapper<>();
        epmpendingLambdaQueryWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                .eq(Epmpending::getPushTimes, pushTimes)
                .eq(Epmpending::getIsDeleted, 0);
        Epmpending epmpending = epmpendingService.getOne(epmpendingLambdaQueryWrapper);
        if (epmpending == null) {
            throw new ServiceException("未找到对应的 Epmpending 记录");
        }
        // 格式化时间
        Date time = epmpending.getCreateTime();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String formattedTime = sdf.format(time);
        // 查询数据表配置
        SpilitDataConfig spilitDataConfig = spilitDataConfigService.findConfigsByTime(formattedTime, name);
        if (spilitDataConfig == null) {
            throw new ServiceException("未找到对应的数据表配置");
        }
        return spilitDataConfig.getDataTableName();
    }

    /**
     * 规则字符串转化
     * 参考：
     * 1:1.A[1.A]；2:0.L[2.B]；3:1.R[2.A,3.B]; 4:2.B[2.B]; 5:10.A[10.A]
     */
    public String parseRuleStr(String ruleStr, String documentNumber, Integer pushTimes, String itemNo, String checkpointId, DocumentAuditResultExpenselineCheckpoint checkpoint) {
        try {
            // 批量保存列表
            List<DocumentAuditResultCheckpointPathvalue> pathValueList = new ArrayList<>();
            // 当ruleStr不为空的情况
            if (StringUtils.isNotEmpty(ruleStr)) {
                // 数据清洗：中英字符、大小写容忍, 去除多余空格
                ruleStr = ruleStr.replace('：', ':');
                ruleStr = ruleStr.replace('；', ';');
                ruleStr = ruleStr.replace('。', '.');
                ruleStr = ruleStr.replace('【', '[');
                ruleStr = ruleStr.replace('】', ']');
                ruleStr = ruleStr.replace(" ", "");
                ruleStr = ruleStr.toUpperCase();
                if (!ruleStr.endsWith(";")) {
                    ruleStr += ";";
                }
                // 转化结果：1:1.A[1.A];2:0.L[2.B];3:1.A[2.A,3.B];
                // 分割字符串
                String[] splitList = ruleStr.split(";");
                // 逐一部分处理
                for (String item : splitList) {
                    // redList红名单
                    List<String> redList = new ArrayList<>();
                    // 3:1.A[2.A,3.B]      2:31.R[5.A]
                    String itemKey = item.substring(0, item.indexOf(':'));      // 3 2
                    item = item.substring(item.indexOf(':') + 1);     // 1.A[2.A,3.B] 31.R[5.A]
                    // 父数据
                    String parentValueStr = item.substring(0, item.indexOf('['));   // 1.A  31.R
                    // 标注字段：1.A(括号里的), 也可能是2.A,3.B
                    item = item.substring(item.indexOf('[') + 1, item.length() - 1);    // 2.A,3.B   5.A
                    String[] itemSplitList = item.split(",");   // ["2.A", "3.B"]
                    // []中的字段名列表，用于取数，如["reimburseName","detailBusinessCode"]
                    List<String> propList = new ArrayList<>();
                    Arrays.stream(itemSplitList).forEach(code -> {     // code: "2.A"
                        // 步骤号
                        String runStep = code.substring(0, code.indexOf('.'));  // 2     5
                        // 只可能：A, B
                        String fetchTag = code.substring(code.indexOf('.') + 1);    // A   A
                        // 取出需要用的runstep
                        String newName=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                        DocumentAuditResultCheckpointRunsteps runstepData=runstepsService.getLatestRunste(documentNumber, pushTimes, checkpointId,runStep,newName);
                        if (runstepData == null) {
                            throw new ServiceException(String.format("运行步骤[%s]未找到", code));
                        }
                        if ("A".equals(fetchTag)) {
                            // 处理aPath中实际取到的字段名
                            for (String s : parsePathStr(runstepData.getAPath())) {
                                propList.add(s.trim());
                            }
                        } else if ("B".equals(fetchTag)) {
                            // 处理bPath中实际取到的字段名
                            for (String s : parsePathStr(runstepData.getBPath())) {
                                propList.add(s.trim());
                            }
                        } else {
                            throw new ServiceException(String.format("规则字符串格式错误，[%s]内部格式不正确", code));
                        }
                    });
                    // 处理父级数据
                    // 1.A（"["前）
                    String parentValuePrefix = parentValueStr.substring(0, parentValueStr.indexOf('.'));    // 1   31
                    String parentValueSuffix = parentValueStr.substring(parentValueStr.indexOf('.') + 1, parentValueStr.length());    // A   R
                    // 这里的后缀只可能是A B R L,其他报错
                    if (!"A".equals(parentValueSuffix) && !"B".equals(parentValueSuffix)
                            && !"R".equals(parentValueSuffix) && !"L".equals(parentValueSuffix)) {
                        throw new ServiceException("规则字符串格式错误，出错点：[前方格式不正确。");
                    }
                    String newName=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                    DocumentAuditResultCheckpointRunsteps runsteps=runstepsService.getLatestRunste(documentNumber, pushTimes, checkpointId,parentValuePrefix,newName);
                    if (runsteps == null && !("0".equals(parentValuePrefix) && "L".equals(parentValueSuffix))) {
                        throw new ServiceException("规则字符串格式错误，对应的runsteps未找到。");
                    }
                    else {
                        String nValue = null;
                        // 单个数据的parentValue（非json）
                        String parentValueSingle = null;
                        // 数据集合的parentValue（混乱结构，数组套数组...）
                        String parentValueMultiple = null;
                        // parentValue取自交易行
                        DocumentAuditResultExpenseline parentValueExpenseline = null;
                        // pathvalue临时变量
                        DocumentAuditResultCheckpointPathvalue pathValue = null;
                        switch (parentValueSuffix) {
                            // parent源数据取自aValue (只可能是单个字段)
                            case "A":
                                /**
                                 * value的值可能是：纯字符串、Boolean
                                 */
                                for (String path : parsePathStr(runsteps.getAPath())) {
                                    if (Boolean.TRUE.equals(runsteps.getAIsValue())) {
                                        parentValueSingle = path;
                                    } else {
                                        parentValueSingle = runsteps.getAValue();
                                    }
                                    pathValue = new DocumentAuditResultCheckpointPathvalue();
                                    pathValue.setDocumentNumber(documentNumber);
                                    pathValue.setPushTimes(pushTimes);
                                    pathValue.setItemNo(itemNo);
                                    pathValue.setCheckpointId(checkpointId);
                                    pathValue.setItemKey(itemKey);
                                    pathValue.setTimes(0);
                                    pathValue.setPathField(path);
                                    pathValue.setPathValue(parentValueSingle);
                                    pathValue.setIsMarked(true);
                                    pathValueList.add(pathValue);
                                    // 处理红名单
                                    redList.add(path);
                                }
                                break;
                            // parent源数据取自bValue (只可能是单个字段)
                            case "B":
                                for (String path : parsePathStr(runsteps.getBPath())) {
                                    if (Boolean.TRUE.equals(runsteps.getBIsValue())) {
                                        parentValueSingle = path;
                                    } else {
                                        parentValueSingle = runsteps.getBValue();
                                    }
                                    pathValue = new DocumentAuditResultCheckpointPathvalue();
                                    pathValue.setDocumentNumber(documentNumber);
                                    pathValue.setPushTimes(pushTimes);
                                    pathValue.setItemNo(itemNo);
                                    pathValue.setCheckpointId(checkpointId);
                                    pathValue.setItemKey(itemKey);
                                    pathValue.setTimes(0);
                                    pathValue.setPathField(path);
                                    pathValue.setPathValue(parentValueSingle);
                                    pathValue.setIsMarked(true);
                                    pathValueList.add(pathValue);
                                    // 处理红名单
                                    redList.add(path);
                                }
                                break;
                            // parent源数据取自resultValue (标红多个字段，取决于propList)
                            case "R":
                                parentValueMultiple = runsteps.getResultValue();
                                // 将resultValue转化为List
                                List<PathValueLocate> pathValueLocateList = parseResultValue1(runsteps.getResultValue(), redList);
                                boolean isLocateListEmpty = CollUtil.isEmpty(pathValueLocateList);
                                for (String prop : propList) {
                                    // 如果pathValueLocateList是空的，则插入默认的pathvalue
                                    if (isLocateListEmpty){
                                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                                        pathValue.setDocumentNumber(documentNumber);
                                        pathValue.setPushTimes(pushTimes);
                                        pathValue.setItemNo(itemNo);
                                        pathValue.setCheckpointId(checkpointId);
                                        pathValue.setItemKey(itemKey);
                                        pathValue.setTimes(0);
                                        pathValue.setPathField(prop);
                                        pathValue.setPathValue("");
                                        pathValue.setIsMarked(true);
                                        pathValueList.add(pathValue);
                                    }
                                    // pathValueLocateList不为空的情况
                                    else {
                                        // prop在resultValue中存在
                                        if (parentValueMultiple.contains(prop)) {
                                            boolean tag = false;
                                            // 找出标红的字段对应的value，注：一个prop可能对应多个pathvalue
                                            for (PathValueLocate p : pathValueLocateList) {
                                                if (prop.equals(p.getField())) {
                                                    pathValue = new DocumentAuditResultCheckpointPathvalue();
                                                    pathValue.setDocumentNumber(documentNumber);
                                                    pathValue.setPushTimes(pushTimes);
                                                    pathValue.setItemNo(itemNo);
                                                    pathValue.setCheckpointId(checkpointId);
                                                    pathValue.setItemKey(itemKey);
                                                    pathValue.setTimes(p.getTimes());
                                                    pathValue.setPathField(prop);
                                                    pathValue.setPathValue(p.getValue());
                                                    pathValue.setIsMarked(true);
                                                    pathValueList.add(pathValue);
                                                    // 处理红名单
                                                    redList.add(pathValue.getPathField());
                                                    tag = true;
                                                }
                                            }
                                            // 如果在上面的循环中一个都没有匹配到，插入一个默认
                                            if (!tag) {
                                                pathValue = new DocumentAuditResultCheckpointPathvalue();
                                                pathValue.setDocumentNumber(documentNumber);
                                                pathValue.setPushTimes(pushTimes);
                                                pathValue.setItemNo(itemNo);
                                                pathValue.setCheckpointId(checkpointId);
                                                pathValue.setItemKey(itemKey);
                                                pathValue.setTimes(0);
                                                pathValue.setPathField(prop);
                                                pathValue.setPathValue("");
                                                pathValue.setIsMarked(true);
                                                pathValueList.add(pathValue);
                                            }
                                        }
                                        // prop在resultValue中不存在（也要标红）
                                        else {
                                            // 定制化：这种情况是resultvalue为字符串形式的，pathValueLocateList的结构是 PathValueLocate(times=0, field=null, value=万磊)
                                            if (pathValueLocateList.size() == 1) {
                                                pathValue = new DocumentAuditResultCheckpointPathvalue();
                                                pathValue.setDocumentNumber(documentNumber);
                                                pathValue.setPushTimes(pushTimes);
                                                pathValue.setItemNo(itemNo);
                                                pathValue.setCheckpointId(checkpointId);
                                                pathValue.setItemKey(itemKey);
                                                pathValue.setTimes(0);
                                                pathValue.setPathField(prop);
                                                pathValue.setPathValue(pathValueLocateList.getFirst().getValue());
                                                pathValue.setIsMarked(true);
                                                pathValueList.add(pathValue);
                                            }
                                            else {
                                                pathValue = new DocumentAuditResultCheckpointPathvalue();
                                                pathValue.setDocumentNumber(documentNumber);
                                                pathValue.setPushTimes(pushTimes);
                                                pathValue.setItemNo(itemNo);
                                                pathValue.setCheckpointId(checkpointId);
                                                pathValue.setItemKey(itemKey);
                                                pathValue.setTimes(0);
                                                pathValue.setPathField(prop);
                                                pathValue.setPathValue("未找到对应值");
                                                pathValue.setIsMarked(true);
                                                pathValueList.add(pathValue);
                                                // 处理红名单
                                                redList.add(pathValue.getPathField());
                                                // 处理剩余不标红的数据
                                                for (PathValueLocate p : pathValueLocateList) {
                                                    if (!propList.contains(p.getField())) {
                                                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                                                        pathValue.setDocumentNumber(documentNumber);
                                                        pathValue.setPushTimes(pushTimes);
                                                        pathValue.setItemNo(itemNo);
                                                        pathValue.setCheckpointId(checkpointId);
                                                        pathValue.setItemKey(itemKey);
                                                        pathValue.setTimes(p.getTimes());
                                                        pathValue.setPathField(p.getField());
//                                                        pathValue.setPathValue(StringUtils.substring(p.getValue(),0,DocumentAuditParseConstants.PATH_VALUE_MAX_VALUE_LENGTH));
                                                        pathValue.setPathValue(p.getValue());
                                                        pathValue.setIsMarked(false);
                                                        pathValueList.add(pathValue);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                // 处理resultValue中的imageKey
                                if (CollUtil.isNotEmpty(pathValueLocateList)) {
                                    for (PathValueLocate pathValueLocate : pathValueLocateList) {
                                        if (StringUtils.isNotEmpty(pathValueLocate.getField()) && pathValueLocate.getField().contains(IMAGE_KEY)) {
                                            pathValue = new DocumentAuditResultCheckpointPathvalue();
                                            pathValue.setDocumentNumber(documentNumber);
                                            pathValue.setPushTimes(pushTimes);
                                            pathValue.setItemNo(itemNo);
                                            pathValue.setCheckpointId(checkpointId);
                                            pathValue.setItemKey(itemKey);
                                            pathValue.setTimes(pathValueLocate.getTimes());
                                            pathValue.setPathField(IMAGE_KEY);
                                            pathValue.setPathValue(pathValueLocate.getValue());
                                            pathValue.setIsMarked(true);
                                            pathValueList.add(pathValue);
                                        }
                                    }
                                }
                                break;
                            // parent源数据取自expenseLine
                            case "L":
                                // 取出交易行数据
                                String newNameExpense =getDataTableNameByDocument(documentNumber,pushTimes,nameExpense);
                                parentValueExpenseline= expenselineService.getExpense(documentNumber,pushTimes,itemNo,newNameExpense);
                                if (parentValueExpenseline == null) {
                                    throw new ServiceException(String.format("校验点对应的交易行[%s]未找到", itemNo));
                                }
                                String expenselineJsonStr = parentValueExpenseline.getExpenselineJson();
                                JSONObject expenselineJson = JSONObject.parseObject(expenselineJsonStr);
                                for (String k : expenselineJson.keySet()) {
                                    String value = expenselineJson.getString(k);
                                    if (StringUtils.isNotEmpty(value)) {
                                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                                        pathValue.setDocumentNumber(documentNumber);
                                        pathValue.setPushTimes(pushTimes);
                                        pathValue.setItemNo(itemNo);
                                        pathValue.setCheckpointId(checkpointId);
                                        pathValue.setItemKey(itemKey);
                                        pathValue.setTimes(0);
                                        pathValue.setPathField(k);
                                        pathValue.setPathValue(value);
                                        // 处理字段是否标红
                                        if (propList.contains(k)) {
                                            pathValue.setIsMarked(true);
                                        } else {
                                            pathValue.setIsMarked(false);
                                        }
                                        pathValueList.add(pathValue);
                                        // 处理红名单
                                        if (pathValue.getIsMarked()) {
                                            redList.add(pathValue.getPathField());
                                        }
                                    }
                                }
                                break;
                        }
                    }
                }
            }
            // ruleStr为空的情况：默认取最后一个step的a、b path和value
            else {
                // 校验点在报告行上(取最后一个step的a、b pathvalue)
                if (itemNo != null && documentNumber != null && itemNo.equals(documentNumber)) {
                    String newName=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                    DocumentAuditResultCheckpointRunsteps runstep=runstepsService.getIdRunste(documentNumber, pushTimes, checkpointId,newName);
                    DocumentAuditResultCheckpointPathvalue pathValue;
                    for (String s : parsePathStr(runstep.getAPath())) {
                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                        pathValue.setDocumentNumber(documentNumber);
                        pathValue.setPushTimes(pushTimes);
                        pathValue.setItemNo(itemNo);
                        pathValue.setCheckpointId(checkpointId);
                        pathValue.setItemKey("0");
                        pathValue.setTimes(0);
                        pathValue.setPathField(s);
                        if (Boolean.TRUE.equals(runstep.getAIsValue())) {
                            pathValue.setPathValue(runstep.getAPath());
                        } else {
                            pathValue.setPathValue(runstep.getAValue());
                        }
                        pathValue.setIsMarked(true);
                        pathValueList.add(pathValue);
                    }

                    for (String s : parsePathStr(runstep.getBPath())) {
                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                        pathValue.setDocumentNumber(documentNumber);
                        pathValue.setPushTimes(pushTimes);
                        pathValue.setItemNo(itemNo);
                        pathValue.setCheckpointId(checkpointId);
                        pathValue.setItemKey("1");
                        pathValue.setTimes(0);
                        pathValue.setPathField(s);
                        if (Boolean.TRUE.equals(runstep.getBIsValue())) {
                            pathValue.setPathValue(runstep.getBPath());
                        } else {
                            pathValue.setPathValue(runstep.getBValue());
                        }
                        pathValue.setIsMarked(true);
                        pathValueList.add(pathValue);
                    }
                }
                // 校验点在明细行上
                else {
                    // 找到所有的expenseLine 取出交易行数据, 作为不标红的数据
                    String newNameExpense =getDataTableNameByDocument(documentNumber,pushTimes,nameExpense);
                    DocumentAuditResultExpenseline parentValueExpenseline= expenselineService.getExpense(documentNumber,pushTimes,itemNo,newNameExpense);
                    if (parentValueExpenseline == null) {
                        throw new ServiceException(String.format("校验点对应的交易行[%s]未找到", itemNo));
                    }
                    String expenselineJsonStr = parentValueExpenseline.getExpenselineJson();
                    JSONObject expenselineJson = JSONObject.parseObject(expenselineJsonStr);
                    for (String k : expenselineJson.keySet()) {
                        String value = expenselineJson.getString(k);
                        if (StringUtils.isNotEmpty(value)) {
                            DocumentAuditResultCheckpointPathvalue pathValue = new DocumentAuditResultCheckpointPathvalue();
                            pathValue.setDocumentNumber(documentNumber);
                            pathValue.setPushTimes(pushTimes);
                            pathValue.setItemNo(itemNo);
                            pathValue.setCheckpointId(checkpointId);
                            pathValue.setItemKey("0");
                            pathValue.setTimes(0);
                            pathValue.setPathField(k);
                            pathValue.setPathValue(value);
                            // 处理字段是否标红
                            pathValue.setIsMarked(false);
                            pathValueList.add(pathValue);
                        }
                    }
                    // 找到bPath、bValue，标红，放在下面框中
                    String newName=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                    DocumentAuditResultCheckpointRunsteps runstep=runstepsService.getIdRunste(documentNumber, pushTimes, checkpointId,newName);
                    DocumentAuditResultCheckpointPathvalue pathValue;
                    for (String s : parsePathStr(runstep.getBPath())) {
                        pathValue = new DocumentAuditResultCheckpointPathvalue();
                        pathValue.setDocumentNumber(documentNumber);
                        pathValue.setPushTimes(pushTimes);
                        pathValue.setItemNo(itemNo);
                        pathValue.setCheckpointId(checkpointId);
                        pathValue.setItemKey("1");
                        pathValue.setTimes(0);
                        pathValue.setPathField(s);
                        if (Boolean.TRUE.equals(runstep.getAIsValue())) {
                            pathValue.setPathValue(runstep.getBPath());
                        } else {
                            pathValue.setPathValue(runstep.getBValue());
                        }
                        pathValue.setIsMarked(true);
                        pathValueList.add(pathValue);
                    }

                }
            }
            String newName=getDataTableNameByDocument(documentNumber,pushTimes,name);
            // 保存pathvalue
            pathvalueService.insertsaveBatch(pathValueList,newName);
            return "ok";
        } catch (Exception e) {
            log.error(String.format("\"%s\"的规则字符串\"%s\"解析异常, 原因:%s;", checkpoint == null ? "测试" : checkpoint.getCheckPoint(), ruleStr, e));
            return String.format("\"%s\"的规则字符串\"%s\"解析异常, 原因:%s;", checkpoint == null ? "测试" : checkpoint.getCheckPoint(), ruleStr, e);
        }
    }

    /**
     * 保存cvm2智能审核结果
     * @author kongjie
     */
//    @Transactional
    public Boolean saveAuditResult(String s3Url, JSONObject resJson){
        log.info("### 进入方法："+"saveAuditResult["+s3Url+"]");

        // 保存接口5的json日志
        WorkJsonLog focLog = new WorkJsonLog();
        focLog.setJsonType("5");
        // 收到的s3地址
        focLog.setJsonInText(s3Url);
        log.info("s3Url---:"+s3Url);
        if (StringUtils.isNotEmpty(s3Url)) {
            // 从s3下载报文 JSONObject
            R<FileInfoVO> cvmFileUrl = remoteFileService.getCvmFileUrl(s3Url, SecurityConstants.INNER);
            log.info("cvmFileUrl:"+cvmFileUrl);
            FileInfoVO s3JsonUrl = cvmFileUrl.getData();
            log.info("s3JsonUrl:"+s3JsonUrl);
            if (s3JsonUrl == null) {
                throw new ServiceException("获取S3规则结果报文异常！");
            }
            if (StringUtils.isEmpty(s3JsonUrl.getUrl())) {
                throw new ServiceException("获取S3规则结果报文异常且无法转换！");
            }
            byte[] jsonBytes = HttpUtil.downloadBytes(s3JsonUrl.getUrl());
            resJson = JSON.parseObject(jsonBytes);
        }

        //时间格式化转化器
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // 单据号
        String documentNumber = "";
        Integer pushTimes = null;
        // 单据头id
        String resultHeaderId = "";
        // 费用行id
        String expenseLineId = "";
        // 规则字符串
        String ruleStr = "";
        long startTime;
        long endTime;
        StringBuilder ruleStrErrorMsg = new StringBuilder();
        try {
            if (resJson.getBoolean("successful")) {
                JSONObject data = resJson.getJSONObject("data");
                if (data == null) {
                    throw new ServiceException("json结构异常，data不存在");
                }
                //整本是否通过
                Boolean allPass = resJson.getBoolean("all_pass");
                //审核交易行
                JSONArray runres = data.getJSONArray("runres");
                //单据header信息
                JSONObject testDate = data.getJSONObject("testDate");
                if (testDate == null) {
                    throw new ServiceException("json结构异常，testDate不存在");
                }
                JSONObject tems = testDate.getJSONObject("tems");
                if (tems == null) {
                    throw new ServiceException("json结构异常，tems不存在");
                }
                JSONObject header = tems.getJSONObject("headers");
                if (header == null) {
                    throw new ServiceException("json结构异常，header不存在");
                }
                //交易明细行
                JSONArray expenselines = tems.getJSONArray("expenselines");
                //ocr
                JSONObject ocr = testDate.getJSONObject("ocr");
                //attachments_url 附件地址键值对链表
                JSONArray attachmentsUrlList = testDate.getJSONArray("attachments_url");
                // 将附件地址信息装入Map中
                Map<String, String> attachUrlMap = new HashMap<>();
                if(attachmentsUrlList != null) {
                    for (int i = 0; i < attachmentsUrlList.size(); i++) {
                        JSONObject attachmentsUrl = attachmentsUrlList.getJSONObject(i);
                        Iterator<Map.Entry<String, Object>> it = attachmentsUrl.entrySet().iterator();
                        while (it.hasNext()) {
                            Map.Entry<String, Object> next = it.next();
                            // 将所有的附件-url存入Map中
                            String key = next.getKey();
                            attachUrlMap.put(key, (String) next.getValue());
                        }
                    }
                }

                /**
                 * (1)保存单据头信息
                 */
                startTime = System.currentTimeMillis();
                DocumentAuditResultHeader resultHeader = new DocumentAuditResultHeader();
                // 原始json
                resultHeader.setRawJson(JSON.toJSONString(header));
                // 单据号
                documentNumber = header.getString("reportid");
                // documentNumber对应单据(如果有多个，选取最新的单据)的pushTimes
                Epmpending rawEpmpending = epmpendingService.getByDocumentNumber(documentNumber);
                if (rawEpmpending != null) {
                    pushTimes = rawEpmpending.getPushTimes();
                } else {
                    throw new ServiceException("FOC任务池未接收到该单据");
                }
                focLog.setDocumentNumber(documentNumber);
                focLog.setPushTimes(pushTimes);
                Epmpending isTrueFlag=epmpendingService.getBillFalg(documentNumber,pushTimes);
                String isFlag=isTrueFlag.getBillFlag();
                if (!("1".equals(isFlag) || "2".equals(isFlag))) {
                    throw new ServiceException("BillFlag不符合要求，无法进行后续操作");
                }
                // 将整本是否通过写入epmpending的result_cvm2
                epmpendingService.setResultCvm2(documentNumber, pushTimes, allPass);
                resultHeader.setPushTimes(pushTimes);
                resultHeader.setDocumentId(documentNumber);
                resultHeader.setAllPass(allPass);
                resultHeader.setCompanyCode(header.getString("companyCode"));
                resultHeader.setDocumentDesc(header.getString("description"));
                resultHeader.setDepartment(header.getString("department"));
                resultHeader.setBusinessType(header.getString("businessType"));
                resultHeader.setCostCenter(header.getString("costCenter"));
                resultHeader.setBusinessId(header.getString("businessId"));
                resultHeader.setCreateBy(header.getString("createBy"));
                resultHeader.setApplicant(header.getString("applicant"));
                resultHeader.setApplicantLevel(header.getString("applicantLevel"));
                resultHeader.setCreateByContact(header.getString("createByContact"));
                if (!StringUtils.isEmpty(header.getString("verificationAmount"))) {
                    resultHeader.setVerificationAmount(new BigDecimal(header.getString("verificationAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("paymentAmount"))) {
                    resultHeader.setPaymentAmount(new BigDecimal(header.getString("paymentAmount")));
                }
                resultHeader.setCurrency(header.getString("currency"));
                resultHeader.setAttachmentPages(header.getString("attachmentPages"));
                if (!StringUtils.isEmpty(header.getString("invoiceAmount"))) {
                    resultHeader.setInvoiceAmount(new BigDecimal(header.getString("invoiceAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("deductionAmount"))) {
                    resultHeader.setDeductionAmount(new BigDecimal(header.getString("deductionAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("suspenseAmount"))) {
                    resultHeader.setSuspenseAmount(new BigDecimal(header.getString("suspenseAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("expectPayDate"))) {
                    resultHeader.setExpectPayDate(sdf.parse(header.getString("expectPayDate")));
                }
                if (!StringUtils.isEmpty(header.getString("reservedDeposit"))) {
                    resultHeader.setReservedDeposit(new BigDecimal(header.getString("reservedDeposit")));
                }
                if (!StringUtils.isEmpty(header.getString("depositDueDate"))) {
                    resultHeader.setDepositDueDate(sdf.parse(header.getString("depositDueDate")));
                }
                if (!StringUtils.isEmpty(header.getString("deductGsAmount"))) {
                    resultHeader.setDeductGsAmount(new BigDecimal(header.getString("deductGsAmount")));
                }
                resultHeader.setContractNo(header.getString("contractNo"));
                resultHeader.setBusinessIdOa(header.getString("businessIdOa"));
                resultHeader.setBusinessLine(header.getString("businessLine"));
                resultHeader.setOverDue(header.getString("overDue"));
                if (!StringUtils.isEmpty(header.getString("advLimit"))) {
                    resultHeader.setAdvLimit(new BigDecimal(header.getString("advLimit")));
                }
                resultHeader.setCreateByEmail(header.getString("createByEmail"));
                resultHeader.setReconYear(header.getString("reconYear"));
                resultHeader.setReconMonth(header.getString("reconMonth"));
                if (!StringUtils.isEmpty(header.getString("amount"))) {
                    resultHeader.setAmount(new BigDecimal(header.getString("amount")));
                }
                if (!StringUtils.isEmpty(header.getString("payComNum"))) {
                    resultHeader.setPayComNum(new BigDecimal(header.getString("payComNum")));
                }
                resultHeader.setVendorTxt(header.getString("vendorTxt"));
                resultHeader.setBank(header.getString("bank"));
                resultHeader.setCnaps(header.getString("cnaps"));
                resultHeader.setAccountName(header.getString("accountName"));
                resultHeader.setAccount(header.getString("account"));
                resultHeader.setAccountGroup(header.getString("accountGroup"));
                resultHeader.setBankComments(header.getString("bankComments"));
                resultHeader.setActvApplyNo(header.getString("actvApplyNo"));
                if (!StringUtils.isEmpty(header.getString("actvRectAmount"))) {
                    resultHeader.setActvRectAmount(new BigDecimal(header.getString("actvRectAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("actvBudgetAmount"))) {
                    resultHeader.setActvBudgetAmount(new BigDecimal(header.getString("actvBudgetAmount")));
                }
                resultHeader.setActvApplyNo(header.getString("rectApplyNo"));
                if (!StringUtils.isEmpty(header.getString("reimbAmount"))) {
                    resultHeader.setReimbAmount(new BigDecimal(header.getString("reimbAmount")));
                }
                resultHeader.setHasComplianceInvoice(header.getString("hasComplianceInvoice"));
                if (!StringUtils.isEmpty(header.getString("virtualInvoiceTaxAmount"))) {
                    resultHeader.setVirtualInvoiceTaxAmount(new BigDecimal(header.getString("virtualInvoiceTaxAmount")));
                }
                resultHeader.setActvSummary(header.getString("actvSummary"));
                resultHeader.setResourceRepFlag(header.getString("resourceRepFlag"));
                resultHeader.setPaymentTxt(header.getString("paymentTxt"));
                resultHeader.setPropPlanApplyNo(header.getString("propPlanApplyNo"));
                if (!StringUtils.isEmpty(header.getString("prepayAmount"))) {
                    resultHeader.setPrepayAmount(new BigDecimal(header.getString("prepayAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("prepayReimbAmount"))) {
                    resultHeader.setPrepayReimbAmount(new BigDecimal(header.getString("prepayReimbAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("verAmount"))) {
                    resultHeader.setVerAmount(new BigDecimal(header.getString("verAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("personalIncomeTaxAmount"))) {
                    resultHeader.setPersonalIncomeTaxAmount(new BigDecimal(header.getString("personalIncomeTaxAmount")));
                }
                resultHeader.setIsContractExpe(header.getString("isContractExpe"));
                if (!StringUtils.isEmpty(header.getString("deductAmount"))) {
                    resultHeader.setDeductAmount(new BigDecimal(header.getString("deductAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("payAmount"))) {
                    resultHeader.setPayAmount(new BigDecimal(header.getString("payAmount")));
                }
                resultHeader.setExpenseType(header.getString("expenseType"));
                if (!StringUtils.isEmpty(header.getString("applyPayAmt"))) {
                    resultHeader.setApplyPayAmt(new BigDecimal(header.getString("applyPayAmt")));
                }
                if (!StringUtils.isEmpty(header.getString("alreadyAmt"))) {
                    resultHeader.setAlreadyAmt(new BigDecimal(header.getString("alreadyAmt")));
                }
                if (!StringUtils.isEmpty(header.getString("currentPayAmt"))) {
                    resultHeader.setCurrentPayAmt(new BigDecimal(header.getString("currentPayAmt")));
                }
                resultHeader.setIsUsedFw(header.getString("isUsedFw"));
                resultHeader.setSalesCategoryId(header.getString("salesCategoryId"));
                if (!StringUtils.isEmpty(header.getString("checkAmount"))) {
                    resultHeader.setCheckAmount(new BigDecimal(header.getString("checkAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("canpayAmount"))) {
                    resultHeader.setCanpayAmount(new BigDecimal(header.getString("canpayAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("woPrepayAmount"))) {
                    resultHeader.setWoPrepayAmount(new BigDecimal(header.getString("woPrepayAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("undtkAmountA"))) {
                    resultHeader.setUndtkAmountA(new BigDecimal(header.getString("undtkAmountA")));
                }
                if (!StringUtils.isEmpty(header.getString("undtkAmountB"))) {
                    resultHeader.setUndtkAmountB(new BigDecimal(header.getString("undtkAmountB")));
                }
                if (!StringUtils.isEmpty(header.getString("undtkTaxAmountA"))) {
                    resultHeader.setUndtkTaxAmountA(new BigDecimal(header.getString("undtkTaxAmountA")));
                }
                resultHeader.setBudgetCost(header.getString("budgetCost"));
                resultHeader.setYear(header.getString("year"));
                resultHeader.setMonth(header.getString("month"));
                if (!StringUtils.isEmpty(header.getString("thisMInssueAmount"))) {
                    resultHeader.setThisMInssueAmount(new BigDecimal(header.getString("thisMInssueAmount")));
                }
                resultHeader.setKmisPrePayNo(header.getString("KmisPrePayNo"));
                resultHeader.setKschl(header.getString("kschl"));
                resultHeader.setVendor(header.getString("vendor"));
                if (!StringUtils.isEmpty(header.getString("expectPayAmount"))) {
                    resultHeader.setExpectPayAmount(new BigDecimal(header.getString("expectPayAmount")));
                }
                if (!StringUtils.isEmpty(header.getString("outstandAmount"))) {
                    resultHeader.setOutstandAmount(new BigDecimal(header.getString("outstandAmount")));
                }
                resultHeader.setPoPropertyTxt(header.getString("poPropertyTxt"));
                resultHeader.setTradePropertyTxt(header.getString("tradePropertyTxt"));
                resultHeader.setCostType(header.getString("costType"));
                resultHeader.setInvoiceVendorContact(header.getString("invoiceVendorContact"));
                if (!StringUtils.isEmpty(header.getString("acctdate"))) {
                    resultHeader.setAcctdate(sdf.parse(header.getString("acctdate")));
                }
                if (!StringUtils.isEmpty(header.getString("payTotalAmount"))) {
                    resultHeader.setPayTotalAmount(new BigDecimal(header.getString("payTotalAmount")));
                }
                resultHeader.setLaborSysId(header.getString("laborSysID"));
                // 若uk相同，则不允许插入
                if (documentAuditResultHeaderService.isAlreadyExists(documentNumber, pushTimes)) {
                    Epmpending epmpending = epmpendingService.getByDocumentNumber(documentNumber, pushTimes);
                    String newName=getDataTableNameByDocument(documentNumber,pushTimes,name);
                    String newNameStep=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                    String newNameExpense=getDataTableNameByDocument(documentNumber,pushTimes,nameExpense);
                    // bill_flag < 3则允许覆盖
                    if (Integer.parseInt(epmpending.getBillFlag()) < 3){
                        // 清除审核结果相关所有表
                        deleteAuditRecords(documentNumber, pushTimes,newName,newNameStep,newNameExpense);
                    } else {
                        // bill_flag >= 4，则不允许插入
                        throw new ServiceException(String.format("[单据号=%s;推送伦次=%s;]已接收过审核结果，不得重复接收", documentNumber, pushTimes));
                    }
                }
                documentAuditResultHeaderService.save(resultHeader);
                // 单据头id
                resultHeaderId = resultHeader.getId();
                endTime = System.currentTimeMillis();
                log.info("(1)header ok,耗时:"+(endTime-startTime)/1000.0);

                // runres
                startTime = System.currentTimeMillis();
                if (runres != null) {
                    for (int i = 0; i < runres.size(); i++) {
                        JSONObject runre = runres.getJSONObject(i);
                        JSONArray rules = runre.getJSONArray("rules");
                        String itemNo = runre.getString("ItemNo");
                        String reportKey = runre.getString("reportKey");
                        // 从rules列表中取出规则信息（项目、校验点）
                        Set<DocumentAuditRule> ruleNamesSet = new HashSet<>();
                        for (int j = 0; j < rules.size(); j++) {
                            JSONObject rule = rules.getJSONObject(j);
                            //3 rulename
                            String rulename = rule.getString("rulename");
                            String describe = rule.getString("describe");   // '项目'字段
                            String contrast = rule.getString("contrast");   // '校验点'字段
                            String sortKey = rule.getString("reference");   // '排序key'字段
                            JSONObject code = rule.getJSONObject("code");
                            if (code != null && (rulename != null)) {
                                for (String key : code.keySet()) {
                                    if (!(code.get(key) instanceof List)) {
                                        JSONObject codeData = code.getJSONObject(key);
                                        if (codeData != null) { //只取code中存在的
                                            ruleNamesSet.add(new DocumentAuditRule(getRuleName(rulename, rule.getString("scene_name_safe")), rulename, describe, contrast, sortKey));
                                        }
                                    }
                                }
                            }
                        }
                        /**
                         * （2）保存校验点
                         */
                        for (DocumentAuditRule rule : ruleNamesSet) {
                            // 获取不含场景名的ruleName
                            String describe = rule.getDescribe();
                            String contrast = rule.getContrast();
                            //排序键1、2
                            String sortKey = rule.getSortKey();
                            JSONObject ruleRes = runre.getJSONObject(rule.getRuleName());
                            if (ruleRes != null) {
                                DocumentAuditResultExpenselineCheckpoint checkpoint = new DocumentAuditResultExpenselineCheckpoint();
                                checkpoint.setPushTimes(pushTimes);
                                // 单据号
                                checkpoint.setDocumentId(reportKey);
                                // 校验点号
                                checkpoint.setItemNo(itemNo);
                                // 校验点名称
                                checkpoint.setCheckPoint(contrast);
                                // 项目
                                checkpoint.setCheckProject(describe);
                                // 排序键
                                if (StringUtils.isNotEmpty(sortKey) && sortKey.length()==6){
                                    checkpoint.setSortKeyOne(sortKey.substring(0,3));
                                    checkpoint.setSortKeyTwo(sortKey.substring(3,6));
                                }
                                //runstepsdata
                                if (ruleRes.getJSONObject("runstepsdata") != null) {
                                    String runstepsdata = ruleRes.getJSONObject("runstepsdata").toString();
                                    checkpoint.setRunstepsdata(runstepsdata);
                                }
                                // 当successful==false且有errmsg时，才判定为未通过
                                //未通过的逻辑
                                if (!ruleRes.getBoolean("successful") && !StringUtils.isEmpty(ruleRes.getString("errmsg"))) {
                                    checkpoint.setCheckResult(0L);
                                    checkpoint.setIsPass(0L);
                                    checkpoint.setErrMsg(ruleRes.getString("errmsg"));
                                }
                                //通过的逻辑
                                else {
                                    checkpoint.setCheckResult(1L);
                                    checkpoint.setIsPass(1L);
                                    checkpoint.setErrMsg(null);
                                }
                                // 规则字符串
                                ruleStr = ruleRes.getString("errType");
                                if (StringUtils.isNotEmpty(ruleStr)) {
                                    checkpoint.setRuleStr(ruleStr);
                                }
                                expenselineCheckpointService.save(checkpoint);
                                // 存储stepsDetails
                                JSONObject stepsDetails = ruleRes.getJSONObject("stepsDetails");
                                Set<String> keySet = stepsDetails.keySet();
                                List<DocumentAuditResultCheckpointRunsteps> runstepsList = new ArrayList<>();
                                if (!keySet.isEmpty()) {
                                    for (String k : keySet) {
                                        DocumentAuditResultCheckpointRunsteps runsteps = new DocumentAuditResultCheckpointRunsteps();
                                        runsteps.setPushTimes(pushTimes);
                                        runsteps.setCheckpointId(checkpoint.getId());
                                        runsteps.setDocumentNumber(reportKey);
                                        runsteps.setRunStepsNo(k);
                                        JSONObject v = stepsDetails.getJSONObject(k);
                                        if (v != null) {
                                            if (StringUtils.isNotEmpty(v.getString("operator"))) {
                                                runsteps.setOperator(v.getString("operator"));
                                            }
                                            if (StringUtils.isNotEmpty(v.getString("aPath"))) {
                                                runsteps.setAPath(v.getString("aPath"));
                                            }
                                            if (v.getBoolean("aIsValue") != null) {
                                                runsteps.setAIsValue(v.getBoolean("aIsValue"));
                                            }
                                            if (StringUtils.isNotEmpty(v.getString("aValue"))) {
                                                runsteps.setAValue(v.getString("aValue"));
                                            }
                                            if (StringUtils.isNotEmpty(v.getString("bPath"))) {
                                                runsteps.setBPath(v.getString("bPath"));
                                            }
                                            if (v.getBoolean("bIsValue") != null) {
                                                runsteps.setBIsValue(v.getBoolean("bIsValue"));
                                            }
                                            if (StringUtils.isNotEmpty(v.getString("bValue"))) {
                                                runsteps.setBValue(v.getString("bValue"));
                                            }
                                            Object resultValue = v.get("resultValue");
                                            if (resultValue != null) {
                                                runsteps.setResultValue(JSON.toJSONString(resultValue));
                                            }

                                        }
                                        runstepsList.add(runsteps);
                                    }
                                    String newName=getDataTableNameByDocument(documentNumber,pushTimes,nameStep);
                                    // 保存stepDetails
                                    runstepsService.insertsaveBatch(runstepsList,newName);
//                                    runstepsService.saveBatch(runstepsList);
                                }

                                // 保存校验点与附件的关联信息
                                JSONArray refdocs = ruleRes.getJSONArray("refdocs");
                                for (int k = 0; k < refdocs.size(); k++) {
                                    // refdocs列表不为空串时才插入
                                    if (StringUtils.isNotEmpty(refdocs.getString(k))) {
                                        DocumentAuditResultExpenselineOcrLink link = new DocumentAuditResultExpenselineOcrLink();
                                        //单据号
                                        link.setDocumentId(reportKey);
                                        //校验点的主键
                                        link.setCheckpointId(checkpoint.getId());
                                        //附件名称（将最后的"-0"去掉）
                                        String invoiceName = refdocs.getString(k);
                                        link.setInvoiceName(invoiceName.substring(0, invoiceName.lastIndexOf('-')));
                                        link.setPushTimes(pushTimes);
                                        ocrLinkService.save(link);
                                    }
                                }
                            }
                        }
                    }
                    endTime = System.currentTimeMillis();
                    log.info("(2)校验点 ok,耗时:"+(endTime-startTime)/1000.0);
                }

                /**
                 * （3）费用行信息 expenselines
                 */
                startTime = System.currentTimeMillis();
                List<DocumentAuditResultExpenseline> expenselineList = new ArrayList<>();
                // 是否是每刻单据
                boolean isMaycur = false;
                if (SystemIdConstants.MAYCUR.equals(rawEpmpending.getSource())){
                    isMaycur = true;
                }
                long sortNo = 1L;
                for (int i = 0; i < expenselines.size(); i++) {
                    JSONObject lineObj = expenselines.getJSONObject(i);
                    DocumentAuditResultExpenseline expenseline = new DocumentAuditResultExpenseline();
                    expenseline.setPushTimes(pushTimes);
                    expenseline.setDocumentId(lineObj.getString("reportid"));
                    expenseline.setItemNo(lineObj.getString("ItemNo"));
                    /**
                     * 排序键设置 每刻：报告行在上，其他不管；EPM：报告行在上，按照seqNo来排序
                     */
                    if (isMaycur){
                        // 报告行
                        if (documentNumber.equals(expenseline.getItemNo())){
                            expenseline.setSortKey(0L);
                        }
                        // 明细行
                        else{
                            expenseline.setSortKey(sortNo);
                            sortNo++;
                        }
                    }else{
                        // 报告行
                        if (documentNumber.equals(expenseline.getItemNo())){
                            expenseline.setSortKey(0L);
                        }
                        // 明细行
                        else {
                            expenseline.setSortKey(lineObj.getLong("seqNo"));
                        }
                    }
                    expenseline.setExpenseType(lineObj.getString("ExpenseType"));
                    if (!StringUtils.isEmpty(lineObj.getString("InvoiceAmount"))) {
                        expenseline.setInvoiceAmount(new BigDecimal(lineObj.getString("InvoiceAmount")));
                    }
                    expenseline.setCostType(lineObj.getString("costType"));
                    expenseline.setCostSubType(lineObj.getString("costSubType"));
                    expenseline.setCostTypeTxt(lineObj.getString("costTypeTxt"));
                    expenseline.setCostSubTypeTxt(lineObj.getString("costSubTypeTxt"));
                    //description: 项目字段
                    expenseline.setDescription(lineObj.getString("description"));
                    if (!StringUtils.isEmpty(lineObj.getString("domesticAmount"))) {
                        expenseline.setDomesticAmount(new BigDecimal(lineObj.getString("domesticAmount")));
                    }
                    expenseline.setTaxRate(lineObj.getString("taxRate"));
                    if (!StringUtils.isEmpty(lineObj.getString("amountNoTax"))) {
                        expenseline.setAmountNoTax(new BigDecimal(lineObj.getString("amountNoTax")));
                    }
                    if (!StringUtils.isEmpty(lineObj.getString("tax"))) {
                        expenseline.setTax(new BigDecimal(lineObj.getString("tax")));
                    }
                    expenseline.setCarAndTeleStand(lineObj.getString("carAndTeleStand"));
                    expenseline.setChargeToTxt(lineObj.getString("chargeToTxt"));
                    expenseline.setCostCenter(lineObj.getString("costCenter"));
                    expenseline.setCostCenterTxt(lineObj.getString("costCenterTxt"));
                    expenseline.setBudgetItem(lineObj.getString("budgetItem"));
                    if (!StringUtils.isEmpty(lineObj.getString("chargeDate"))) {
                        expenseline.setChargeDate(sdf.parse(lineObj.getString("chargeDate")));
                    }
                    expenseline.setInternalOrderId(lineObj.getString("internalOrderId"));
                    expenseline.setInternalOrder(lineObj.getString("internalOrder"));
                    expenseline.setAdvApplicationId(lineObj.getString("advApplicationId"));
                    expenseline.setAdvBusinessType(lineObj.getString("advBusinessType"));
                    if (!StringUtils.isEmpty(lineObj.getString("applyDate"))) {
                        expenseline.setApplyDate(sdf.parse(lineObj.getString("applyDate")));
                    }
                    if (!StringUtils.isEmpty(lineObj.getString("applyAmount"))) {
                        expenseline.setApplyAmount(new BigDecimal(lineObj.getString("applyAmount")));
                    }
                    expenseline.setCarNumber(lineObj.getString("carNumber"));
                    expenseline.setHasAssetNo(lineObj.getString("hasAssetNo"));
                    expenseline.setAssetNo(lineObj.getString("assetNo"));
                    expenseline.setAssetTxt(lineObj.getString("assetTxt"));
                    expenseline.setCustomer(lineObj.getString("customer"));
                    expenseline.setProcessId(lineObj.getString("processId"));
                    expenseline.setProcType(lineObj.getString("procType"));
                    expenseline.setExpenselineJson(JSON.toJSONString(lineObj));
                    expenselineList.add(expenseline);
                    // 更新与该费用行相关的校验点的expense_sort_key
                    LambdaUpdateWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                    checkpointLambdaUpdateWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                            .eq(DocumentAuditResultExpenselineCheckpoint::getItemNo, expenseline.getItemNo())
                            .set(DocumentAuditResultExpenselineCheckpoint::getExpenseSortKey, expenseline.getSortKey());
                    checkpointService.update(checkpointLambdaUpdateWrapper);
                }
                String newNameExpense =getDataTableNameByDocument(documentNumber,pushTimes,nameExpense);
                expenselineService.insertsaveBatch(expenselineList,newNameExpense);
//                expenselineService.saveBatch(expenselineList);
                endTime = System.currentTimeMillis();
                log.info("(3)费用行 ok,耗时:"+(endTime-startTime)/1000.0);

                /**
                 * （4）ocr主数据和ocr明细数据
                 */
                if (ocr != null) {
                    startTime = System.currentTimeMillis();
                    for (String ocrKey : ocr.keySet()) {
                        String currentUrl = "";
                        for (String k : attachUrlMap.keySet()) {
                            if (ocrKey.contains(k)) {
                                // 找到了该附件的链接
                                currentUrl = attachUrlMap.get(k);
                                break;
                            }
                        }
                        DocumentAuditResultOcr resultOcr = new DocumentAuditResultOcr();
                        resultOcr.setPushTimes(pushTimes);
                        JSONObject ocrValue = ocr.getJSONObject(ocrKey);
                        // 预防json中不存在
                        if (ocrValue == null) {
                            continue;
                        }
                        JSONArray subMsgs = ocrValue.getJSONObject("data").getJSONArray("subMsgs");
                        // 预防json中不存在
                        if (subMsgs == null) {
                            continue;
                        }
                        JSONObject subMsg = subMsgs.getJSONObject(0);
                        // 预防json中不存在
                        if (subMsg == null) {
                            continue;
                        }
                        JSONObject result = subMsg.getJSONObject("result");
                        // 预防json中不存在
                        if (result == null) {
                            continue;
                        }
                        JSONObject ocrData = result.getJSONObject("data");
                        // 预防json中不存在
                        if (ocrData == null) {
                            continue;
                        }
                        String ocrType = result.getString("type");
                        // 预防json中不存在
                        if (ocrType == null) {
                            continue;
                        }
                        String cropFile = result.getString("crop_file");
                        // ocr结构化数据的原始报文
                        resultOcr.setOcrDataJson(JSON.toJSONString(ocrData));
                        //装配字段
                        resultOcr.setInvoiceName(ocrKey);
                        //附件地址
                        resultOcr.setFileUrl(currentUrl);
                        resultOcr.setBusinessId(documentNumber);
                        // 附件类别
                        resultOcr.setType(StringUtils.isEmpty(ocrTypeMap.get(ocrType)) ? ocrType : ocrTypeMap.get(ocrType));
                        switch (resultOcr.getType()){
                            // 发票解析
                            case "发票":
                                // 含税金额
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_amountWithTax"))) {
                                    resultOcr.setAmountWithTax(new BigDecimal(ocrData.getString("invoice_amountWithTax")));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_totalPriceAndTax"))) {
                                    resultOcr.setAmountWithTax(new BigDecimal(ocrData.getString("invoice_totalPriceAndTax")));
                                }
                                // 不含税金额
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_amountWithoutTax"))) {
                                    resultOcr.setAmountWithoutTax(new BigDecimal(ocrData.getString("invoice_amountWithoutTax")));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_totalPriceAmount"))) {
                                    resultOcr.setAmountWithoutTax(new BigDecimal(ocrData.getString("invoice_totalPriceAmount")));
                                }
                                // 税额
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_taxAmount"))) {
                                    resultOcr.setTaxAmount(new BigDecimal(ocrData.getString("invoice_taxAmount")));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_totalTaxAmount"))) {
                                    resultOcr.setTaxAmount(new BigDecimal(ocrData.getString("invoice_totalTaxAmount")));
                                }
                                //销方名称
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_sellerName"))) {
                                    resultOcr.setSellerName(ocrData.getString("invoice_sellerName"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_supplierName"))) {
                                    resultOcr.setSellerName(ocrData.getString("invoice_supplierName"));
                                }
                                // 销方税号
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_sellerTaxNo"))) {
                                    resultOcr.setSellerTaxNumber(ocrData.getString("invoice_sellerTaxNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_supplierTaxNumber"))) {
                                    resultOcr.setSellerTaxNumber(ocrData.getString("invoice_supplierTaxNumber"));
                                }
                                // 销方联系方式[地址电话]
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_sellerAddrTel"))) {
                                    resultOcr.setSellerContactInfo(ocrData.getString("invoice_sellerAddrTel"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_supplierAddress"))) {
                                    resultOcr.setSellerContactInfo(ocrData.getString("invoice_supplierAddress"));
                                }
                                // 销方开户行
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_sellerBankNameAcco"))) {
                                    resultOcr.setSellerBankAccountInfo(ocrData.getString("invoice_sellerBankNameAcco"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_supplierAccount"))) {
                                    resultOcr.setSellerBankAccountInfo(ocrData.getString("invoice_supplierAccount"));
                                }
                                // 购方名称
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_purchaserName"))) {
                                    resultOcr.setPurchaserName(ocrData.getString("invoice_purchaserName"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_buyerName"))) {
                                    resultOcr.setPurchaserName(ocrData.getString("invoice_buyerName"));
                                }
                                // 购方税号
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_purchaserTaxNo"))) {
                                    resultOcr.setPurchaserTaxNumber(ocrData.getString("invoice_purchaserTaxNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_buyerTaxNumber"))) {
                                    resultOcr.setPurchaserTaxNumber(ocrData.getString("invoice_buyerTaxNumber"));
                                }
                                // 购方联系方式
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_purchaserAddrTel"))) {
                                    resultOcr.setPurchaserContactInfo(ocrData.getString("invoice_purchaserAddrTel"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_buyerAddressPhone"))) {
                                    resultOcr.setPurchaserContactInfo(ocrData.getString("invoice_buyerAddressPhone"));
                                }
                                // 购方开户行
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_purchaserBankNameAcco"))) {
                                    resultOcr.setPurchaserBankAccountInfo(ocrData.getString("invoice_purchaserBankNameAcco"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_buyerAccount"))) {
                                    resultOcr.setPurchaserBankAccountInfo(ocrData.getString("invoice_buyerAccount"));
                                }
                                // 开票日期
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_paperDrewDate"))) {
                                    resultOcr.setInvoiceDate((ocrData.getString("invoice_paperDrewDate")));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_issueDate"))) {
                                    resultOcr.setInvoiceDate((ocrData.getString("invoice_issueDate")));
                                }
                                // 校验状态
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_checkStatus"))) {
                                    resultOcr.setCheckStatus(ocrData.getString("invoice_checkStatus"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_validateStatusDesc"))) {
                                    resultOcr.setCheckStatus(ocrData.getString("invoice_validateStatusDesc"));
                                }
                                // 发票号码
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_invoiceNo"))) {
                                    resultOcr.setInvoiceNo(ocrData.getString("invoice_invoiceNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_invoiceNumber"))) {
                                    resultOcr.setInvoiceNo(ocrData.getString("invoice_invoiceNumber"));
                                }
                                // 发票代码
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_invoiceCode"))) {
                                    resultOcr.setInvoiceCode(ocrData.getString("invoice_invoiceCode"));
                                }
                                // 发票类型
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_invoiceType"))) {
                                    resultOcr.setInvoiceType(ocrData.getString("invoice_invoiceType"));
                                }
                                // 以下暂无用到
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_dqCode"))) {
                                    resultOcr.setDqCode(ocrData.getString("invoice_dqCode"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_dqName"))) {
                                    resultOcr.setDqName(ocrData.getString("invoice_dqName"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_InvoiceSheet"))) {
                                    resultOcr.setInvoiceSheet(ocrData.getString("invoice_InvoiceSheet"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_invoiceUrl"))) {
                                    resultOcr.setInvoiceUrl(ocrData.getString("invoice_invoiceUrl"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_taxRate"))) {
                                    resultOcr.setTaxRate(ocrData.getString("invoice_taxRate"));
                                }
                                // 账单月
                                if (!StringUtils.isEmpty(ocrData.getString("invoice_账单月"))) {
                                    resultOcr.setInvoiceAccDate(ocrData.getString("invoice_账单月"));
                                }
                                resultOcr.setCropFileUrl(cropFile);
                                ocrService.save(resultOcr);
                                String resultOcrId = resultOcr.getId();
                                JSONArray invoiceDetails = ocrData.getJSONArray("invoice_items");
                                // ocrdetail
                                if (invoiceDetails != null) {
                                    for (int i = 0; i < invoiceDetails.size(); i++) {
                                        JSONObject detailJson = invoiceDetails.getJSONObject(i);
                                        DocumentAuditResultOcrdetail ocrdetail = new DocumentAuditResultOcrdetail();
                                        ocrdetail.setDocumentNumber(documentNumber);
                                        ocrdetail.setPushTimes(pushTimes);
                                        ocrdetail.setOcrId(resultOcrId);
                                        if (!StringUtils.isEmpty(detailJson.getString("amountNoTax"))) {
                                            ocrdetail.setAmountNoTax(new BigDecimal(detailJson.getString("amountNoTax")));
                                        }
                                        // 含税金额
                                        if (!StringUtils.isEmpty(detailJson.getString("amountWithTax"))) {
                                            ocrdetail.setAmountWithTax(new BigDecimal(detailJson.getString("amountWithTax")));
                                        }
                                        if (!StringUtils.isEmpty(detailJson.getString("priceAmount"))) {
                                            ocrdetail.setAmountWithTax(new BigDecimal(detailJson.getString("priceAmount")));
                                        }
                                        // 名称
                                        if (!StringUtils.isEmpty(ocrData.getString("cargoName"))) {
                                            ocrdetail.setCargoName(detailJson.getString("cargoName"));
                                        }
                                        if (!StringUtils.isEmpty(ocrData.getString("name"))) {
                                            ocrdetail.setCargoName(detailJson.getString("name"));
                                        }

                                        if (!StringUtils.isEmpty(detailJson.getString("quantity"))) {
                                            ocrdetail.setQuantity((detailJson.getString("quantity")));
                                        }
                                        if (!StringUtils.isEmpty(detailJson.getString("num"))) {
                                            ocrdetail.setQuantity((detailJson.getString("num")));
                                        }
                                        if (!StringUtils.isEmpty(ocrData.getString("quantityUnit"))) {
                                            ocrdetail.setQuantityUnit(detailJson.getString("quantityUnit"));
                                        }
                                        if (!StringUtils.isEmpty(ocrData.getString("unit"))) {
                                            ocrdetail.setQuantityUnit(detailJson.getString("unit"));
                                        }
                                        if (!StringUtils.isEmpty(detailJson.getString("taxAmount"))) {
                                            ocrdetail.setTaxAmount(new BigDecimal(detailJson.getString("taxAmount")));
                                        }
                                        ocrdetail.setTaxRate(detailJson.getString("taxRate"));
                                        ocrdetailService.save(ocrdetail);
                                    }
                                }
                                break;
                            // 保单解析
                            case "保单":
                                if (!StringUtils.isEmpty(ocrData.getString("保单_insureType"))) {
                                    resultOcr.setInsureInsuretype(ocrData.getString("保单_insureType"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_carNo"))) {
                                    resultOcr.setInsureCarno(ocrData.getString("保单_carNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_vehicleTaxAmount"))) {
                                    resultOcr.setInsureVehicletaxamount(ocrData.getString("保单_vehicleTaxAmount"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_insurancePremium"))) {
                                    resultOcr.setInsureInsurancepremium(ocrData.getString("保单_insurancePremium"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_isEnglish"))) {
                                    resultOcr.setInsureIsenglish(ocrData.getString("保单_isEnglish"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_insured"))) {
                                    resultOcr.setInsureInsured(ocrData.getString("保单_insured"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_insurer"))) {
                                    resultOcr.setInsureInsurer(ocrData.getString("保单_insurer"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_isSeal"))) {
                                    resultOcr.setInsureIsseal(ocrData.getString("保单_isSeal"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("保单_sealName"))) {
                                    resultOcr.setInsureSealname(ocrData.getString("保单_sealName"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("保单_content"))) {
//                                    resultOcr.setInsureContent(ocrData.getString("保单_content"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 收费通知解析
                            case "收费通知":
                                if (!StringUtils.isEmpty(ocrData.getString("收费通知_totalFeeNotePrice"))) {
                                    resultOcr.setChargeTotalfeenoteprice(ocrData.getString("收费通知_totalFeeNotePrice"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("收费通知_payer"))) {
                                    resultOcr.setChargePayer(ocrData.getString("收费通知_payer"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("收费通知_isSeal"))) {
                                    resultOcr.setChargeIsseal(ocrData.getString("收费通知_isSeal"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("收费通知_sealName"))) {
                                    resultOcr.setChargeSealname(ocrData.getString("收费通知_sealName"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("收费通知_content"))) {
//                                    resultOcr.setChargeContent(ocrData.getString("收费通知_content"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 检测报告解析
                            case "检测报告":
                                if (!StringUtils.isEmpty(ocrData.getString("检测报告_principal"))) {
                                    resultOcr.setDetectionPrincipal(ocrData.getString("检测报告_principal"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("检测报告_item"))) {
                                    resultOcr.setDetectionItem(ocrData.getString("检测报告_item"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("检测报告_isSeal"))) {
                                    resultOcr.setDetectionIsseal(ocrData.getString("检测报告_isSeal"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("检测报告_sealName"))) {
                                    resultOcr.setDetectionSealname(ocrData.getString("检测报告_sealName"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("检测报告_content"))) {
//                                    resultOcr.setDetectionContent(ocrData.getString("检测报告_content"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 行程单解析
                            case "行程单":
//                                if (!StringUtils.isEmpty(ocrData.getString("行程单_content"))) {
//                                    resultOcr.setTravelContent(ocrData.getString("行程单_content"));
//                                }
                                if (!StringUtils.isEmpty(ocrData.getString("行程单_totalCarFee"))) {
                                    resultOcr.setTravelTotalcarfee(ocrData.getString("行程单_totalCarFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("行程单_startDate"))) {
                                    resultOcr.setTravelStartdate(ocrData.getString("行程单_startDate"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("行程单_endDate"))) {
                                    resultOcr.setTravelEnddate(ocrData.getString("行程单_endDate"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("行程单_carType"))) {
                                    resultOcr.setTravelCartype(ocrData.getString("行程单_carType"));
                                }
                                ocrService.save(resultOcr);
                                break;
                            // 车辆维修清单解析
                            case "车辆维修清单":
                                if (!StringUtils.isEmpty(ocrData.getString("车辆维修清单_carNoService"))) {
                                    resultOcr.setRepairCarnoservice(ocrData.getString("车辆维修清单_carNoService"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆维修清单_totaCarServiceFee"))) {
                                    resultOcr.setRepairTotacarservicefee(ocrData.getString("车辆维修清单_totaCarServiceFee"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("车辆维修清单_content"))) {
//                                    resultOcr.setRepairContent(ocrData.getString("车辆维修清单_content"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 车辆行驶记录单解析
                            case "车辆行驶记录单":
//                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_content"))) {
//                                    resultOcr.setDriveContent(ocrData.getString("车辆行驶记录单_content"));
//                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_user"))) {
                                    resultOcr.setDriveUser(ocrData.getString("车辆行驶记录单_user"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_NoOfCarTripMonth"))) {
                                    resultOcr.setDriveNoofcartripmonth(ocrData.getString("车辆行驶记录单_NoOfCarTripMonth"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_carTripMonth"))) {
                                    resultOcr.setDriveCartripmonth(ocrData.getString("车辆行驶记录单_carTripMonth"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isSameCarNo"))) {
                                    resultOcr.setDriveIssamecarno(ocrData.getString("车辆行驶记录单_isSameCarNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_carNo"))) {
                                    resultOcr.setDriveCarno(ocrData.getString("车辆行驶记录单_carNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_totalParkFee"))) {
                                    resultOcr.setDriveTotalparkfee(ocrData.getString("车辆行驶记录单_totalParkFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_totalTollFee"))) {
                                    resultOcr.setDriveTotaltollfee(ocrData.getString("车辆行驶记录单_totalTollFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_totalFuelFee"))) {
                                    resultOcr.setDriveTotalfuelfee(ocrData.getString("车辆行驶记录单_totalFuelFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_totalRentFee"))) {
                                    resultOcr.setDriveTotalrentfee(ocrData.getString("车辆行驶记录单_totalRentFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isManagerSignature"))) {
                                    resultOcr.setDriveIsmanagersignature(ocrData.getString("车辆行驶记录单_isManagerSignature"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isHRSignature"))) {
                                    resultOcr.setDriveIshrsignature(ocrData.getString("车辆行驶记录单_isHRSignature"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isHeadSignature"))) {
                                    resultOcr.setDriveIsheadsignature(ocrData.getString("车辆行驶记录单_isHeadSignature"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isTypeAllowance"))) {
                                    resultOcr.setDriveIstypeallowance(ocrData.getString("车辆行驶记录单_isTypeAllowance"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("车辆行驶记录单_isContentAllowance"))) {
//                                    resultOcr.setDriveIscontentallowance(ocrData.getString("车辆行驶记录单_isContentAllowance"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 通行费电子票据汇总单解析
                            case "通行费电子票据汇总单":
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_carTripMonth"))) {
                                    resultOcr.setTollCartripmonth(ocrData.getString("通行费电子票据汇总单_carTripMonth"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_user"))) {
                                    resultOcr.setTollUser(ocrData.getString("通行费电子票据汇总单_user"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_carNo"))) {
                                    resultOcr.setTollCarno(ocrData.getString("通行费电子票据汇总单_carNo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_totalFee"))) {
                                    resultOcr.setTollTotalfee(ocrData.getString("通行费电子票据汇总单_totalFee"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_补录辅助通行明细"))) {
                                    resultOcr.setTollAddDetail(ocrData.getString("通行费电子票据汇总单_补录辅助通行明细"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_补录辅助通行明细"))) {
                                    resultOcr.setTollAddDetail(ocrData.getString("通行费电子票据汇总单_补录辅助通行明细"));
                                }
//                                if (!StringUtils.isEmpty(ocrData.getString("通行费电子票据汇总单_content"))) {
//                                    resultOcr.setTollContent(ocrData.getString("通行费电子票据汇总单_content"));
//                                }
                                ocrService.save(resultOcr);
                                break;
                            // 酒店住宿水单解析
                            case "酒店住宿水单":
//                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_content"))) {
//                                    resultOcr.setHotelContent(ocrData.getString("酒店住宿水单_content"));
//                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_checkInDate"))) {
                                    resultOcr.setHotelCheckindate(ocrData.getString("酒店住宿水单_checkInDate"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_checkOutDate"))) {
                                    resultOcr.setHotelCheckoutdate(ocrData.getString("酒店住宿水单_checkOutDate"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_customerNameOne"))) {
                                    resultOcr.setHotelCustomernameone(ocrData.getString("酒店住宿水单_customerNameOne"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_customerNameTwo"))) {
                                    resultOcr.setHotelCustomernametwo(ocrData.getString("酒店住宿水单_customerNameTwo"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_roomAmount"))) {
                                    resultOcr.setHotelRoomamount(ocrData.getString("酒店住宿水单_roomAmount"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_amount"))) {
                                    resultOcr.setHotelAmount(ocrData.getString("酒店住宿水单_amount"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_isBreakfast"))) {
                                    resultOcr.setHotelIsbreakfast(ocrData.getString("酒店住宿水单_isBreakfast"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_isScreenPrint"))) {
                                    resultOcr.setHotelIsscreenprint(ocrData.getString("酒店住宿水单_isScreenPrint"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("酒店住宿水单_isSeal"))) {
                                    resultOcr.setHotelIsseal(ocrData.getString("酒店住宿水单_isSeal"));
                                }
                                ocrService.save(resultOcr);
                                break;
                            // 验收单
                            case "验收单":
                                if (!StringUtils.isEmpty(ocrData.getString("验收单_totalPrice"))) {
                                    resultOcr.setReceiptTotalprice(ocrData.getString("验收单_totalPrice"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("验收单_isSignature"))) {
                                    resultOcr.setReceiptIssignature(ocrData.getString("验收单_isSignature"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("验收单_isSeal"))) {
                                    resultOcr.setReceiptIsseal(ocrData.getString("验收单_isSeal"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("验收单_sealName"))) {
                                    resultOcr.setReceiptIsseal(ocrData.getString("验收单_sealName"));
                                }
                                ocrService.save(resultOcr);
                                break;
                            // 其他
                            case "其他":
                                if (!StringUtils.isEmpty(ocrData.getString("其他_appendixType"))) {
                                    resultOcr.setOtherAppendixtype(ocrData.getString("其他_appendixType"));
                                }
                                ocrService.save(resultOcr);
                                break;
                            //税单
                            case "税费单详细信息":
                                if (!StringUtils.isEmpty(ocrData.getString("税费单详细信息_税种"))) {
                                    resultOcr.setTaxType(ocrData.getString("税费单详细信息_税种"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("税费单详细信息_监管方式"))) {
                                    resultOcr.setTaxSupervision(ocrData.getString("税费单详细信息_监管方式"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("税费单详细信息_税款金额"))) {
                                    resultOcr.setTaxTotalAmount(ocrData.getString("税费单详细信息_税款金额"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("税费单详细信息_消费使用单位"))) {
                                    resultOcr.setTaxUnit(ocrData.getString("税费单详细信息_消费使用单位"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("税费单详细信息_收款国库"))) {
                                    resultOcr.setTaxTreasury(ocrData.getString("税费单详细信息_收款国库"));
                                }
                                ocrService.save(resultOcr);
                                break;
                            case "退款申请书":
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_我司企业名称"))) {
                                    resultOcr.setReFundMyCompany(ocrData.getString("退款申请书_我司企业名称"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_付款公司名称"))) {
                                    resultOcr.setReFundPayCompany(ocrData.getString("退款申请书_付款公司名称"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_人民币(大写金额)"))) {
                                    resultOcr.setReFundRmbB(ocrData.getString("退款申请书_人民币(大写金额)"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_人民币(小写金额)"))) {
                                    resultOcr.setReFundRmbS(ocrData.getString("退款申请书_人民币(小写金额)"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_收款人名称"))) {
                                    resultOcr.setReFundPayee(ocrData.getString("退款申请书_收款人名称"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_银行账号"))) {
                                    resultOcr.setReFundBankAccount(ocrData.getString("退款申请书_银行账号"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_开户银行"))) {
                                    resultOcr.setReFundBankDeposit(ocrData.getString("退款申请书_开户银行"));
                                }
                                if (!StringUtils.isEmpty(ocrData.getString("退款申请书_联行号"))) {
                                    resultOcr.setReFundJoint(ocrData.getString("退款申请书_联行号"));
                                }
                                ocrService.save(resultOcr);
                                break;
                        }
                    }
                    endTime = System.currentTimeMillis();
                    log.info("(4)ocr ok,耗时:"+(endTime-startTime)/1000.0);
                }
                // 对校验点的追溯路径进行解析
                List<DocumentAuditResultExpenselineCheckpoint> checkpointList = getCheckpointList(documentNumber, pushTimes);
                for (DocumentAuditResultExpenselineCheckpoint item : checkpointList) {
                    String result = parseRuleStr(item.getRuleStr(), item.getDocumentId(), item.getPushTimes(), item.getItemNo(), item.getId(), item);
                    if (!"ok".equals(result)) {
                        ruleStrErrorMsg.append(result);
                    }
                }

                // 成功接收审核结果，将任务池中的bill_flag设为2
                LambdaUpdateWrapper<Epmpending> epmpendingLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                epmpendingLambdaUpdateWrapper.eq(Epmpending::getDocumentNumber, documentNumber)
                        .eq(Epmpending::getPushTimes, pushTimes)
                        .lt(Epmpending::getBillFlag,"4")
                        .set(Epmpending::getBillFlag, "2");
                epmpendingService.update(null, epmpendingLambdaUpdateWrapper);

                // turnover表中插入"通知智能审核"节点（结束）
                String currentUsrCode = focUserService.getCurrentUsrCode();
                String crrentUsrCodeStr = StringUtils.isNotEmpty(currentUsrCode) ? currentUsrCode : TurnoverConstants.FOC_SYSTEM;
                epmpendingTurnoverService.saveOrUpdateTurnoverNode(
                        rawEpmpending.getId(),
                        documentNumber,
                        pushTimes,
                        TurnoverConstants.NODE_AUDIT,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        new Date(),
                        null,
                        crrentUsrCodeStr,
                        null,
                        null,
                        true,
                        rawEpmpending.getSource(),
                        true
                );

                if (!ruleStrErrorMsg.isEmpty()) {
                    focLog.setJsonOutText(
                            JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, "规则字符串存在解析异常," + ruleStrErrorMsg.toString(), null, false))
                    );
                    focLog.setIsSuccess(false);
                    focLog.setJsonResultText("规则字符串存在解析异常," + ruleStrErrorMsg.toString());
                    workLogService.saveJsonLog(focLog);
                    return true;
                }
                else {
                    focLog.setJsonOutText(
                            JSON.toJSONString(new AjaxResult(HttpStatus.SUCCESS, "解析成功", null, true))
                    );
                    focLog.setIsSuccess(true);
                    focLog.setJsonResultText("解析成功");
                    workLogService.saveJsonLog(focLog);
                    log.info("### 方法结束，success："+"saveAuditResult");
                    //立马执行分单
                    try {
                        String splitResult = documenSpilitService.doSplit(rawEpmpending.getId());
                        log.info("### 分单执行完成，分单结果：\n" + splitResult);
                    } catch (Exception e) {
                        log.error("### 分单执行失败，异常原因：", e);
                    }
                    return true;
                }
            }
            // 嘉中处理异常
            else{
                focLog.setJsonOutText(
                        JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, "cvm处理异常，原始报文: "+JSON.toJSONString(resJson), null, false))
                );
                focLog.setIsSuccess(false);
                focLog.setJsonResultText("cvm处理异常，原始报文:"+JSON.toJSONString(resJson));
                workLogService.saveJsonLog(focLog);
                log.info("### 方法结束，success："+"saveAuditResult");
                return true;
            }
        } catch (Exception e) {
            focLog.setJsonOutText(
                    JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, "解析失败, 原因:" + e.toString(), null, false))
            );
            focLog.setIsSuccess(false);
            focLog.setJsonResultText("解析失败, 原因:" + e.toString());
            log.error(JSON.toJSONString(new AjaxResult(HttpStatus.ERROR, "解析失败, 原因:" + e.toString(), null, false)));
            log.error("### 方法结束，error："+"saveAuditResult");
            workLogService.saveJsonLog(focLog);
            return false;
        }
    }

    @Slave
    public List<DocumentAuditResultExpenselineCheckpoint> getCheckpointList(String documentNumber, Integer pushTimes){
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
        checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber)
                .eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
        List<DocumentAuditResultExpenselineCheckpoint> checkpointList = expenselineCheckpointService.list(checkpointWrapper);
        return checkpointList;
    }

    /**
     * 删除所有审核结果相关表的记录
     */
//    @Transactional
    public void deleteAuditRecords(String documentNumber, Integer pushTimes,String newName,String newNameStep,String newNameExpense){
        // header
        LambdaQueryWrapper<DocumentAuditResultHeader> headerWrapper = new LambdaQueryWrapper<>();
        headerWrapper.eq(DocumentAuditResultHeader::getDocumentId, documentNumber).eq(DocumentAuditResultHeader::getPushTimes, pushTimes);
        headerService.remove(headerWrapper);
        // expenseline
//        LambdaQueryWrapper<DocumentAuditResultExpenseline> expenselineWrapper = new LambdaQueryWrapper<>();
//        expenselineWrapper.eq(DocumentAuditResultExpenseline::getDocumentId, documentNumber).eq(DocumentAuditResultExpenseline::getPushTimes, pushTimes);
//        expenselineService.remove(expenselineWrapper);
          expenselineService.removeBatch(documentNumber,pushTimes,newNameExpense);
        // checkpoint
        LambdaQueryWrapper<DocumentAuditResultExpenselineCheckpoint> checkpointWrapper = new LambdaQueryWrapper<>();
        checkpointWrapper.eq(DocumentAuditResultExpenselineCheckpoint::getDocumentId, documentNumber).eq(DocumentAuditResultExpenselineCheckpoint::getPushTimes, pushTimes);
        checkpointService.remove(checkpointWrapper);
        // checkpoint-runsteps
        runstepsService.removeBatch(documentNumber,pushTimes,newNameStep);
//        LambdaQueryWrapper<DocumentAuditResultCheckpointRunsteps> runstepsWrapper = new LambdaQueryWrapper<>();
//        runstepsWrapper.eq(DocumentAuditResultCheckpointRunsteps::getDocumentNumber, documentNumber).eq(DocumentAuditResultCheckpointRunsteps::getPushTimes, pushTimes);
//        runstepsService.remove(runstepsWrapper);
        // checkpoint-trunover
        LambdaQueryWrapper<DocumentAuditResultCheckpointTurnover> turnoverWrapper = new LambdaQueryWrapper<>();
        turnoverWrapper.eq(DocumentAuditResultCheckpointTurnover::getDocumentNumber, documentNumber).eq(DocumentAuditResultCheckpointTurnover::getPushTimes, pushTimes);
        turnoverService.remove(turnoverWrapper);
        // checkpoint-pathvalue
        pathvalueService.removeBatch(documentNumber,pushTimes,newName);
        // result-ocr
        LambdaQueryWrapper<DocumentAuditResultOcr> resultOcrLambdaQueryWrapper = new LambdaQueryWrapper<>();
        resultOcrLambdaQueryWrapper.eq(DocumentAuditResultOcr::getBusinessId, documentNumber).eq(DocumentAuditResultOcr::getPushTimes, pushTimes);
        resultOcrService.remove(resultOcrLambdaQueryWrapper);
        // result-ocrdetail
        LambdaQueryWrapper<DocumentAuditResultOcrdetail> resultOcrdetailLambdaQueryWrapper = new LambdaQueryWrapper<>();
        resultOcrdetailLambdaQueryWrapper.eq(DocumentAuditResultOcrdetail::getDocumentNumber, documentNumber).eq(DocumentAuditResultOcrdetail::getPushTimes, pushTimes);
        resultOcrdetailService.remove(resultOcrdetailLambdaQueryWrapper);
        // result-ocrLink
        LambdaQueryWrapper<DocumentAuditResultExpenselineOcrLink> ocrLinkLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ocrLinkLambdaQueryWrapper.eq(DocumentAuditResultExpenselineOcrLink::getDocumentId, documentNumber).eq(DocumentAuditResultExpenselineOcrLink::getPushTimes, pushTimes);
        ocrLinkService.remove(ocrLinkLambdaQueryWrapper);
    }

}
