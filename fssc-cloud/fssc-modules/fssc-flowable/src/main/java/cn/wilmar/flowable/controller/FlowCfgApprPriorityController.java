package cn.wilmar.flowable.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.domain.FlowCfgApprovePriority;
import cn.wilmar.flowable.domain.SysForm;
import cn.wilmar.flowable.service.IFlowCfgApprovePriorityService;
import cn.wilmar.flowable.service.ISysFormService;
import cn.wilmar.flowable.util.CacheHelper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.SysDictData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.flowable.controller
 * @ClassName: FlowCfgApprPriorityController
 * @Description: 移动端审批优先级配置
 * @Author: yangmingrui
 * @CreateAt: 2024-08-28 21:10
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-08-28 21:10
 * @Comments: 移动端审批优先级配置controller
 * @version: V1.0
 */
@Api(tags = "流程优先审批设置接口类")
@RestController
@RequestMapping("/approvePriority")
public class FlowCfgApprPriorityController extends BaseController {

    private final IFlowCfgApprovePriorityService  flowCfgApprovePriorityService;

    private final ISysFormService sysFormService;

    private final RedisService redisService;

    @Autowired
    public FlowCfgApprPriorityController(IFlowCfgApprovePriorityService  flowCfgApprovePriorityService,
                                         ISysFormService sysFormService,
                                         RedisService redisService){
        this.flowCfgApprovePriorityService = flowCfgApprovePriorityService;
        this.sysFormService = sysFormService;
        this.redisService = redisService;
    }

    /**
     * @MethodName: coverData
     * @Description: 覆盖流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 21:09
     * @param: userName 域账号
     * @param: list 待覆盖数据
     * @return: boolean
     */
    @ApiOperation(value = "保存流程优先审批设置", httpMethod = "POST")
    @ExiLog(title = "保存流程优先审批设置", type = InterfaceType.OTHER)
    @PostMapping("/list")
    public R coverData(@ApiParam(name = "list", value = "待保存数据", required = true)
                           @RequestBody @NotEmpty List<FlowCfgApprovePriority> list){
        if(CollUtil.isNotEmpty(list)){
            String userName = SecurityUtils.getUsername();
           if(StringUtils.isNotEmpty(userName)){
                list.forEach(item->item.setUserName(userName));
                flowCfgApprovePriorityService.deleteByUser(userName);
                flowCfgApprovePriorityService.saveOrUpdateBatch(list);
                return R.ok(null,"数据更新成功！");
            }else{
               return R.fail(null,"获取当前用户信息失败！");
           }
        }else{
            return R.fail(null,"数据不能为空！");
        }
    }

    /**
     * @MethodName: queryByUser
     * @Description: 根据用户查询流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 21:21
     * @return: java.util.List<cn.wilmar.flowable.domain.FlowCfgApprovePriority>
     */
    @ApiOperation(value = "查询指定用户流程优先审批设置", httpMethod = "GET")
    @GetMapping("/list")
    public R<List<FlowCfgApprovePriority>> queryByUser(){
        String userName = SecurityUtils.getUsername();
        if(StringUtils.isNotEmpty(userName)){
            return R.ok(flowCfgApprovePriorityService.queryByUser(userName));
        }else{
            return R.fail(null,"获取当前用户信息失败！");
        }

    }

    /**
     * @MethodName: deleteData
     * @Description: 删除流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 21:36
     * @param: list 待删除数据
     * @return: boolean
     */
    @ApiOperation(value = "删除流程优先审批设置", httpMethod = "DELETE")
    @ExiLog(title = "删除流程优先审批设置", type = InterfaceType.OTHER)
    @DeleteMapping("/list")
    public R deleteData(@ApiParam(name = "list", value = "待删除数据", required = true)
                            @RequestBody @NotEmpty @Validated ValidateList<FlowCfgApprovePriority> list){
        if(CollUtil.isNotEmpty(list)){
            if(flowCfgApprovePriorityService.removeBatchByIds(list)){
                return R.ok(null,"删除数据成功！");
            }else{
                return R.fail(null,"删除数据失败！");
            }
        }else{
            return R.fail(null,"删除的数据不能为空！");
        }
    }

    /**
     * @MethodName: deleteByUser
     * @Description: 删除指定用户流程优先审批设置
     * @Author: yangmingrui
     * @Date: 2024/8/28 22:21
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "删除指定用户流程优先审批设置", httpMethod = "DELETE")
    @ExiLog(title = "删除用户流程优先审批设置", type = InterfaceType.OTHER)
    @DeleteMapping("/listAll")
    public R deleteByUser() {
        String userName = SecurityUtils.getUsername();
        if(StringUtils.isNotEmpty(userName)){
            if(flowCfgApprovePriorityService.deleteByUser(userName)){
                return R.ok(null,"删除数据成功！");
            }else{
                return R.fail(null,"删除数据失败！");
            }
        }else{
            return R.fail(null,"获取当前用户信息失败！");
        }
    }

    /**
     * @MethodName: formList
     * @Description: 查询所有流程类型及业务类型清单
     * @Author: yangmingrui
     * @Date: 2024/9/9 22:17
     * @param: sysForm
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.flowable.domain.SysForm>>
     */
    @ApiOperation(value = "查询所有流程类型及业务类型清单", response = SysForm.class)
    @GetMapping("/formList")
    public R<List<SysForm>> formList(SysForm sysForm) {
        List<SysForm> list = sysFormService.selectSysFormList(sysForm);
        if (CollUtil.isNotEmpty(list)) {
            Map<String, SysDictData> formCodeMap = CacheHelper.loadDictMap(redisService, FlowConstant.FORM_TYPE);
            if (CollUtil.isNotEmpty(formCodeMap)) {
                list.forEach(form -> {
                    SysDictData dictData = formCodeMap.get(form.getFormCode());
                    if (dictData != null) {
                        form.setFormName(dictData.getDictLabel());
                    }
                });
            }
        }
        return R.ok(list);
    }

}
