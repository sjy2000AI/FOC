package cn.wilmar.flowable.controller;

import cn.wilmar.flowable.domain.FlowCfgNodeInfo;
import cn.wilmar.flowable.domain.SysForm;
import cn.wilmar.flowable.domain.vo.FlowCfgNodeInfoVo;
import cn.wilmar.flowable.service.FlowCfgNodeInfoService;
import cn.wilmar.flowable.validate.ValidGroup;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.controller
 * @ClassName: FlowCfgNodeInfoController
 * @Description: 单据节点信息配置
 * @Author: zhouming
 * @date: 2024年9月23日 17:07
 * @LastModifiedBy: zhouming
 * @LastModifiedAt: 2024年9月23日 17:07
 * @Comments: 单据节点信息配置controller
 * @version: V1.0
 */
@Api(tags = "节点信息配置接口类")
@RestController
@RequestMapping("/node-info")
public class FlowCfgNodeInfoController extends BaseController {

    private final FlowCfgNodeInfoService flowCfgNodeInfoService;

    @Autowired
    public FlowCfgNodeInfoController(FlowCfgNodeInfoService flowCfgNodeInfoService){
        this.flowCfgNodeInfoService = flowCfgNodeInfoService;
    }

    @ApiOperation(value = "新增或更新节点信息配置", httpMethod = "POST")
    @PostMapping("/saveOrUpdate")
    public R<Boolean> saveOrUpdate(@Validated(value = ValidGroup.Create.class) @RequestBody List<FlowCfgNodeInfoVo> flowNodeInfoVos) {
        List<FlowCfgNodeInfo> cfgNodeInfos = new ArrayList<>();
        for (FlowCfgNodeInfoVo flowNodeInfoVo : flowNodeInfoVos) {
            FlowCfgNodeInfo flowNodeInfo = new FlowCfgNodeInfo();
            BeanUtils.copyProperties(flowNodeInfoVo, flowNodeInfo);
            flowNodeInfo.setIsMobile(flowNodeInfoVo.getIsMobile() ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
            cfgNodeInfos.add(flowNodeInfo);
        }

        return R.ok(flowCfgNodeInfoService.saveOrUpdateBatch(cfgNodeInfos));
    }

    @ApiOperation(value = "删除节点信息配置")
    @DeleteMapping(value = "/{ids}")
    @Log(title = "删除节点信息配置", businessType = BusinessType.DELETE)
    public R<Boolean> delete(@PathVariable Integer[] ids) {
        return R.ok(flowCfgNodeInfoService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 查询节点信息配置
     */
    @ApiOperation(value = "查询节点信息配置", response = SysForm.class)
    @GetMapping("/{formId}")
    public R<List<FlowCfgNodeInfoVo>> formOaFieldList(@PathVariable("formId") Integer formId) {
        List<FlowCfgNodeInfo> nodeInfos = flowCfgNodeInfoService.getNodeInfoByFormId(formId);
        List<FlowCfgNodeInfoVo> nodeInfoVoList = new ArrayList<>();
        for (FlowCfgNodeInfo nodeInfo : nodeInfos) {
            FlowCfgNodeInfoVo nodeInfoVo = new FlowCfgNodeInfoVo();
            BeanUtils.copyProperties(nodeInfo, nodeInfoVo);
            nodeInfoVo.setMobile(CommonConstants.YES_FLAG.equals(nodeInfo.getIsMobile()));
            nodeInfoVoList.add(nodeInfoVo);
        }

        return R.ok(nodeInfoVoList);
    }

    @ApiOperation(value = "根据formId和节点编码查询节点信息配置")
    @GetMapping("/{formId}/{taskNodeId}")
    public R<FlowCfgNodeInfoVo> getNodeInfoByFormIdAndTaskNodeId(@PathVariable("formId") int formId,
                                                                 @PathVariable("taskNodeId") String taskNodeId) {
        return R.ok(flowCfgNodeInfoService.getNodeInfoByFormIdAndTaskNodeId(formId, taskNodeId));
    }
}
