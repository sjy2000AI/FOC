package cn.wilmar.flowable.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.common.enums.MsgPoolCode;
import cn.wilmar.flowable.domain.FlowFormDef;
import cn.wilmar.flowable.domain.dto.FlowNodeInfo;
import cn.wilmar.flowable.domain.oa.WorkflowBaseInfo;
import cn.wilmar.flowable.domain.oa.WorkflowNodeInfoResp;
import cn.wilmar.flowable.domain.vo.FlowFormDefVo;
import cn.wilmar.flowable.domain.vo.OrgInfoVo;
import cn.wilmar.flowable.service.IFlowFormDefService;
import cn.wilmar.flowable.service.IOaService;
import cn.wilmar.flowable.util.CacheHelper;
import cn.wilmar.flowable.util.FlowUtils;
import cn.wilmar.flowable.validate.ValidGroup;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 单据流程管理
 * </p>
 *
 * @author zhoum
 * @date 2024年3月17日 11:15
 */
@Slf4j
@Api(tags = "单据流程管理")
@RestController
@RequestMapping("/flow-form-def")
public class FlowFormDefController extends BaseController {

    private final IFlowFormDefService flowFormDefService;

    private final IOaService oaService;

    private final RedisService redisService;

    @Autowired
    public FlowFormDefController(IFlowFormDefService flowDefinitionService, IOaService oaService, RedisService redisService) {
        this.flowFormDefService = flowDefinitionService;
        this.oaService = oaService;
        this.redisService = redisService;
    }

    @ApiOperation(value = "新增单据流程", httpMethod = "POST")
    @PostMapping
    public R<String> add(@Validated(value = ValidGroup.Create.class) @RequestBody List<FlowFormDefVo> flowFormDefVos) {
        for (FlowFormDefVo flowFormDefVo : flowFormDefVos) {
            flowFormDefService.add(flowFormDefVo);
        }

        return R.ok();
    }

    @ApiOperation(value = "编辑单据流程", httpMethod = "PUT")
    @PutMapping
    public R<String> update(@Validated(value = ValidGroup.Update.class) @RequestBody FlowFormDefVo flowFormDefVo) {
        flowFormDefService.update(flowFormDefVo);
        return R.ok();
    }

    @ApiOperation(value = "批量更新单据流程", httpMethod = "POST")
    @PostMapping(value = "/batchUpdate")
    public R<Boolean> batchUpdate(@Validated(value = ValidGroup.Update.class) @RequestBody List<FlowFormDefVo> flowFormDefVos) {
        return R.ok(flowFormDefService.batchUpdate(flowFormDefVos));
    }

    @ApiOperation(value = "删除单据流程")
    @DeleteMapping(value = "/{defIds}")
    @Log(title = "删除单据流程", businessType = BusinessType.DELETE)
    public R<Boolean> delete(@PathVariable String[] defIds) {
        return R.ok(flowFormDefService.deleteByIds(defIds));
    }

    @ApiOperation(value = "单据流程列表", response = FlowFormDefVo.class)
    @PostMapping(value = "/list")
    public TableDataInfo<FlowFormDefVo> list(@ApiParam(name = "filters", value = "过滤参数") @RequestBody Map<String, MultiVauleFilterVo> filters) {
        try {
            startPage();
            List<FlowFormDef> flowFormDefs = flowFormDefService.list(filters);
            TableDataInfo<FlowFormDef> dataTable = getDataTable(flowFormDefs);
            //由于数据库查询出来的对象跟controller返回的对象不一致，如果要使用分页功能，这里要特殊处理
            TableDataInfo<FlowFormDefVo> finalTableInfo = new TableDataInfo<>();
            finalTableInfo.setCode(dataTable.getCode());
            finalTableInfo.setTotal(dataTable.getTotal());
            finalTableInfo.setMsg(dataTable.getMsg());
            //赋值数据
            List<FlowFormDefVo> flowFormDefVos = new ArrayList<>();
            if(CollUtil.isNotEmpty(flowFormDefs)) {
                for (FlowFormDef flowFormDef : flowFormDefs) {
                    FlowFormDefVo flowFormDefVo = new FlowFormDefVo();
                    BeanUtils.copyProperties(flowFormDef, flowFormDefVo);
                    //拆分组织
                    List<OrgInfoVo> orgInfos = flowFormDefVo.getOrgInfos();
                    String orgId = flowFormDef.getOrgId();
                    String orgName = flowFormDef.getOrgName();
                    if(StringUtils.isNotEmpty(orgId)){
                        String[] orgParts = StringUtils.split(orgId, FlowConstant.splitStr);
                        String[] orgNameParts = orgName.split(FlowConstant.splitStr);
                        // 遍历数组并创建键值对对象，添加到列表中
                        for (int i = 0; i < orgParts.length; i++) {
                            OrgInfoVo orgInfoVo = new OrgInfoVo();
                            orgInfoVo.setOrgId(orgParts[i]);
                            if(orgNameParts != null && orgNameParts.length > i){
                                orgInfoVo.setOrgName(orgNameParts[i]);
                            }

                            orgInfos.add(orgInfoVo);
                        }

                    }

                    flowFormDefVos.add(flowFormDefVo);
                }
            }

            finalTableInfo.setRows(flowFormDefVos);
            return finalTableInfo;
        } catch (Exception e) {
            log.error("查询单据流程失败", e);
            throw new ServiceException(MsgPoolCode.E_GET_FLOW_FORM.getMsg());
        }
    }

    @ApiOperation(value = "获取OA工作流信息", response = WorkflowBaseInfo.class)
    @GetMapping(value = "/oa/workflows")
    public R<List<WorkflowBaseInfo>> searchOAWorkflow() {
        try {
            return R.ok(oaService.searchWorkflow());
        } catch (Exception e) {
            throw new ServiceException(MsgPoolCode.E_GET_OA_FLOW.getMsg());
        }
    }

    @ApiOperation(value = "根据流程获取节点信息")
    @GetMapping("/nodeInfo/{workflowDefIds}")
    public R<List<FlowNodeInfo>> getNodeInfo(@PathVariable String[] workflowDefIds) {
        List<FlowNodeInfo> nodeInfos = new ArrayList<>();
        //1、场景节点: 申请人提交、驳回不重走审批
        List<SysDictData> dicList = redisService.getCacheObject(DictUtils.getCacheKey(FlowConstant.SCENARIO_NODE));
        if(CollUtil.isNotEmpty(dicList)){
            dicList.forEach(dicItem -> {
                FlowNodeInfo nodeInfo = new FlowNodeInfo();
                nodeInfo.setNodeId(dicItem.getDictValue());
                nodeInfo.setNodeName(dicItem.getDictLabel());
                nodeInfo.setGroupnames(dicItem.getDictValue());
                nodeInfos.add(nodeInfo);
            });
        }

        //2、OA流程下的节点信息, 存在多个流程
        if (workflowDefIds == null || workflowDefIds.length <= 0){
            return R.ok(nodeInfos);
        }

        for (String defId : workflowDefIds) {
            WorkflowNodeInfoResp resp = oaService.getWorkflowNodeInfo(defId);
            if (CommonConstants.SUCCESS.equals(resp.getStatus())) {
                //剔除OA的第一个节点, 即创建节点
                List<FlowNodeInfo> oaNodeInfos = resp.getNodeInfos();
                if(CollUtil.isNotEmpty(oaNodeInfos)){
                    oaNodeInfos.removeFirst();
                }

                nodeInfos.addAll(oaNodeInfos);
            }
        }

        return R.ok(nodeInfos);
    }

}
