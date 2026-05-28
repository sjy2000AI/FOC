package cn.wilmar.mdm.service;

import java.util.List;
import java.util.Set;

/**
 * 产线类别 - 从系统字典获取允许值。
 * 利润预算达成-企业上传 与 产能利用率 分别使用不同字典类型。
 */
public interface ILineCategoryDictService {

    /**
     * 获取某字典类型下所有允许的产线类别值（dictValue 集合）
     * 若缓存未加载则返回空集合，校验时可选择放行或严格校验
     */
    Set<String> getAllowedValues(String dictType);

    /**
     * 按字典排序返回某字典类型下所有产线类别值（dictValue 列表）
     */
    List<String> getOrderedValues(String dictType);

    /**
     * 按字典排序返回某字典类型下所有产线类别标签（dictLabel 列表），用于模板预填行展示
     */
    List<String> getOrderedLabels(String dictType);

    /**
     * 校验产线类别是否在该字典类型允许范围内（支持字典键值或字典标签）
     *
     * @param dictType 字典类型，如 {@link cn.wilmar.mdm.constant.LineCategoryDictConstants#DICT_TYPE_PROFIT_BUDGET_UPLOAD}
     * @param value    用户填写的产线类别（可为字典键值或字典标签）
     * @return true 表示在允许范围内或缓存未加载（放行）；false 表示不在允许范围内
     */
    boolean isValueInDict(String dictType, String value);

    /**
     * 将用户填写的产线类别（字典标签或字典键值）解析为字典键值（英文词根）。
     *
     * @param dictType     字典类型
     * @param labelOrValue 用户填写的产线类别（可为字典标签或字典键值）
     * @return 对应的字典键值；若未匹配则返回原值（或空串）
     */
    String getDictValueByLabelOrValue(String dictType, String labelOrValue);
}
