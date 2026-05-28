package cn.wilmar.voucher.utils;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import cn.wilmar.voucher.domain.VoucherDimensionDetail;
import cn.wilmar.voucher.dto.DynamicClassField;
import cn.wilmar.voucher.dto.VoucherDimensionDetailInfo;
import com.ruoyi.common.core.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class AnnotatedDataConverter {

    /**
     * 将列表转换为动态生成类的实例
     */
    public static <T> T convertToObject(List<? extends DynamicClassField> dataList, Class<T> dynamicClass) {
        try {
            T instance = dynamicClass.newInstance();
            for (DynamicClassField data : dataList) {
                // 使用MapStruct进行基础映射
                Field field = ReflectionUtils.findField(dynamicClass, data.getDynamicField());
                if (Objects.isNull(field)) {
                    continue;
                }
                field.setAccessible(true);
                ReflectionUtils.setField(field, instance, data.getFieldValue());
            }
            return instance;
        } catch (Exception e) {
            throw new ServiceException("数据转换失败" + e.getMessage());
        }
    }

    /**
     * 将VoucherDimensionDetail列表转换为动态生成类的实例列表
     */
    public static List<Object> convertToAnnotatedObjects(List<VoucherDimensionDetail> dataList, Class<?> dynamicClass) {
        List<Object> result = new ArrayList<>();

        for (VoucherDimensionDetail data : dataList) {
            try {
                // 使用MapStruct进行基础映射
                Object instance = dynamicClass.newInstance();

                // 基础字段映射
                Field enabledField = ReflectionUtils.findField(dynamicClass, "enabled");
                if (Objects.nonNull(enabledField)) {
                    enabledField.setAccessible(true);
                    ReflectionUtils.setField(enabledField, instance, data.getEnabled());
                }
                Field accountingSysField = ReflectionUtils.findField(dynamicClass, "accountingSys");
                if (Objects.nonNull(accountingSysField)) {
                    accountingSysField.setAccessible(true);
                    ReflectionUtils.setField(accountingSysField, instance, data.getAccountingSys());
                }

                Field parentIdField = ReflectionUtils.findField(dynamicClass, "parentCode");
                if (Objects.nonNull(parentIdField)) {
                    parentIdField.setAccessible(true);
                    ReflectionUtils.setField(parentIdField, instance, data.getParentCode());
                }

                Field codeField = ReflectionUtils.findField(dynamicClass, "code");
                if (Objects.nonNull(codeField)) {
                    codeField.setAccessible(true);
                    ReflectionUtils.setField(codeField, instance, data.getCode());
                }
                Field nameField = ReflectionUtils.findField(dynamicClass, "name");
                if (Objects.nonNull(nameField)) {
                    nameField.setAccessible(true);
                    ReflectionUtils.setField(nameField, instance, data.getName());
                }


                // 设置动态字段
                if (StringUtils.isNotBlank(data.getAttrValue())) {
                    try {
                        List<VoucherDimensionDetailInfo> voucherDimensionDetailInfoList = JSONUtil.toList(data.getAttrValue(), VoucherDimensionDetailInfo.class);
                        for (VoucherDimensionDetailInfo voucherDimensionDetailInfo : voucherDimensionDetailInfoList) {
                            Field field = ReflectionUtils.findField(dynamicClass, voucherDimensionDetailInfo.getAttrName());
                            if (Objects.isNull(field)) {
                                continue;
                            }
                            field.setAccessible(true);
                            ReflectionUtils.setField(field, instance, voucherDimensionDetailInfo.getValueName());
                        }
                    } catch (Exception e) {
                        // JSON解析失败，跳过动态字段
                        throw new ServiceException("JSON解析失败" + e.getMessage());
                    }
                }
                result.add(instance);
            } catch (Exception e) {
                throw new ServiceException("数据转换失败" + e.getMessage());
            }
        }
        return result;
    }


    /**
     * 将VoucherDimensionDetail列表转换为动态生成类的实例列表
     */
    public static List<VoucherDimensionDetail> convertToVoucherDimensionDetail(Long dimensionId, List dataList, List<VoucherDimensionAttr> attrList) {
        Map<String, VoucherDimensionAttr> headMap = attrList.stream().collect(Collectors.toMap(VoucherDimensionAttr::getAttrName, obj -> obj));
        List<VoucherDimensionDetail> result = new ArrayList<>();
        for (Object data : dataList) {
            try {
                VoucherDimensionDetail instance = new VoucherDimensionDetail();
                // 基础字段映射
                instance.setDimensionId(dimensionId);
                Field enabledField = ReflectionUtils.findField(data.getClass(), "enabled");
                if (Objects.nonNull(enabledField)) {
                    enabledField.setAccessible(true);
                    instance.setEnabled((Integer) ReflectionUtils.getField(enabledField, data));
                }
                Field accountingSysField = ReflectionUtils.findField(data.getClass(), "accountingSys");
                if (Objects.nonNull(accountingSysField)) {
                    accountingSysField.setAccessible(true);
                    instance.setAccountingSys(ReflectionUtils.getField(accountingSysField, data) + "");
                }

                Field parentIdField = ReflectionUtils.findField(data.getClass(), "parentCode");
                if (Objects.nonNull(parentIdField)) {
                    parentIdField.setAccessible(true);
                    instance.setParentCode(ReflectionUtils.getField(parentIdField, data)+ "");
                }

                Field codeField = ReflectionUtils.findField(data.getClass(), "code");
                if (Objects.nonNull(codeField)) {
                    codeField.setAccessible(true);
                    instance.setCode(ReflectionUtils.getField(codeField, data) + "");
                }
                Field nameField = ReflectionUtils.findField(data.getClass(), "name");
                if (Objects.nonNull(nameField)) {
                    nameField.setAccessible(true);
                    instance.setName(ReflectionUtils.getField(nameField, data) + "");
                }
                Field[] fields = data.getClass().getDeclaredFields();
                List<VoucherDimensionDetailInfo> voucherDimensionDetailInfoList = new ArrayList<>();
                for (Field field : fields) {
                    VoucherDimensionDetailInfo voucherDimensionDetailInfo = new VoucherDimensionDetailInfo();
                    field.setAccessible(true);
                    String fieldValue = ReflectionUtils.getField(field, data) + "";
                    VoucherDimensionAttr voucherDimensionAttr = headMap.get(field.getName());
                    if (Objects.nonNull(voucherDimensionAttr)) {
                        BeanUtils.copyProperties(voucherDimensionAttr, voucherDimensionDetailInfo);
                        voucherDimensionDetailInfo.setFieldValue(fieldValue);
                        voucherDimensionDetailInfo.setValueName(fieldValue);
                        voucherDimensionDetailInfoList.add(voucherDimensionDetailInfo);
                    }
                }
                instance.setVoucherDimensionDetailInfoList(voucherDimensionDetailInfoList);
                result.add(instance);
            } catch (Exception e) {
                throw new ServiceException("数据转换失败" + e.getMessage());
            }
        }
        return result;
    }
}
