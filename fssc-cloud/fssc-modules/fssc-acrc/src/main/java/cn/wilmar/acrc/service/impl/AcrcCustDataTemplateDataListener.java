package cn.wilmar.acrc.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 客户结算规则导入时的监听类
 * @Author: xinpu
 * @Date: 2025-01-13 13:55
 * @Version: v1.0
 **/
public class AcrcCustDataTemplateDataListener<T> extends AnalysisEventListener<T> {
    // 表头map
    private final Map<Integer, String> headMap = new HashMap<>();
    private boolean isTargetRow = false;
    // 示例数据
    @Getter
    private String checkData = null;
    // 第一行数据
    @Getter
    private T firstRowData;

    public Map<Integer, String> getHead() {
        return headMap;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        if (context.readRowHolder().getRowIndex() == 1) {
            JSONObject jsonObject = JSONUtil.parseObj(data);
            // 校验数据时，移除 notes 字段
            jsonObject.remove("notes");
            this.checkData = jsonObject.toString();
        }
        // 检查是否到达目标行
        if (context.readRowHolder().getRowIndex() == 2) {
            this.firstRowData = data;
        }
    }

    @Override
    public boolean hasNext(AnalysisContext context) {
        if (context.readRowHolder().getRowIndex() == 2) {
            isTargetRow = true;
        }
        // 如果已经读取了目标行的数据，则不再继续处理后续行
        if (isTargetRow) {
            return false;
        }
        return super.hasNext(context);
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        // 处理表头数据
        if (headMap.remove(0, "填写说明")) {
            //删除一列后，需要重新调整表头的索引
            headMap.forEach((k, v) -> this.headMap.put(k - 1, v));
        } else {
            this.headMap.putAll(headMap);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 所有数据解析完成后的操作（如果需要）
    }
}
