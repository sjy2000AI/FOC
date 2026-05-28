package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.vo.MrtlMapFilterVo;
import cn.wilmar.acrc.domain.vo.MrtlMapVo;
import cn.wilmar.acrc.service.IDiffCfgMrtlMapService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description: 物料映射处理接口
 * @Author: xinpu
 * @Date: 2024-01-16 16:44
 * @Version: v1.0
 **/
@Api(tags = "对账物料映射处理接口")
@RestController
@RequestMapping("mrtlMap")
public class MrtlMapController {
    private final IDiffCfgMrtlMapService mrtlMapService;

    @Autowired
    public MrtlMapController(IDiffCfgMrtlMapService mrtlMapService) {
        this.mrtlMapService = mrtlMapService;
    }

    @ApiOperation(value = "保存物料匹配映射关系", httpMethod = "POST")
    @PostMapping
    public R<String> saveMrtlMap(@ApiParam(name = "data", value = "包含：销售组织，事业部，客户编码，物料编码，转换系数", required = true)
                                 @RequestBody @Validated ValidateList<MrtlMapVo> data) {
        // 赋值物料匹配映射关系数据
        List<DiffCfgMrtlMap> entryList = mrtlMapService.handleMrtlMapData(data);
        // 执行保存
        if (mrtlMapService.saveOrUpdateBatch(entryList)) {
            return R.ok(null, "保存物料匹配映射关系成功！");
        } else {
            return R.fail("保存物料匹配映射关系失败！");
        }
    }

    @ApiOperation(value = "删除物料映射关系", httpMethod = "DELETE")
    @DeleteMapping
    public R<Integer> deleteMrtlMap(@ApiParam(name = "data", value = "待删除物料匹配映射关系ID", required = true)
                                    @RequestBody @Validated ValidateList<Integer> data) {
        return R.ok(mrtlMapService.deleteMrtlMap(data));
    }

    @ApiOperation(value = "根据销售组织，事业部，客户编码查询物料映射数据", httpMethod = "GET")
    @GetMapping
    public R<List<DiffCfgMrtlMap>> searchMrtlMap(@ApiParam(name = "vkorg", value = "销售组织", required = true)
                                                 @RequestParam("vkorg") @NotBlank(message = "{vkorg}{canNotEmpty}") String vkorg,
                                                 @ApiParam(name = "bu", value = "事业部", required = true)
                                                 @RequestParam("bu") @NotBlank(message = "{bu}{canNotEmpty}") String bu,
                                                 @ApiParam(name = "kunnr", value = "客户编码", required = true)
                                                 @RequestParam("kunnr") @NotBlank(message = "{kunnr}{canNotEmpty}") String kunnr) {

        return R.ok(mrtlMapService.searchMrtlMap(vkorg, bu, kunnr));
    }

    @ApiOperation(value = "根据销售组织，事业部，客户编码，物料编码查询同组物料转换系数", httpMethod = "POST")
    @PostMapping("/mapData")
    public R<Map<String, BigDecimal>> searchMapByMrtl(@ApiParam(name = "data", value = "包含：销售组织，事业部，客户编码，物料编码", required = true)
                                                      @RequestBody @Validated MrtlMapFilterVo data) {
        return R.ok(mrtlMapService.searchMapByMrtl(data));
    }
}
