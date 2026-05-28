package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.flowable.common.constant.OAConstants;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FormOaField;
import cn.wilmar.flowable.domain.oa.EditFormFieldResp;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.mapper.FormOaFieldMapper;
import cn.wilmar.flowable.service.IFormOaFieldService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.sign.Base64;
import com.ruoyi.common.redis.service.RedisService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author zhouming
 * @description 针对表【form_oa_field】的数据库操作Service实现
 * @date 2024-05-31 15:34:58
 */
@Service
public class FormOaFieldServiceImpl extends ServiceImpl<FormOaFieldMapper, FormOaField>
        implements IFormOaFieldService {

    private final FlowServiceFactory flowServiceFactory;

    private final RedisService redisService;

    @Autowired
    public FormOaFieldServiceImpl(FlowServiceFactory flowServiceFactory, RedisService redisService) {
        this.flowServiceFactory = flowServiceFactory;
        this.redisService = redisService;
    }

    @Override
    public boolean deleteOaFieldByFormId(Integer formId) {
        LambdaQueryWrapper<FormOaField> queryWrapper = new LambdaQueryWrapper<>();
        //单据号
        queryWrapper.eq(FormOaField::getFormId, formId);
        return remove(queryWrapper);
    }

    /**
     * 根据FormId获取要同步到OA的字段
     *
     * @param formId 请求任务参数
     */
    @Override
    public List<FormOaField> getOaFieldByFormId(Integer formId) {
        LambdaQueryWrapper<FormOaField> queryWrapper = new LambdaQueryWrapper<>();
        //单据号
        queryWrapper.eq(FormOaField::getFormId, formId);
        return list(queryWrapper);
    }

    /**
     * 同步单据字段到OA
     *
     * @param formId 请求任务参数
     */
    @Override
    public boolean syncField2Oa(Integer formId) {
        String cfgKey = "enable_sync_field_to_oa";
        String sync2OAEnable = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
        if (CommonConstants.NO_FLAG.equals(sync2OAEnable)) {
            return true;
        }

        List<FormOaField> oaFields = getOaFieldByFormId(formId);
        if (CollUtil.isEmpty(oaFields)) {
            //没有OA字段直接返回成功
            return true;
        }

        //是否新增明细表
        boolean isAddDetailTable = oaFields.stream()
                .anyMatch(item -> CommonConstants.YES_FLAG.equals(item.getIsDetailTable()));
        //分组区分表(按FiledGroup推送)
        Map<String, List<FormOaField>> groupedForm = oaFields.stream().collect(
                Collectors.groupingBy(FormOaField::getFiledGroup)
        );

        //先新增主表
        //主表返回后在新增明细表
        Map<String, Object> formMap = new HashMap<>();
        AtomicReference<String> oaTableId = new AtomicReference<>("");
        //操作类型
        AtomicReference<String> operateType = new AtomicReference<>(OAConstants.FIELD_OPERATE_TYPE_INSERT);
        AtomicInteger formIndex = new AtomicInteger();
        groupedForm.forEach((key, formFields) -> {
            String formIndexStr = String.valueOf(formIndex.get());
            oaTableId.set(formFields.getFirst().getOaTableId());
            if (StringUtils.isNotEmpty(oaTableId.get())) {
                operateType.set(OAConstants.FIELD_OPERATE_TYPE_UPDATE);
                List<String> tableNameKeys = Arrays.asList(OAConstants.FIELD_PREFIX_FORM_NAME, formIndexStr);
                formMap.put(StringUtils.join(tableNameKeys, "_"), oaTableId);
            }

            //formLen 对应表单字段数量
            List<String> formLenKeys = Arrays.asList(OAConstants.FIELD_PREFIX_FORM_LEN, formIndexStr);
            formMap.put(StringUtils.join(formLenKeys, "_"), String.valueOf(formFields.size()));
            for (int i = 0; i < formFields.size(); i++) {
                FormOaField oaField = formFields.get(i);
                //数据库字段名称 fieldName_0_0; 0_0 表示第一个表单的第一个字段
                String fieldIndex = String.valueOf(i);
                List<String> fieldName = Arrays.asList(OAConstants.FIELD_PREFIX_NAME, formIndexStr, fieldIndex);
                formMap.put(StringUtils.join(fieldName, "_"), oaField.getFiledId());
                //字段显示名称 fieldLabelName_0_0:文本
                List<String> fieldLabelName = Arrays.asList(OAConstants.FIELD_PREFIX_LABEL_NAME, formIndexStr, fieldIndex);
                formMap.put(StringUtils.join(fieldLabelName, "_"), oaField.getFiledName());
                //字段排序值
                List<String> showOrder = Arrays.asList(OAConstants.FIELD_PREFIX_SHOW_ORDER, formIndexStr, fieldIndex);
                formMap.put(StringUtils.join(showOrder, "_"), oaField.getOrderNo());
                //字段类型 需要使用base64进行编码
                List<String> fieldTypeKey = Arrays.asList(OAConstants.FIELD_PREFIX_TYPE, formIndexStr, fieldIndex);
                String fieldTypeValue = Base64.encode(oaField.getFiledType().getBytes(StandardCharsets.UTF_8));
                formMap.put(StringUtils.join(fieldTypeKey, "_"), fieldTypeValue);
            }

            //对应表单字段下标，从0开始，多个字段以逗号隔开（必填）
            List<String> addIndexList = Arrays.asList(OAConstants.FIELD_PREFIX_ADD_INDEXES, formIndexStr);
            String addIndexKey = StringUtils.join(addIndexList, "_");
            formMap.put(addIndexKey, formIndexStr);
            //递增
            formIndex.getAndIncrement();
        });

        formMap.put("formName", oaFields.getFirst().getFormName());
        formMap.put("type", operateType.get());
        formMap.put("isAddDetailTable", isAddDetailTable ? "1" : "0");
        formMap.put("formNum", String.valueOf(groupedForm.size()));
        //推送OA，成功后更新返回的table id
        EditFormFieldResp editFieldResp = flowServiceFactory.getOaService().editFormFields(formMap);
        if (!editFieldResp.getStatus().equals(CommonConstants.SUCCESS)) {
            throw new ServiceException(MsgPoolCode.E_EDIT_OA_FIELD_RESULT.getMsg(editFieldResp.getMessage()));
        }

        String oaTableName = editFieldResp.getData().getTablename();
        oaFields.forEach(oaField -> oaField.setOaTableId(oaTableName));

        return SpringUtils.getAopProxy(this).updateBatchById(oaFields);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean coverData(List<FormOaField> formOaFieldList) {
        //对传入的数据进行覆盖处理，先删除再保存
        String formId = formOaFieldList.getFirst().getFormId();
        if (StringUtils.isNotEmpty(formId)) {
            IFormOaFieldService currentProxy = (IFormOaFieldService) AopContext.currentProxy();
            currentProxy.deleteOaFieldByFormId(Integer.parseInt(formId));
            currentProxy.saveOrUpdateBatch(formOaFieldList);
        }
        return true;
    }

}




