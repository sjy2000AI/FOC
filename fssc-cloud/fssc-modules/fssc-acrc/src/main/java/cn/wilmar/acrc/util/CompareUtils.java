package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import com.ruoyi.common.core.utils.DateUtils;
import io.swagger.annotations.ApiModelProperty;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.util
 * @className: CompareUtils
 * @description: 两个对象对比属性值是否相同，返回属性值不同的字段信息，属性名，属性描述，原值，新值
 * @author: guofeng5
 * @createAt: 2024-01-26 13:57
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-26 13:57
 * @comments: 两个对象对比属性值是否相同
 * @version: V1.0
 */
public class CompareUtils {

    /**
     * 比较两个实体属性值，返回一有差异的属性
     * @param: obj1 进行属性比较的对象1
     * @param: obj2 进行属性比较的对象2
     * @return:
     */
    public static List<AcrcFormRuleModifyLog> compareFields(Object obj1, Object obj2, String businessId, String applicant, List<String> noCompareFiled) throws Exception {
        List<AcrcFormRuleModifyLog> list = new ArrayList<>();
        if(ObjectUtil.isEmpty(obj1) && ObjectUtil.isEmpty(obj2)){
            return list;
        }
        try {
            // 只有两个对象都是同一类型的才有可比性
            if (obj1.getClass() == obj2.getClass()) {
                //获取比较的类中字段名
                List<String> ignoreList = new ArrayList<>();
                //获取实体类字段的描述
                Map<String, String> descsMap = new HashMap<>();
                Field[] fields = obj1.getClass().getDeclaredFields();
                Arrays.stream(fields).forEach(f -> {
                    if (f.isAnnotationPresent(ApiModelProperty.class)) {
                        ApiModelProperty name = f.getAnnotation(ApiModelProperty.class);
                        String nameStr = name.value();
                        descsMap.put(f.getName(), nameStr);
                        ignoreList.add(f.getName());
                    }
                });
                // 获取object的属性描述
                PropertyDescriptor[] pds = Introspector.getBeanInfo(obj1.getClass(), Object.class).getPropertyDescriptors();
                for (PropertyDescriptor pd : pds) {
                    String name = pd.getName();
                    String label = descsMap.get(name);
                    if(noCompareFiled.contains(name) || (CollUtil.isEmpty(ignoreList) || !ignoreList.contains(name))){
                        //字段名在不需要对比字段中，跳出当前循环
                        continue;
                    }
                    Method readMethod = pd.getReadMethod();
                    Object o1 = readMethod.invoke(obj1);
                    Object o2 = readMethod.invoke(obj2);
                    if((ObjectUtil.isEmpty(o1) && ObjectUtil.isNotEmpty(o2)) || (ObjectUtil.isNotEmpty(o1) && ObjectUtil.isEmpty(o2))){
                        setResult(o1, o2, name, label, list, businessId, applicant);
                    } else if (ObjectUtil.isNotEmpty(o1) && ObjectUtil.isNotEmpty(o2) && compareField(o1, o2)) {
                        setResult(o1, o2, name, label, list, businessId, applicant);
                    }
                }
            } else {
                throw new Exception("对象类型不一致");
            }
            return list;
        } catch (Exception e) {
            throw new Exception("对象比较失败", e);
        }
    }

    /**
     * 初始化不需要对比的字段
     * @return: 返回不需要比对的字段
     */
    public static List<String> initCoCompareField() {
        List<String> noCompareFiled = new ArrayList<>();
        noCompareFiled.add("id");
        noCompareFiled.add("businessId");
        noCompareFiled.add("procType");
        noCompareFiled.add("procTypeTxt");
        noCompareFiled.add("businessType");
        noCompareFiled.add("businessTypeTxt");
        noCompareFiled.add("applicant");
        noCompareFiled.add("applicantTxt");
        noCompareFiled.add("applicantLevel");
        noCompareFiled.add("applicantBukrs");
        noCompareFiled.add("applicantBukrsTxt");
        noCompareFiled.add("applicantDepartment");
        noCompareFiled.add("applicantDepartmentTxt");
        noCompareFiled.add("applicantTelNum");
        noCompareFiled.add("usedBusId");
        noCompareFiled.add("createBy");
        noCompareFiled.add("createTime");
        noCompareFiled.add("updateBy");
        noCompareFiled.add("updateTime");
        noCompareFiled.add("ruleStatus");
        noCompareFiled.add("ticketAttachmentNum");
        noCompareFiled.add("ticketTolerance");
        return noCompareFiled;
    }

    private static void setResult(Object oldValue, Object newValue, String fieldName, String fieldDesc, List<AcrcFormRuleModifyLog> logList, String businessId, String applicant) {
        String oldValueStr = convertToString(oldValue);
        String newValueStr = convertToString(newValue);
        AcrcFormRuleModifyLog log = new AcrcFormRuleModifyLog();
        log.setBusinessId(businessId);
        log.setFieldName(fieldName);
        log.setFieldDesc(fieldDesc);
        log.setOldValue(oldValueStr);
        log.setModifyValue(newValueStr);
        log.setCreateBy(applicant);
        log.setUpdateBy(applicant);
        logList.add(log);
    }

    private static String convertToString(Object obj) {
        if (ObjectUtil.isEmpty(obj)) {
            return null; // 或者返回一个表示null的字符串，如"NULL"
        }
        switch (obj) {
            case String s1 -> {
                return s1;
            }
            case BigDecimal bd1 -> {
                return bd1.toPlainString();
            }
            case LocalDateTime l1 -> {
                return localDateTimeToString(l1);
            }
            case Boolean b1 -> {
                return Boolean.toString(b1);
            }
            default -> {
                return obj.toString();
            }
        }
    }

    /**
     * 对比两个字段值是否一致
     * @param: o1
     * @param: o2
     * @return:
     */
    private static boolean compareField(Object o1, Object o2) {
        // 检查两者是否都为空
        if (Objects.isNull(o1) && Objects.isNull(o2)) {
            return true; // 都为空，则认为相等
        }
        boolean result;
        if (o1 != null && o2 != null && o1.getClass().equals(o2.getClass())) {
            switch (o1) {
                case String s1 -> result = !Objects.equals(s1, o2.toString());
                case BigDecimal bd1 -> result = !bd1.equals(o2);
                case Integer i1 -> result = !Objects.equals(i1, o2);
                case Boolean b1 -> result = !Objects.equals(b1, o2);
                case Long l1 -> result = !Objects.equals(l1, o2);
                case LocalDateTime ldt1 -> result = !ldt1.equals(o2);
                default -> result = false;
            }
        } else {
            result = false; // 如果任一为null，则直接返回false
        }
        return result;
    }

    private static String localDateTimeToString(Object obj) {
        if (ObjectUtil.isEmpty(obj)) {
            return null;
        } else {
            DateTimeFormatter df = DateTimeFormatter.ofPattern(DateUtils.YYYY_MM_DD_HH_MM_SS);
            LocalDateTime ld = LocalDateTime.now();
            return df.format(ld);
        }
    }
}