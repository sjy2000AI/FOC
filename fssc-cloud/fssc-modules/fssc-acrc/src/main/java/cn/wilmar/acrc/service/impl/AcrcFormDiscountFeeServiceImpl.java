package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormRuleItem;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.RuleFieldConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.dto.AcrcFormDiscountFeeDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.mapper.AcrcFormDiscountFeeMapper;
import cn.wilmar.acrc.service.IAcrcFormBatchHeadService;
import cn.wilmar.acrc.service.IAcrcFormDiscountFeeService;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.baomidou.dynamic.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_discount_fee(客户数据-折让费用)】的数据库操作Service实现
 * @createDate 2023-12-25 16:39:25
 */
@Service
public class AcrcFormDiscountFeeServiceImpl extends ServiceImpl<AcrcFormDiscountFeeMapper, AcrcFormDiscountFee>
        implements IAcrcFormDiscountFeeService {

    private final AcrcFormDiscountFeeMapper discountFeeMapper;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormBatchHeadService batchHeadService;
    private final IAcrcFormRuleService ruleService;

    @Autowired
    public AcrcFormDiscountFeeServiceImpl(AcrcFormDiscountFeeMapper discountFeeMapper,
                                          IAcrcMdmService acrcMdmService,
                                          IAcrcFormBatchHeadService batchHeadService,
                                          IAcrcFormRuleService ruleService) {
        this.discountFeeMapper = discountFeeMapper;
        this.acrcMdmService = acrcMdmService;
        this.batchHeadService = batchHeadService;
        this.ruleService = ruleService;
    }

    @Slave
    @Override
    public List<AcrcFormDiscountFee> getDiscountFeeData(AcrcFormDiscountFee filter) {
        //销售组织
        String salesOrg = filter.getGsdm();
        //客户
        String cust = filter.getSudf();
        //是否对账标记：1-是；0-否
        int isAcct = filter.getIsAcct();
        //推送时间
        Date pushTime = filter.getCreateTime();
        return discountFeeMapper.selectList(
                new LambdaQueryWrapper<AcrcFormDiscountFee>()
                        .eq(StringUtils.isNotEmpty(salesOrg), AcrcFormDiscountFee::getGsdm, salesOrg)
                        .eq(StringUtils.isNotEmpty(cust), AcrcFormDiscountFee::getSudf, cust)
                        .eq(AcrcFormDiscountFee::getIsAcct, isAcct)
                        .le(ObjectUtil.isNotEmpty(pushTime), AcrcFormDiscountFee::getCreateTime, pushTime)
        );
    }

    @Override
    public int updateBatch(List<AcrcFormDiscountFee> list) {
        return discountFeeMapper.updateBatch(list);
    }

    @Override
    public int updateAcctFlag(int isAcct, List<AcrcFormMarketData> list) {
        return discountFeeMapper.updateAcctFlag(isAcct, list);
    }

    @com.ruoyi.common.datasource.annotation.Slave
    @Override
    public List<AcrcFormDiscountFee> getListByUuid(List<String> list) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(list, 1000);
        LambdaQueryWrapper<AcrcFormDiscountFee> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o -> {
            for (List<String> sublist : partitionList) {
                o.or().in(AcrcFormDiscountFee::getUuid, sublist);
            }
        });
        // 查询结果
        return discountFeeMapper.selectList(qw);
    }

    @Override
    public List<AcrcFormDiscountFeeDTO> genCustUploadData(boolean ruleExists, AcrcRuleForm acrcRuleForm) {
        List<AcrcFormDiscountFeeDTO> list = new ArrayList<>();
        //对账规则
        List<AcrcFormRuleItem> ruleItemList = acrcRuleForm.getRuleItemList();
        if (CollUtil.isEmpty(ruleItemList) || ObjectUtil.isEmpty(ruleItemList.getFirst())) {
            return list;
        }
        AcrcFormRuleItem ruleItem = ruleItemList.getFirst();
        String salesOrg = acrcRuleForm.getSalesOrg();
        String bu = acrcRuleForm.getBu();
        String customer = acrcRuleForm.getCustomer();
        //对账规则关键字
        String balanceAccountRule = ruleItem.getBalanceAccountRule();
        //对账比较金额
        String balanceCompareAmountType = acrcRuleForm.getBalanceCompareAmountType();
        //对账容差比较金额
        String ticketToleranceType = acrcRuleForm.getTicketToleranceType();
        String msg;
        if (ruleExists) {
            msg = MessageUtil.getMessage(AcrcRuleConstant.CUST_DATE_REQUIRED);
        } else {
            //对账规则不存在返回错误提示
            msg = MessageUtil.getMessageParam(AcrcRuleConstant.ACRC_RULE, salesOrg, bu, customer);
        }


        if (ruleExists) {
            //示例数据
            AcrcFormDiscountFeeDTO item = new AcrcFormDiscountFeeDTO();
            item.setNotes(msg);
            //设置示例值：
            item.setGsdm(AcrcRuleConstant.EXAMPLE + salesOrg);
            item.setBu(bu);
            item.setSudf(customer);
            item.setGrp(acrcRuleForm.getGrpDesc());
            item.setSysCode(acrcRuleForm.getSysCode());
            //从字典码获取需要客户数据上传的字段与对账规则的映射关系
            Map<String, String> fieldMap = acrcMdmService.loadDictDataMap(AcrcRuleConstant.ACRC_RULE_ACCT_MAP_DF);

            //对账类型是否为直挂直对
            boolean accountType2Flag = isAccountType(acrcRuleForm.getBalanceAccountType());
            if (!accountType2Flag) {
                //非直挂直对时，结算单号必填
                item.setDjbh(AcrcRuleConstant.REQUIRED_FLAG);
            }

            //费用名称必填
            item.setFymc(AcrcRuleConstant.REQUIRED_FLAG);

            //折后含税金额必填
            item.setZhhs(BigDecimal.ONE);

            //对账规则关键字必输项，票折不需要根据规则规则设置必输项
//            if(balanceAccountRule.contains(",")){
//                String[] split = balanceAccountRule.split(",");
//                for(String accountRule: split){
//                    setRequiredAttribute(item, accountRule, fieldMap);
//                }
//            } else {
//                setRequiredAttribute(item, balanceAccountRule, fieldMap);
//            }

            // 处理对账金额比较类型
            setAmountType(balanceCompareAmountType, item);
            // 处理票据容差类型
            setAmountType(ticketToleranceType, item);
            item.setContractFeeRange("20250101-20251231");
            list.add(item);
        }
        return list;
    }

    @Override
    public ReturnMsg checkUploadCustData(AcrcRuleForm acrcRuleForm, List<AcrcFormDiscountFeeDTO> list) {
        ReturnMsg returnMsg = new ReturnMsg();
        returnMsg.setEmType(StacConstant.COMM_RESULT_E);
        if (ObjectUtil.isEmpty(list)) {
            //导入数据异常，未维护有效数据
            returnMsg.setEmMsg(MessageUtil.getMessage(StacConstant.DELIMITER, AcrcRuleConstant.IMPORT_EXCEL_EXCETIPON, AcrcRuleConstant.NO_VALID_DATA));
            return returnMsg;
        }

        int limitSize = queryAcctLimitSize();
        if (limitSize < list.size()) {
            returnMsg.setEmMsg(MessageUtil.getMessageParam(AcrcRuleConstant.CUST_DATA_ACCT_LIMIT_SIZE, limitSize));
            return returnMsg;
        }

        //判断销售组织，事业部，客户代码，是否有为空行项目
        boolean busKeyNotNull = list.stream().anyMatch(
                item -> StringUtils.isEmpty(item.getGsdm())
                        || StringUtils.isEmpty(item.getSudf())
                        || StringUtils.isEmpty(item.getBu()));
        if (busKeyNotNull) {
            //返回消息：销售组织，事业部，客户，不能为空
            returnMsg.setEmMsg(MessageUtil.getMessage(
                    StacConstant.DELIMITER, RuleFieldConstant.SALESORG,
                    RuleFieldConstant.BU, RuleFieldConstant.CUSTOMER, AcrcRuleConstant.CAN_NOT_EMPTY));
            return returnMsg;
        }
        AcrcFormDiscountFeeDTO tempCustData = list.getFirst();
        if (tempCustData.getGsdm().contains(AcrcRuleConstant.EXAMPLE)) {
            //删除示例
            list.removeFirst();
        }
        AcrcFormDiscountFeeDTO first = list.getFirst();
        //判断是否存在与第一行销售组织，事业部，客户，不同的数据，如果存在则报错
        //按第一行的销售组织，事业部，客户，获取智能对账系统配置信息
        String gsdm = first.getGsdm();
        String bu = first.getBu();
        String sudf = first.getSudf();
        boolean diffFlag = list.stream().anyMatch(item ->
                !item.getGsdm().equals(gsdm) ||
                        !item.getSudf().equals(sudf) ||
                        !item.getBu().equals(bu) ||
                        //是否存在单据编号
                        (StringUtils.isNotEmpty(first.getDjbh()) && !item.getDjbh().equals(first.getDjbh())) ||
                        //如果存在对账批次号
                        (StringUtils.isNotEmpty(first.getBatchNo()) && !item.getBatchNo().equals(first.getBatchNo())));

        if (diffFlag) {
            //一次导入数据，销售组织，事业部，客户，结算单号，批次号，需要相同
            returnMsg.setEmMsg(MessageUtil.getMessage(AcrcRuleConstant.CUST_DATA_UPLOAD_DIFF_BUS_KEY));
            return returnMsg;
        }
//        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(gsdm, bu, sudf);
        //未获取到智能对账系统配置时，返回异常消息
        if (ObjectUtil.isEmpty(acrcRuleForm)) {
            log.error(MessageUtil.getMessageParam(AcrcRuleConstant.ACRC_RULE, gsdm, bu, sudf));
            returnMsg.setEmMsg(MessageUtil.getMessageParam(AcrcRuleConstant.ACRC_RULE, gsdm, bu, sudf));
            return returnMsg;
        }
        //从字典码获取需要客户数据上传的字段与对账规则的映射关系
        Map<String, String> fieldMap = acrcMdmService.loadDictDataMap(AcrcRuleConstant.ACRC_RULE_ACCT_MAP);
        List<AcrcFormRuleItem> ruleItemList = acrcRuleForm.getRuleItemList();
        //对账比较金额
        if (CollUtil.isEmpty(ruleItemList)) {
            log.error(MessageUtil.getMessageParam(AcrcRuleConstant.ACRC_RULE, gsdm, bu, sudf));
            returnMsg.setEmMsg(MessageUtil.getMessageParam(AcrcRuleConstant.ACRC_RULE, gsdm, bu, sudf));
            return returnMsg;
        }

        StringBuilder sbd = new StringBuilder();

        //对账类型是否为直挂直对
        boolean accountType2Flag = isAccountType(acrcRuleForm.getBalanceAccountType());
        //对账规则
        AcrcFormRuleItem ruleItem = ruleItemList.getFirst();
        String balanceAccountRule = ruleItem.getBalanceAccountRule();
        //收票容差类型
        String ticketToleranceType = acrcRuleForm.getTicketToleranceType();
        //对账金额比较类型
        String balanceCompareAmountType = acrcRuleForm.getBalanceCompareAmountType();
        boolean requiredFlag = list.stream().anyMatch((item -> checkRequiredAttribute(
                item, balanceAccountRule, balanceCompareAmountType, ticketToleranceType, accountType2Flag, fieldMap)));
        if (requiredFlag) {
            //标记一的列不能为空
            sbd.append(MessageUtil.getMessage(AcrcRuleConstant.CUST_DATE_REQUIRED_CHECK));
        }

        //校验物料数据有效性
        List<String> invalidMrtlList = BatchFormUtils.getInValidMrtlList(
                list.stream().map(AcrcFormDiscountFeeDTO::getMatnr).filter(StringUtils::isNotEmpty).distinct().toList());
        if (CollUtil.isNotEmpty(invalidMrtlList)) {
            sbd.append(MessageUtil.getMessageParam(AcrcRuleConstant.MRTL_INVALID, invalidMrtlList));
        }

        //校验合同费用区间格式必须是20250101-20251231
        if(list.stream().anyMatch(item ->
                StringUtils.isNotEmpty(item.getContractFeeRange())
                        && !AcrcRuleUtil.isValidDateRange(item.getContractFeeRange()))){
            sbd.append("合同费用区间格式不正确！");
        }

        //物料不为空则税率必填
        if(list.stream().anyMatch(item ->
                StringUtils.isNotEmpty(item.getMatnr()) && StringUtils.isEmpty(item.getSl()))){
            sbd.append("物料不为空时，税率必填！");
        }

        String batchNo = first.getBatchNo();
        if (StringUtils.isNotEmpty(batchNo)) {
            AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isEmpty(batchHead)) {
                //对账批次号不存在
                sbd.append(MessageUtil.getMessageParam(AcrcRuleConstant.BATCH_NO_NOT_EXIST, batchNo));
            }else if (!batchHead.getSalesOrg().equals(gsdm) ||
                    !batchHead.getCust().equals(sudf) ||
                    !batchHead.getBu().equals(bu)) {
                //该对账批次号对应的客户信息（销售组织、事业部、客户号）与上传模板不一致，请修改！
                sbd.append(MessageUtil.getMessage(AcrcRuleConstant.BATCH_NO_NOT_MATCH));
            }
        }

        if(StringUtils.isNotEmpty(sbd.toString())){
            returnMsg.setEmMsg(sbd.toString());
            return returnMsg;
        }

        returnMsg.setEmType(StacConstant.COMM_RESULT_S);
        return returnMsg;
    }

    @Override
    public List<AcrcFormDiscountFee> convertUploadData(AcrcRuleForm acrcRuleForm, List<AcrcFormDiscountFeeDTO> dataVOList) {
        List<AcrcFormDiscountFee> list = new ArrayList<>();
        if (CollUtil.isEmpty(dataVOList)) {
            return list;
        }
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        String epmName = "";
        String epmId = "";
        if (ObjectUtil.isNotEmpty(sysUser)) {
            epmName = sysUser.getUserName();
            epmId = sysUser.getUserHrId();
        }
        String userName = epmName;
        String userId = epmId;
        Date nowDate = DateUtils.getNowDate();
        int index = 1;

        for (AcrcFormDiscountFeeDTO bean : dataVOList) {
            AcrcFormDiscountFee item = new AcrcFormDiscountFee();
            BeanUtils.copyProperties(bean, item);
            item.setUuid(UuidUtils.generateUuid() + index);
            index++;
            item.setDele(StacConstant.COMM_RESULT_N);//删除标记默认N
            item.setScbj(StacConstant.COMM_RESULT_Y);//上传标记默认Y
            item.setUploadBy(userId);
            item.setUploadByTxt(userName);
            item.setUploadTime(nowDate);
            item.setIsAcct(AcrcRuleConstant.ACRC_COMMON_YES);//自动生成对账批次，默认成1
            item.setCreateBy(userId);
            item.setCreateTime(nowDate);
            item.setUpdateBy(userId);
            item.setUpdateTime(nowDate);
            // 单据类型：票折费用
            item.setVoucherType(AcrcConstant.SETTLEMENT_TYPE_BILL);
            item.setSysTxt(acrcRuleForm.getSysTxt());
            item.setBu(acrcRuleForm.getBu());
            String contractFeeRange = bean.getContractFeeRange();
            if (StringUtils.isNotEmpty(contractFeeRange)) {
                String[] dateRange = contractFeeRange.split("-");
                item.setContractStartDate(DateUtil.parse(dateRange[0],AcrcConstant.DATE_FORMAT_PART2));
                item.setContractEndDate(DateUtil.parse(dateRange[1],AcrcConstant.DATE_FORMAT_PART2));
            }
            list.add(item);
        }
        return list;
    }

    @Override
    public List<AcrcFormDiscountFee> getMergeDetailByBatchNo(String batchNo) {
        return discountFeeMapper.getMergeDetailByBatchNo(batchNo);
    }

    /**
     * 设置必填属性
     */
    public void setRequiredAttribute(AcrcFormDiscountFeeDTO item, String accountRule, Map<String, String> fieldMap) {
        if (fieldMap.containsKey(accountRule)) {
            String fieldName = fieldMap.get(accountRule);
            BeanUtil.setFieldValue(item, fieldName, AcrcRuleConstant.REQUIRED_FLAG);
        }
    }

    /**
     * @MethodName: setAmountType
     * @Description: 给金额字段赋值
     * @Author: yangmingrui
     * @Date: 2024/12/10 15:51
     * @param: type
     * @param: item
     */
    private void setAmountType(String type, AcrcFormDiscountFeeDTO item) {
        switch (type) {
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET:
                // 对账金额比较-折前未税金额
                item.setZqws(BigDecimal.ONE);
                break;
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD:
                // 对账金额比较-折前含税金额
                item.setZqhs(BigDecimal.ONE);
                break;
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET:
                // 对账金额比较-折后未税金额
                item.setZhws(BigDecimal.ONE);
                break;
            case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD:
                // 对账金额比较-折后含税金额
                item.setZhhs(BigDecimal.ONE);
                break;
            default:
                // 可以添加默认处理逻辑，或者什么都不做
                break;
        }
    }

    /**
     * 验证必填属性是否维护数据
     * 配置的字段，如果未维护数据，则返回true
     *
     * @return:
     */
    public boolean checkRequiredAttribute(AcrcFormDiscountFeeDTO item, String accountRule,
                                          String balanceCompareAmountType, String ticketToleranceType,
                                          boolean accountType2Flag, Map<String, String> fieldMap) {
        Map<String, BigDecimal> balanceMopareAmountMap = new HashMap<>();
        balanceMopareAmountMap.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET, item.getZqws());
        balanceMopareAmountMap.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD, item.getZqhs());
        balanceMopareAmountMap.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET, item.getZhws());
        balanceMopareAmountMap.put(AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD, item.getZhhs());
        if (balanceMopareAmountMap.containsKey(balanceCompareAmountType) &&
                ObjectUtil.isEmpty(balanceMopareAmountMap.get(balanceCompareAmountType))) {
            return true;
        }
        if (StringUtils.isNotEmpty(ticketToleranceType)) {
            Map<String, BigDecimal> ticketToleranceTypeMap = new HashMap<>();
            ticketToleranceTypeMap.put(AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBDET, item.getZqws());
            ticketToleranceTypeMap.put(AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PBD, item.getZqhs());
            ticketToleranceTypeMap.put(AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PADET, item.getZhws());
            ticketToleranceTypeMap.put(AcrcRuleConstant.TICKET_TOLERANCE_TYPE_PAD, item.getZhhs());
            if (ticketToleranceTypeMap.containsKey(ticketToleranceType) &&
                    ObjectUtil.isEmpty(balanceMopareAmountMap.get(ticketToleranceType))) {
                return true;
            }
        }
//        //默认物料号，物料描述必填，卖场数量，结算单含税金额
//        List<Object> list = Arrays.asList(item.getMatnr(), item.getMaktx());
//        if(list.stream().anyMatch(ObjectUtil::isEmpty)){
//            return true;
//        }
        if (!accountType2Flag && (StringUtils.isEmpty(item.getDjbh()))) {
            //非直挂直对时，结算单号，结算总金额，必填
            return true;
        }
//        if(accountRule.contains(",")){
//            String[] split = accountRule.split(",");
//            for(String rule: split){
//                if(fieldMap.containsKey(rule)){
//                    String fieldName = fieldMap.get(rule);
//                    Object value = BeanUtil.getFieldValue(item, fieldName);
//                    if(ObjectUtil.isEmpty(value)){
//                        return true;
//                    }
//                }
//            }
//        } else {
//            if(fieldMap.containsKey(accountRule)){
//                String fieldName = fieldMap.get(accountRule);
//                Object value = BeanUtil.getFieldValue(item, fieldName);
//                if(ObjectUtil.isEmpty(value)){
//                    return true;
//                }
//            }
//        }
        return false;
    }

    /**
     * 获取系统配置中，单次上传的最大行项目数
     *
     * @return:
     */
    public int queryAcctLimitSize() {
        //默认最多可以上传2万行
        int acctLimitSize = 20000;
        String systemParam = acrcMdmService.getSystemParam(AcrcRuleConstant.ACCT_LIMIT_SIZE);
        if (StringUtils.isNumeric(systemParam)) {
            acctLimitSize = Integer.parseInt(systemParam);
        }
        return acctLimitSize;
    }

    /**
     * 判断对账类型，是否为直挂直对
     *
     * @param: balanceAccountType
     * @return:
     */
    public boolean isAccountType(String balanceAccountType) {
        return AcrcRuleConstant.BALANCE_ACCOUNT_TYPE_2.equals(balanceAccountType);
    }

}




