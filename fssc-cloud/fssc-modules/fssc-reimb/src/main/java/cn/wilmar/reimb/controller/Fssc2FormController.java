package cn.wilmar.reimb.controller;

import cn.hutool.core.codec.Base64;
import cn.wilmar.reimb.service.IFssc2FormService;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: EPM2.0的相关操作接口
 * @date 2024/9/10 9:07
 */
@Api(tags = "EPM2.0的相关接口")
@RestController
@RequestMapping("/fssc2")
public class Fssc2FormController {

    private final IFssc2FormService fssc2FormService;

    @Autowired
    public Fssc2FormController(IFssc2FormService fssc2FormService) {
        this.fssc2FormService = fssc2FormService;
    }

    @ApiOperation(value = "获取从EPM2.0待办打开的单据URL")
    @GetMapping("/todo/form/url")
    public R<String> getTodoListFormUrl(@ApiParam(value = "单据类型") @RequestParam("formCode") String formCode,
                                        @ApiParam(value = "单据号") @RequestParam("businessId") String businessId,
                                        @ApiParam(value = "流程号") @RequestParam("processId") String processId,
                                        @ApiParam(value = "任务ID") @RequestParam("taskId") String taskId,
                                        @ApiParam(value = "任务类型") @RequestParam("taskType") String taskType) {
        String url = fssc2FormService.getMaycurFormUrl(formCode, businessId, processId, taskId, taskType, "0");
        //将URL通过base64加密后返回给前端
        return R.ok(Base64.encode(url));
    }

    @ApiOperation(value = "获取从EPM2.0已办打开的单据URL")
    @GetMapping("/done/form/url")
    public R<String> getDoneListFormUrl(@ApiParam(value = "单据类型") @RequestParam("formCode") String formCode,
                                        @ApiParam(value = "单据号") @RequestParam("businessId") String businessId,
                                        @ApiParam(value = "流程号") @RequestParam("processId") String processId,
                                        @ApiParam(value = "任务类型") @RequestParam("taskType") String taskType) {
        String url = fssc2FormService.getMaycurFormUrl(formCode, businessId, processId, null, taskType, "1");
        //将URL通过base64加密后返回给前端
        return R.ok(Base64.encode(url));
    }

    @ApiOperation(value = "EPM2.0的扫码投递接口")
    @GetMapping("/wx/scan/qrCode")
    public R<Boolean> saveQrCode(@ApiParam(value = "二维码") @RequestParam("qrCode") String qrCode) {
        return fssc2FormService.saveQrCode(qrCode);
    }

}
