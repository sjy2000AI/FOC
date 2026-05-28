package cn.wilmar.flowable.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqDeleteDraftConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.factory.FlowServiceFactory;
import cn.wilmar.flowable.listener.FlowEventMulticaster;
import cn.wilmar.flowable.rabbitmq.DeleteDraftProducer;
import cn.wilmar.flowable.service.IFlowFormDataService;
import cn.wilmar.flowable.util.FlowUtils;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.annotation.InnerAuth;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程公共表单数据的控制器
 * @date 2024/4/10 13:04
 */
@Api(tags = "流程公共表单数据的控制器")
@RestController
@RequestMapping("/flow-form-data")
public class FlowFormDataController extends BaseController {

    private final IFlowFormDataService flowFormDataService;

    private final DeleteDraftProducer deleteDraftProducer;

    private final RedisService redisService;

    private final FlowServiceFactory flowServiceFactory;

    private final FlowEventMulticaster flowEventMulticaster;

    @Autowired
    public FlowFormDataController(IFlowFormDataService flowFormDataService, DeleteDraftProducer deleteDraftProducer, RedisService redisService, FlowServiceFactory flowServiceFactory, FlowEventMulticaster flowEventMulticaster) {
        this.flowFormDataService = flowFormDataService;
        this.deleteDraftProducer = deleteDraftProducer;
        this.redisService = redisService;
        this.flowServiceFactory = flowServiceFactory;
        this.flowEventMulticaster = flowEventMulticaster;
    }

    //更新or保存formdata数据
    @ApiOperation(value = "按照更新or保存数据")
    @PostMapping("/saveOrUpdate")
    @InnerAuth
    public R<Boolean> saveOrUpdate(@RequestBody FlowFormData flowFormData) {
        FlowFormData formData = flowFormDataService.getByBusinessId(flowFormData.getBusinessId());
        if (null != formData && formData.getId() > 0) {
            //存在数据则更新
            flowFormData.setId(formData.getId());
        }
        return R.ok(flowFormDataService.saveOrUpdate(flowFormData));
    }

    @ApiOperation(value = "保存数据")
    @PostMapping("/save")
    public R<Boolean> save(@RequestBody FlowFormData flowFormData) {
        return R.ok(flowFormDataService.save(flowFormData));
    }

    @ApiOperation(value = "按照businessId更新数据")
    @PutMapping("/updateByBId")
    @InnerAuth
    public R<Boolean> updateByBId(@RequestBody FlowFormData flowFormData) {
        return R.ok(flowFormDataService.updateByBusinessId(flowFormData));
    }

    @ApiOperation(value = "根据当前登录用户域账号查询草稿信息")
    @GetMapping("/getDraft")
    public TableDataInfo<FormCommonData> getDraft(@RequestParam(required = false) String businessId,
                                                  @RequestParam(required = false) String bukrs,
                                                  @RequestParam(required = false) String formCode,
                                                  @RequestParam(required = false) String businessType) {
        startPage();
        List<FlowFormData> flowFormDataList = flowFormDataService.getDraft(businessId, bukrs, formCode,
                businessType);
        TableDataInfo<FlowFormData> tableInfo = getDataTable(flowFormDataList);
        //由于数据库查询出来的对象跟controller返回的对象不一致，如果要使用分页功能，这里要特殊处理
        TableDataInfo<FormCommonData> newTableInfo = new TableDataInfo<>();
        newTableInfo.setCode(tableInfo.getCode());
        newTableInfo.setTotal(tableInfo.getTotal());
        newTableInfo.setMsg(tableInfo.getMsg());
        List<FormCommonData> draftList = FlowUtils.buildDraftData(flowServiceFactory, redisService,
                flowFormDataList);
        newTableInfo.setRows(draftList);
        return newTableInfo;
    }

    @ApiOperation(value = "删除草稿信息", notes = "输入参数只需要传businessId和formCode字段即可")
    @Log(title = "删除草稿", businessType = BusinessType.DELETE)
    @DeleteMapping("/deleteDraft")
    public R<Boolean> deleteDraft(@ApiParam(value = "业务单号数组") @RequestBody @Validated ValidateList<FormCommonData> draftList) {
        String[] businessIds = draftList.stream().map(FormCommonData::getBusinessId).toArray(String[]::new);
        //删除草稿先校验是否发起流程且是超时的情况
        FlowUtils.verifyIsUnknownProc(redisService, List.of(businessIds));
        //删除草稿通知表单
        R<String> rs = flowEventMulticaster.deleteDraft(List.of(businessIds));
        if(Constants.SUCCESS != rs.getCode()){
            return R.fail(rs.getMsg());
        }
        //把删除草稿的消息丢到MQ
        RabbitmqMessageEntity<List<FormCommonData>> messageEntity = new RabbitmqMessageEntity<>();
        messageEntity.setMessageId(IdUtil.fastUUID());
        messageEntity.setTimestamp(DateUtil.now());
        messageEntity.setServiceDescription("删除草稿");
        messageEntity.setRoutingKey(RabbitmqDeleteDraftConfig.ROUTING_KEY);
        messageEntity.setData(draftList);
        deleteDraftProducer.sendMessage(messageEntity);
        return R.ok(flowFormDataService.deleteDraft(businessIds));
    }

    @ApiOperation(value = "根据businessId删除草稿信息")
    @DeleteMapping("/deleteByBids/{businessIds}")
    @InnerAuth
    public R<Boolean> deleteByBids(@PathVariable("businessIds") String[] businessIds) {
        //删除草稿先校验是否发起流程且是超时的情况
        FlowUtils.verifyIsUnknownProc(redisService, List.of(businessIds));
        //删除草稿通知表单
        R<String> rs = flowEventMulticaster.deleteDraft(List.of(businessIds));
        if(Constants.SUCCESS != rs.getCode()){
            return R.fail(rs.getMsg());
        }
        return R.ok(flowFormDataService.deleteDraft(businessIds));
    }

    /**
     * 导出我的草稿
     *
     * @param response 响应
     * @author zhoum
     * @date 2024/6/28 17:25
     */
    @ApiOperation(value = "导出我的草稿")
    @PostMapping("/export/draft")
    public void exportDraft(HttpServletResponse response, @RequestParam(required = false) String businessId,
                            @RequestParam(required = false) String bukrs,
                            @RequestParam(required = false) String formCode,
                            @RequestParam(required = false) String businessType) {
        List<FlowFormData> flowFormDataList = flowFormDataService.getDraft(businessId, bukrs,
                formCode, businessType);
        List<FormCommonData> draftList = FlowUtils.buildDraftData(flowServiceFactory, redisService,
                flowFormDataList);
        ExcelUtil<FormCommonData> util = new ExcelUtil<>(FormCommonData.class);
        util.exportExcel(response, draftList, "我的草稿");
    }

    @ApiOperation(value = "根据businessId查询表单信息")
    @GetMapping("/getMasterDataByBid")
    public R<FlowFormData> getMasterDataByBid(@RequestParam("businessId") String businessId) {
        return R.ok(flowFormDataService.getMasterDataByBid(businessId));
    }
}
