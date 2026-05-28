package cn.wilmar.flowable.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.api.domain.vo.FlowStartVo;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.domain.oa.WorkflowTableField;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.service.IOaService;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author zhoum
 * @description OA表单字段相关工具类
 * @date 2024年6月13日 17:17
 */
@Slf4j
public class FormConverter {

    public static List<WorkflowTableField> getFlowStarField(FlowServiceFactory flowServiceFactory,
                                                            FlowStartVo flowStartVo,
                                                            FlowFormData flowFormData) {
        List<WorkflowTableField> tableFields = new ArrayList<>();
        IOaService oaService = flowServiceFactory.getOaService();
        //业务员
        List<String> saleEmployees = flowStartVo.getSaleEmployees();
        if (CollUtil.isNotEmpty(saleEmployees)) {
            StringJoiner saleEmployeesStr = new StringJoiner(OAConstants.MULTIPLE_JOINER); // 使用 "," 作为分隔符
            saleEmployees.forEach(saleEmployeeAd -> {
                Long oaUserId = oaService.getUserInfo(saleEmployeeAd);
                saleEmployeesStr.add(oaUserId.toString());
            });

            tableFields.add(WorkflowTableField.build()
                    .fieldName("saleEmployees")
                    .fieldValue(saleEmployeesStr.toString()));
        }

        List<WorkflowTableField> flowOaFields = getFlowOaField(flowFormData);
        if (CollUtil.isNotEmpty(flowOaFields)) {
            tableFields.addAll(flowOaFields);
            return tableFields;
        }

        //设置FieldOrder
        if (CollUtil.isNotEmpty(tableFields)) {
            for (int i = 0; i < tableFields.size(); i++) {
                tableFields.get(i).setFieldOrder(i + 1);
            }
        }

        return tableFields;
    }

    public static List<WorkflowTableField> getFlowOaField(FlowFormData flowFormData) {
        List<WorkflowTableField> oaFieldList = new ArrayList<>();
        if (flowFormData == null) {
            return oaFieldList;
        }

        //FlowParam没保存取FormCommonData组装
        oaFieldList = getOaFieldFromFlowParam(flowFormData);
        if (CollUtil.isNotEmpty(oaFieldList)) {
            return oaFieldList;
        }

        //单据数据
        FormCommonData formCommonData = JSONUtil.toBean(flowFormData.getCommData(),
                FormCommonData.class);
        //销售组织
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("sales_org")
                .fieldValue(formCommonData.getSalesOrgId()));
        //事业部
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("bu")
                .fieldValue(formCommonData.getBu()));
        //客户
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("customer")
                .fieldValue(formCommonData.getKunnr()));
        //是否自动触发
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("attr1")
                .fieldValue(formCommonData.getAttr1()));
        //是否需要关联价策
        int rppiFlag = formCommonData.getRppiFlag();
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("rppi_flag")
                .fieldValue(String.valueOf(rppiFlag)));
        //是否都为尾差
        int allTailFlag = formCommonData.getAllTailFlag();
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("all_tail_flag")
                .fieldValue(String.valueOf(allTailFlag)));
        //借贷项是否创建完成
        int loanStatus = formCommonData.getLoanStatus();
        oaFieldList.add(WorkflowTableField.build()
                .fieldName("loan_status")
                .fieldValue(String.valueOf(loanStatus)));
        //低验总金额
        BigDecimal totalDiffLow = formCommonData.getTotalDiffLow();
        if (totalDiffLow != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_low")
                    .fieldValue(totalDiffLow.toPlainString()));
        }
        //尾差外低验总金额
        BigDecimal totalDiffLowNotail = formCommonData.getTotalDiffLowNotail();
        if (totalDiffLowNotail != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_low_notail")
                    .fieldValue(totalDiffLowNotail.toPlainString()));
        }
        //total_diff_err_order	做单有误
        BigDecimal totalDiffErrOrder = formCommonData.getTotalDiffErrOrder();
        if (totalDiffErrOrder != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_err_order")
                    .fieldValue(totalDiffErrOrder.toPlainString()));
        }
        //total_diff_err_price	价格有误
        BigDecimal totalDiffErrPrice = formCommonData.getTotalDiffErrPrice();
        if (totalDiffErrPrice != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_err_price")
                    .fieldValue(totalDiffErrPrice.toPlainString()));
        }
        //total_diff_sotime	特价时间差
        BigDecimal totalDiffSotime = formCommonData.getTotalDiffSotime();
        if (totalDiffSotime != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_sotime")
                    .fieldValue(totalDiffSotime.toPlainString()));
        }
        //total_diff_return	退货差异
        BigDecimal totalDiffReturn = formCommonData.getTotalDiffReturn();
        if (totalDiffReturn != null) {
            oaFieldList.add(WorkflowTableField.build()
                    .fieldName("total_diff_return")
                    .fieldValue(totalDiffReturn.toPlainString()));
        }

        //设置FieldOrder
        if (CollUtil.isNotEmpty(oaFieldList)) {
            for (int i = 0; i < oaFieldList.size(); i++) {
                oaFieldList.get(i).setFieldOrder(i + 1);
            }
        }

        return oaFieldList;
    }

    private static List<WorkflowTableField> getOaFieldFromFlowParam(FlowFormData flowFormData) {
        List<WorkflowTableField> oaFieldList = new ArrayList<>();
        if (flowFormData == null) {
            return oaFieldList;
        }

        String flowParams = flowFormData.getFlowParams();
        if (StringUtils.isEmpty(flowParams)) {
            return oaFieldList;
        }

        JSONObject jsonObject = JSONUtil.parseObj(flowParams);
        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            String fieldValue = Objects.toString(entry.getValue(), StringUtils.EMPTY);
            //为空不传OA
            if (StringUtils.isEmpty(fieldValue)) {
                continue;
            }

            oaFieldList.add(WorkflowTableField.build()
                    .fieldName(entry.getKey())
                    .fieldValue(fieldValue));
        }

        //设置FieldOrder
        if (CollUtil.isNotEmpty(oaFieldList)) {
            for (int i = 0; i < oaFieldList.size(); i++) {
                oaFieldList.get(i).setFieldOrder(i + 1);
            }
        }

        return oaFieldList;
    }

}
