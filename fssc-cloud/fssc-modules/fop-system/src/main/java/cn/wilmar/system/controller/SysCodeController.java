package cn.wilmar.system.controller;

import cn.wilmar.system.service.ISysCodeService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "生成业务单号")
@Slf4j
@RestController
@RequestMapping("/syscode")
public class SysCodeController {

    @Autowired
    private ISysCodeService syscodeService;

    @ApiOperation(value = "根据自定义生成流水单号")
    @GetMapping("/{codePrefix}")
    public R<String> generateBarcode(@ApiParam(value = "流水前缀") @PathVariable("codePrefix") String codePrefix) {
        try {
            String businessId = syscodeService.generateBusinessId(codePrefix,1L,7L);
            if (StringUtils.isEmpty(businessId)) {
                return R.fail("流水单号生成失败，请联系系统管理员！");
            }
            return R.ok(businessId);
        } catch (Exception e) {
            log.error("流水单号，获取锁失败！", e);
            return R.fail("流水单号生成失败，请联系系统管理员！");
        }
    }
}
