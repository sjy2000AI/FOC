package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 价差差异数据批量更新类
 * @Author: xinpu
 * @Date: 2024-03-17 11:34
 * @Version: v1.0
 **/
@ApiModel(value = "SpreadProcBatchUpdateVo", description = "价差差异数据批量更新类")
@Data
public class SpreadProcBatchUpdateVo{
    private List<Map<String, String>> updateList;
    private HashMap<String, MultiVauleFilterVo> filters;
}