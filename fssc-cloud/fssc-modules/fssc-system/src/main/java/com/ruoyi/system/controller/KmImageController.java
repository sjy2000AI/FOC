package com.ruoyi.system.controller;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.ResponseConstant;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.system.api.domain.vo.EsbResponseResultVO;
import com.ruoyi.system.api.domain.vo.EsbResponseVO;
import com.ruoyi.system.domain.KmImagePath;
import com.ruoyi.system.domain.vo.KmImagePathVO;
import com.ruoyi.system.service.IKmImagePathService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller
 * @ClassName: KmImageController
 * @Description: 影像服务Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-04-25 9:45
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-25 9:45
 * @Comments: 影像服务Controller
 * @version: V1.0
 */
@Api(tags = "影像服务")
@Slf4j
@RestController
@RequestMapping("/kmImage")
public class KmImageController {

    private final IKmImagePathService kmImagePathService;

    @Autowired
    public KmImageController(IKmImagePathService kmImagePathService) {
        this.kmImagePathService = kmImagePathService;
    }

    @ExiLog(title = "保存影像信息", type = InterfaceType.OTHER)
    @ApiOperation(value = "保存影像信息", notes = "保存影像信息", httpMethod = "POST")
    @PostMapping("/list")
    public R<Boolean> saveImageInfo(@ApiParam(name = "input", value = "影像信息", required = true)
                                         @RequestBody List<KmImagePath> input) {
        // 先对数据进行校验
        String checkStr = kmImagePathService.checkData(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        //保存数据
        if(kmImagePathService.saveOrUpdateBatch(input)){
            return R.ok(null, "保存成功！");
        }
        return R.fail("保存失败！");
    }

    @ApiOperation(value = "删除影像信息", notes = "删除影像信息(逻辑删除)", httpMethod = "DELETE")
    @DeleteMapping("/list")
    public R<Boolean> markDelete(@ApiParam(name = "input", value = "影像信息", required = true)
                                         @RequestBody List<KmImagePath> input) {
        // 先对数据进行校验
        String checkStr = kmImagePathService.checkData(input);
        if (StringUtils.isNotEmpty(checkStr)) {
            return R.fail(checkStr);
        }
        kmImagePathService.setMarkDeleInfo(input);
        //保存数据
        if(kmImagePathService.saveOrUpdateBatch(input)){
            return R.ok(null, "保存成功！");
        }
        return R.fail("保存失败！");
    }

    @ExiLog(title = "删除影像信息", type = InterfaceType.OTHER)
    @ApiOperation(value = "根据业务单号删除影像信息", notes = "删除影像信息(物理删除)", httpMethod = "DELETE")
    @DeleteMapping("/{businessId}")
    public R<Boolean> deleteByBusinessId(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                              @PathVariable("businessId") String businessId) {
        if(kmImagePathService.remove(new LambdaUpdateWrapper<KmImagePath>()
                .eq(KmImagePath::getBusinessId, businessId))){
            return R.ok();
        }else{
            return R.fail();
        }
    }

    @ApiOperation(value = "根据业务单号查询影像信息", httpMethod = "GET")
    @GetMapping("/{businessId}")
    public R<List<KmImagePath>> queryImagePath(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                               @PathVariable("businessId") String businessId) {
        return R.ok(kmImagePathService.list(
                new LambdaQueryWrapper<KmImagePath>()
                        .eq(KmImagePath::getBusinessId, businessId)
                        .eq(KmImagePath::getDeleteFlag, 0)
        ));
    }

    @ExiLog(title = "接收影像信息", type = InterfaceType.OTHER)
    @ApiOperation(value = "接收影像信息", notes = "接收影像信息", httpMethod = "POST")
    @PostMapping("/external/list")
    public EsbResponseVO receiveImageInfo(@ApiParam(name = "input", value = "影像信息", required = true)
                                    @RequestBody List<KmImagePathVO> input) {
        if (CollUtil.isEmpty(input)) {
            EsbResponseVO msg = new EsbResponseVO();
            //收款信息为空，或申请人为空，不能发起流程，返回失败消息
            EsbResponseResultVO result = new EsbResponseResultVO();
            result.setResponseCode(ResponseConstant.RESPONSE_CODE_COMM_FAILED);
            result.setResponseDesc("影像信息不能为空！");
            msg.setRspRslt(result);
            return msg;
        }

        return kmImagePathService.receiveImageInfo(input);
    }
}
