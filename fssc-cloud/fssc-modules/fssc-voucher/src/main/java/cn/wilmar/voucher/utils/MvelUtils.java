package cn.wilmar.voucher.utils;

import cn.hutool.extra.expression.engine.mvel.MvelEngine;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.dto.Condition;
import cn.wilmar.voucher.enums.ConditionItemTypeEnum;
import cn.wilmar.voucher.enums.MvelOperatorEnum;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.mvel2.PropertyAccessException;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * MVel工具类
 */
@Slf4j
public class MvelUtils {
    /**
     * 条件表达式模板
     */
    private static final String IF_TEMPLATE = "if(%s){%s}";
    /**
     * 错误信息
     */
    public static final String ERR = "err";

    /**
     * 根据条件列表生成脚本
     *
     * @param conditionList 条件列表
     * @return String
     */
    public static String convertToScript(List<Condition> conditionList) {
        if (CollectionUtils.isEmpty(conditionList)) {
            return null;
        }
        StringJoiner scriptJoiner = new StringJoiner(CommonConstants.BLANK);
        conditionList.forEach(condition -> {
            // 条件解析
            String conditionScript = convertConditionToScript(condition.getConditions());
            if (StringUtils.isBlank(conditionScript)) {
                conditionScript = "true";
            }

            // 结果解析
            String resultScript = convertResultToScript(condition.getResults());

            scriptJoiner.add(String.format(IF_TEMPLATE, conditionScript, resultScript));
        });
        return scriptJoiner.toString();
    }

    /**
     * 根据条件列表生成脚本
     *
     * @param conditionList 条件列表
     * @return String
     */
    public static String convertToScriptNonResult(List<Condition> conditionList) {
        if (CollectionUtils.isEmpty(conditionList)) {
            return null;
        }
        StringJoiner scriptJoiner = new StringJoiner(CommonConstants.BLANK);
        conditionList.forEach(condition -> {
            // 条件解析
            String conditionScript = convertConditionToScript(condition.getConditions());
            if (StringUtils.isBlank(conditionScript)) {
                conditionScript = "true";
            }
            scriptJoiner.add("return " + conditionScript);
        });
        return scriptJoiner.toString();
    }

    /**
     * 提交转换脚本
     *
     * @param conditionItems 条件列表
     * @return String
     */
    private static String convertConditionToScript(List<Condition.ConditionItem> conditionItems) {
        if (CollectionUtils.isEmpty(conditionItems)) {
            return "";
        }

        StringJoiner conditionJoiner = new StringJoiner(CommonConstants.BLANK);
        
        // 用于暂存当前正在构建的表达式片段中的字段和操作符
        List<String> currentSegmentCodes = new ArrayList<>();

        for (int i = 0; i < conditionItems.size(); i++) {
            Condition.ConditionItem item = conditionItems.get(i);
            String type = item.getType();
            String code = item.getCode();

            if (ConditionItemTypeEnum.CONNECTOR.getCode().equals(type)) {
                // 如果是连接符，先将之前积累的表达式片段拼接完成并加入主表达式
                if (!currentSegmentCodes.isEmpty()) {
                    conditionJoiner.add(String.join(" ", currentSegmentCodes));
                    currentSegmentCodes.clear();
                }
                // 添加连接符 (AND / OR)
                conditionJoiner.add(code);
            } else if (ConditionItemTypeEnum.OPERATOR.getCode().equals(type)) {
                // 处理操作符，并获取跳过的节点数量
                int skipCount = handleOperatorLogic(conditionItems, i, currentSegmentCodes);
                // 跳过已处理的右侧操作数
                i += skipCount;
            } else {
                currentSegmentCodes.add(code);
            }
        }

        // 处理最后剩余的片段
        if (!currentSegmentCodes.isEmpty()) {
            conditionJoiner.add(String.join(" ", currentSegmentCodes));
        }

        return conditionJoiner.toString();
    }

    /**
     * 处理操作符逻辑，将字段、操作符、值转换为具体的 MVEL 表达式
     *
     * @param conditionItems 完整条件列表
     * @param operatorIndex  当前操作符在列表中的索引
     * @param segmentCodes   当前段落的代码列表，用于接收生成的表达式
     * @return 返回右侧操作数消耗的节点数量，以便主循环跳过
     */
    private static int handleOperatorLogic(List<Condition.ConditionItem> conditionItems, int operatorIndex, List<String> segmentCodes) {
        Condition.ConditionItem operatorItem = conditionItems.get(operatorIndex);
        String opCode = operatorItem.getCode();

        if (segmentCodes.isEmpty()) {
            log.warn("操作符前未找到左操作数：{}", opCode);
            return 0;
        }
        
        String leftOperand = segmentCodes.remove(segmentCodes.size() - 1);
        String rightOperand;
        int consumedCount = 0;

        if (MvelOperatorEnum.IS_NULL.getCode().equals(opCode)) {
            segmentCodes.add("MvelUtils.isBlank(" + leftOperand + ")");
        } else if (MvelOperatorEnum.NON_NULL.getCode().equals(opCode)) {
            segmentCodes.add("!MvelUtils.isBlank(" + leftOperand + ")");
        } else if (MvelOperatorEnum.CONTAINS.getCode().equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, false);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("MvelUtils.contains(" + leftOperand + "," + rightOperand + ")");
        } else if (MvelOperatorEnum.NON_CONTAINS.getCode().equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, false);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("!MvelUtils.contains(" + leftOperand + "," + rightOperand + ")");
        } else if (MvelOperatorEnum.BELONG.getCode().equals(opCode)) {
            // belong 需要可变参数，例如：belong(field, 'v1', 'v2')
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, true);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("MvelUtils.belong(" + leftOperand + "," + rightOperand + ")");
        } else if (MvelOperatorEnum.NON_BELONG.getCode().equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, true);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("!MvelUtils.belong(" + leftOperand + "," + rightOperand + ")");
        } /*else if (MvelOperatorEnum.ABS.getCode().equals(opCode)) {
            segmentCodes.add("!MvelUtils.abs(" + leftOperand + ")");
        } else if (MvelOperatorEnum.MULTIPLY.getCode().equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, false);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("!MvelUtils.multiply(" + rightOperand + "," + leftOperand + ")");
        }*/ else if ("==".equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, true);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("MvelUtils.equals(" + leftOperand + "," + rightOperand + ")");
        } else if ("!=".equals(opCode)) {
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, true);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add("!MvelUtils.equals(" + leftOperand + "," + rightOperand + ")");
        } else {
            // 普通操作符 (==, !=, >, <, >=, <= 等)，右侧通常为单个值或拼接表达式
            if ("&lt;".equals(opCode)) {
                opCode = "<";
            }
            if ("&gt;".equals(opCode)) {
                opCode = ">";
            }
            RightOperandResult result = getRightOperandWithCount(conditionItems, operatorIndex, false);
            rightOperand = result.value;
            consumedCount = result.count;
            segmentCodes.add(leftOperand);
            segmentCodes.add(opCode);
            segmentCodes.add(rightOperand);
        }
        
        return consumedCount;
    }

    /**
     * 内部类，用于返回解析结果和消耗的数量
     */
    private static class RightOperandResult {
        String value;
        int count;
        public RightOperandResult(String value, int count) {
            this.value = value;
            this.count = count;
        }
    }

    /**
     * 获取操作符右侧的操作数及消耗的节点数量
     * 
     * @param conditionItems 完整条件列表
     * @param operatorIndex  当前操作符索引
     * @param isVarArgs      是否为可变参数模式（如 belong）。true: 使用逗号分隔多个参数; false: 使用加号拼接字符串
     * @return 包含格式化后的右侧参数字符串和消耗节点数量的对象
     */
    private static RightOperandResult getRightOperandWithCount(List<Condition.ConditionItem> conditionItems, int operatorIndex, boolean isVarArgs) {
        StringBuilder valueBuilder = new StringBuilder();
        boolean first = true;
        int count = 0;
        
        for (int i = operatorIndex + 1; i < conditionItems.size(); i++) {
            Condition.ConditionItem item = conditionItems.get(i);
            String type = item.getType();
            
            // 遇到新的操作符或连接符，停止解析当前操作数的右侧部分
            if (ConditionItemTypeEnum.OPERATOR.getCode().equals(type) || ConditionItemTypeEnum.CONNECTOR.getCode().equals(type)) {
                break;
            }
            
            if (ConditionItemTypeEnum.VALUE.getCode().equals(type) || ConditionItemTypeEnum.FIELD.getCode().equals(type)) {
                String valCode = item.getCode();
                
                if (!first) {
                    if (isVarArgs) {
                        // 可变参数模式：用逗号分隔，如 'val1', 'val2'
                        valueBuilder.append(", ");
                    } else {
                        // 字符串拼接模式：用加号连接，如 'val1' + field2
                        valueBuilder.append("+");
                    }
                }
                valueBuilder.append(valCode);
                first = false;
                count++;
            }
        }
        
        return new RightOperandResult(valueBuilder.toString(), count);
    }

    /**
     * 结果转换脚本
     *
     * @param resultItems 结果列表
     * @return String
     */
    private static String convertResultToScript(List<Condition.ConditionItem> resultItems) {
        StringJoiner resultJoiner = new StringJoiner(CommonConstants.BLANK);
        if (!CollectionUtils.isEmpty(resultItems)) {
            String value = "";
            List<Condition.ConditionItem> valueItems = resultItems.stream().filter(item -> item.getType().equals(ConditionItemTypeEnum.VALUE.getCode())).toList();
            if (valueItems.size() > 1) {
                Condition.ConditionItem first = valueItems.stream().findFirst().get();
                value = "MvelUtils.concat(" + getCode(first);
                for (int i = 1; i < valueItems.size(); i++) {
                    value += "," + getCode(valueItems.get(i));
                }
                value += ")";
            } else {
                StringJoiner valueJoiner = new StringJoiner("+");
                resultItems.stream().filter(item -> item.getType().equals(ConditionItemTypeEnum.VALUE.getCode())).forEach(fieldItem -> {
                    valueJoiner.add(getCode(fieldItem));
                });
                value = valueJoiner.toString();
            }
            resultItems.forEach(resultItem -> {
                if (resultItem.getType().equals(ConditionItemTypeEnum.VALUE.getCode())) {
                    return;
                }
                resultJoiner.add(resultItem.getCode());
            });
            resultJoiner.add(value);
            resultJoiner.add(CommonConstants.SEMICOLON);
        }
        return resultJoiner.toString();
    }

    private static String getCode(Condition.ConditionItem item) {
        return item.getCode();
    }

    /**
     * 执行脚本
     *
     * @param exp    条件列表
     * @param params 参数
     */
    public static Object execute(String exp, Map<String, Object> params) {
        if (StringUtils.isBlank(exp)) {
            throw new ServiceException("条件表达式不能为空");
        }
        if (Objects.isNull(params)) {
            throw new ServiceException("参数不能为空");
        }
        try {
            params.put("MvelUtils", MvelUtils.class);
            params.put(ERR, "");
            MvelEngine mvelEngine = new MvelEngine();
            Object result = mvelEngine.eval(exp, params, null);
            String err = params.get(ERR).toString();
            if (StringUtils.isNotEmpty(err)) {
                throw new ServiceException(err);
            }
            return result;
        } catch (PropertyAccessException e) {
            return null;
        } catch (ServiceException e) {
            log.error("执行脚本返回异常信息", e);
            throw e;
        } catch (Exception e) {
            log.error("执行脚本异常", e);
            //throw new ServiceException(e.getMessage());
            return null;
        }
    }

    /**
     * 判断字符串是否空
     *
     * @param cs 字符串
     * @return boolean
     */
    public static boolean isBlank(CharSequence cs) {
        if (cs == null) {
            return true;
        }
        for (int i = 0; i < cs.length(); ++i) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串是否空
     *
     * @param o 字符串
     * @return boolean
     */
    public static boolean isBlank(Object o) {
        if (o == null) {
            return true;
        }
        if(o instanceof String string){
            return isBlank(string);
        }
        if(o instanceof List list){
            return isBlank(list);
        }
        return true;
    }

    /**
     * 判断集合是否空
     *
     * @param cs 字符串
     * @return boolean
     */
    public static boolean isBlank(Collection<?> cs) {
        if (cs == null) {
            return true;
        }
        if (cs.isEmpty()) {
            return true;
        }
        for (Object c : cs) {
            if (c instanceof String string) {
                return isBlank(string);
            }
            if (c instanceof List list) {
                return isBlank(list);
            }
        }
        return false;
    }

    /**
     * 判断包含关系
     *
     * @param o 字符串
     * @return boolean
     */
    public static boolean contains(Object o, String cs) {
        if (o == null || cs == null) {
            return false;
        }
        List arr;
        if (o instanceof List list) {
            arr = list;
        } else if (o instanceof String str) {
            arr = Arrays.asList(str.split(","));
        } else {
            return false;
        }
        return arr.contains(cs);
    }

    /**
     * 判断包含关系
     *
     * @param cs 字符串
     * @return boolean
     */
    public static boolean belong(String cs, String... arr) {
        if (arr == null || cs == null) {
            return false;
        }
        return Arrays.asList(arr).contains(cs);
    }

    public static boolean equals(Object o2, Object o1) {
        return StringUtils.equals(o1 + "", o2 + "");
    }

    /**
     * 字符串截取
     *
     * @param obj 字符串
     * @return boolean
     */
    public static Object subString(Object obj, int beginIndex, int endIndex) {
        if (Objects.isNull(obj)) {
            return "";
        }
        if (beginIndex < 0) {
            beginIndex = 0;
        }
        if (obj instanceof List list) {
            List result = new ArrayList<>();
            for (Object o : list) {
                String str = o.toString();
                if (endIndex > str.length()) {
                    endIndex = str.length();
                }
                if (beginIndex > endIndex) {
                    result.add("");
                } else {
                    result.add(str.substring(beginIndex, endIndex));
                }
            }
            return result;
        } else {
            String str = obj.toString();
            if (endIndex > str.length()) {
                endIndex = str.length();
            }
            if (beginIndex > endIndex) {
                return "";
            }
            return str.substring(beginIndex, endIndex);
        }
    }

    /**
     * 取绝对值
     *
     * @param o 字符串
     * @return boolean
     */
    public static Object abs(Object o) {
        if (Objects.nonNull(o)) {
            if (o instanceof List list) {
                List result = new ArrayList<>();
                list.forEach(item -> result.add(abs(item)));
                return result;
            } else {
                return new BigDecimal(o.toString()).abs();
            }
        }
        return o;
    }

    /**
     * 两个数值相乘
     *
     * @param o1 第一个操作数
     * @param o2 第二个操作数
     * @return 相乘结果的字符串形式
     */
    public static Object multiply(Object o1, Object o2) {
        if (o1 == null || o2 == null) {
            return "0";
        }
        try {
            // 转换第一个操作数
            Object d1;
            if (o1 instanceof List list) {
                List result = new ArrayList<>();
                list.forEach(item -> result.add(new BigDecimal(item.toString())));
                d1 = result;
            } else {
                d1 = new BigDecimal(o1.toString());
            }
            // 转换第二个操作数
            BigDecimal d2 = new BigDecimal(o2.toString());
            if (d1 instanceof List list) {
                List result = new ArrayList<>();
                list.forEach(item -> result.add(String.valueOf(new BigDecimal(item.toString()).multiply(d2))));
                return result;
            } else {
                return String.valueOf(new BigDecimal(d1.toString()).multiply(d2));
            }
        } catch (NumberFormatException e) {
            return "0";
        }
    }

    /**
     * 拼接字符串
     *
     * @param o1 源对象
     * @param o2 拼接对象
     * @return Object
     */
    public static Object concat(Object o1, Object... o2) {
        if (Objects.isNull(o1)) {
            return null;
        }
        if (Objects.isNull(o2)) {
            return o1;
        }
        Integer length = getMaxLength(o1, o2);
        List result = new ArrayList();
        for (int i = 0; i < length; i++) {
            StringBuilder sb = new StringBuilder();
            if (o1 instanceof List list) {
                if (list.size() >= i + 1) {
                    sb.append(list.get(i));
                } else {
                    sb.append("");
                }
                for (Object o : o2) {
                    if (o instanceof List arr) {
                        if (arr.size() >= i + 1) {
                            sb.append(arr.get(i).toString());
                        } else {
                            sb.append("");
                        }
                    } else {
                        sb.append(o.toString());
                    }
                }
            } else {
                sb.append(o1);
                for (Object o : o2) {
                    if (o instanceof List arr) {
                        if (arr.size() >= i + 1) {
                            sb.append(arr.get(i).toString());
                        } else {
                            sb.append("");
                        }
                    } else {
                        sb.append(o.toString());
                    }
                }
            }
            result.add(sb.toString());
        }
        return result;
    }

    /**
     * 获取最大长度数组长度
     *
     * @return 最大长度
     */
    public static Integer getMaxLength(Object o1, Object... arr) {
        int size = 1;
        if (o1 instanceof List list && list.size() > size) {
            size = list.size();
        }
        for (Object obj : arr) {
            if (obj instanceof List list && list.size() > size) {
                size = list.size();
            }
        }
        return size;
    }

    public static void main(String[] args) {
        List<Condition> conditionList = new ArrayList<>();
        /*Condition condition = new Condition();
        List<Condition.ConditionItem> conditions = new ArrayList<>();
        Condition.ConditionItem conditionItem = new Condition.ConditionItem();
        conditionItem.setCode("deliveryTime");
        conditionItem.setType(ConditionItemTypeEnum.FIELD.getCode());
        conditionItem.setMetadata(List.of("buss", "head"));
        Condition.ConditionItem conditionItem1 = new Condition.ConditionItem();
        conditionItem1.setCode("==");
        conditionItem1.setType(ConditionItemTypeEnum.OPERATOR.getCode());
        Condition.ConditionItem conditionItem2 = new Condition.ConditionItem();
        conditionItem2.setCode("'array1'");
        conditionItem2.setType(ConditionItemTypeEnum.VALUE.getCode());
        Condition.ConditionItem conditionItem3 = new Condition.ConditionItem();
        conditionItem3.setCode("','");
        conditionItem3.setType(ConditionItemTypeEnum.VALUE.getCode());
        Condition.ConditionItem conditionItem4 = new Condition.ConditionItem();
        conditionItem4.setMetadata(List.of("temp", "1"));
        conditionItem4.setCode("xxxTime");
        conditionItem4.setType(ConditionItemTypeEnum.VALUE.getCode());
        conditions.add(conditionItem);
        conditions.add(conditionItem1);
        conditions.add(conditionItem2);
        conditions.add(conditionItem3);
        conditions.add(conditionItem4);

        List<Condition.ConditionItem> results = new ArrayList<>();
        Condition.ConditionItem resultItem = new Condition.ConditionItem();
        resultItem.setCode("createTime");
        resultItem.setType(ConditionItemTypeEnum.FIELD.getCode());
        Condition.ConditionItem resultItem1 = new Condition.ConditionItem();
        resultItem1.setCode("=");
        resultItem1.setType(ConditionItemTypeEnum.OPERATOR.getCode());
        Condition.ConditionItem resultItem2 = new Condition.ConditionItem();
        resultItem2.setCode("'123'");
        resultItem2.setType(ConditionItemTypeEnum.VALUE.getCode());
        Condition.ConditionItem resultItem3 = new Condition.ConditionItem();
        resultItem3.setCode("'$'");
        resultItem3.setType(ConditionItemTypeEnum.VALUE.getCode());
        Condition.ConditionItem resultItem4 = new Condition.ConditionItem();
        resultItem4.setCode("MvelUtils.subString('123456789',1,5)");
        resultItem4.setType(ConditionItemTypeEnum.VALUE.getCode());
        results.add(resultItem);
        results.add(resultItem1);
        results.add(resultItem2);
        results.add(resultItem3);
        results.add(resultItem4);
        condition.setConditions(conditions);
        condition.setResults(results);
        conditionList.add(condition);*/
        String json = """
                [
                  {
                    "conditions": [
                      {
                        "type": "VALUE",
                        "code": "head$billNo",
                        "metadata": [
                          "business",
                          "payee",
                          "payee$payeeNo"
                        ],
                        "name": "收款方账号"
                      },
                      {
                        "type": "OPERATOR",
                        "code": "isNull",
                        "name": "为空"
                      }
                    ],
                    "results": [
                      {
                        "type": "FIELD",
                        "code": "jizhangma$2$1$1",
                        "name": "记账码"
                      },
                      {
                        "type": "OPERATOR",
                        "code": "=",
                        "name": "等于"
                      },
                      {
                        "code": "array1",
                        "name": "费用类型",
                        "valueType": "2",
                        "metadata": [
                          "business",
                          "arExpense",
                          "arExpense$expenseType"
                        ],
                        "type": "VALUE"
                      },
                      {
                        "code": "$",
                        "name": "$",
                        "valueType": "1",
                        "metadata": [],
                        "type": "VALUE"
                      },
                      {
                        "code": "arExpense$contractTermsSubId",
                        "name": "费用类型",
                        "valueType": "2",
                        "metadata": [
                          "business",
                          "arExpense",
                          "arExpense$expenseType"
                        ],
                        "type": "VALUE"
                      }
                    ]
                  }
                ]
                """;
        /*conditionList = JSONUtil.toList(json, Condition.class);
        String script = convertToScript(conditionList);

        Map<String, Object> params = new HashMap<>();
        params.put("head$billNo", "");
        params.put("array1", Lists.newArrayList("2021-09-01", "2021-09-02"));
        params.put("arExpense$contractTermsId", "array1,2021-09-01");
        params.put("arExpense$contractTermsSubId", "2021-09-01");
        Object result = execute(script, params);*/
        /*List list = new ArrayList();
        list.add(1);
        list.add(-2);
        list.add(-3L);
        list.add(-3.1F);
        list.add(-3.2D);
        list.add("-9");
        Object o = multiply("-8",-1);*/

        String exp = "if(!MvelUtils.isBlank(hkont$2) ){itemTxt$2 = '111' ;} if(hkont$2 == 7004301){itemTxt$2 = '2222' ;}";
        Map<String, Object> params = new HashMap<>();
        params.put("hkont$2", "333");
        //params.put("array1", Lists.newArrayList("2021-09-01", "2021-09-02"));
        params.put("hkont$2$1$1", "");
        params.put("arExpense$isYtgd", 0);
        params.put("arExpense$amount", "-9");
        exp = "if(( MvelUtils.belong(arExpense$deductionType,'contractFee','nonContractFee','returnRedInvoice') && MvelUtils.equals(arExpense$isYtgd,'1') ) || ( MvelUtils.belong(arExpense$deductionType,'temporaryDeduction','notMatched') ) || ( MvelUtils.equals(arExpense$deductionType,'errorDeduction') && arExpense$amount < 0 )){hkont$2$1$1 = '0002806047' ;} if(MvelUtils.belong(arExpense$deductionType,'contractFee','nonContractFee') && MvelUtils.equals(arExpense$isYtgd,'1')){hkont$2$1$1 = '0007009026' ;} if(( MvelUtils.equals(arExpense$deductionType,'errorDeduction') && arExpense$amount > 0 ) || ( MvelUtils.equals(arExpense$deductionType,'returnRedInvoice') && MvelUtils.equals(arExpense$isYtgd,'1') )){hkont$2$1$1 = '0002805340' ;} if(MvelUtils.equals(arExpense$deductionType,'feeCharge')){hkont$2$1$1 = '0008901001' ;}";
        params.put("arExpense$deductionType", "nonContractFee");
        Object result = execute(exp, params);
        System.out.println();
    }
}
