package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.AcrcManualInvoiceHongqiConfig;
import cn.wilmar.acrc.jobhandler.FsscAcrcJob;
import cn.wilmar.acrc.service.IAcrcManualInvoiceHongqiConfigService;
import cn.wilmar.mdm.api.RemoteMdmService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人工开票-红旗配置表 Controller
 *
 * @author yourname
 * @date 2023-xx-xx
 */
@RestController
@RequestMapping("/hongqi/config")
public class AcrcManualInvoiceHongqiConfigController extends BaseController {

    private final IAcrcManualInvoiceHongqiConfigService acrcManualInvoiceHongqiConfigService;
    private final RemoteMdmService remoteMdmService;
    private final FsscAcrcJob fsscAcrcJob;

    @Autowired
    public AcrcManualInvoiceHongqiConfigController(IAcrcManualInvoiceHongqiConfigService acrcManualInvoiceHongqiConfigService, RemoteMdmService remoteMdmService, FsscAcrcJob fsscAcrcJob) {
        this.acrcManualInvoiceHongqiConfigService = acrcManualInvoiceHongqiConfigService;
        this.remoteMdmService = remoteMdmService;
        this.fsscAcrcJob = fsscAcrcJob;
    }

    /**
     * 查询人工开票-红旗配置表列表
     */
    @GetMapping("/list")
    public R<List<AcrcManualInvoiceHongqiConfig>> list(AcrcManualInvoiceHongqiConfig acrcManualInvoiceHongqiConfig) {
        List<AcrcManualInvoiceHongqiConfig> list = acrcManualInvoiceHongqiConfigService.lambdaQuery()
                .eq(StringUtils.isNotEmpty(acrcManualInvoiceHongqiConfig.getType()), AcrcManualInvoiceHongqiConfig::getType, acrcManualInvoiceHongqiConfig.getType())
                .like(StringUtils.isNotEmpty(acrcManualInvoiceHongqiConfig.getMidClass()), AcrcManualInvoiceHongqiConfig::getMidClass, acrcManualInvoiceHongqiConfig.getMidClass())
                .list();
        return R.ok(list);
    }

    /**
     * 新增人工开票-红旗配置表
     */
    @PostMapping
    public R<Boolean> add(@RequestBody AcrcManualInvoiceHongqiConfig acrcManualInvoiceHongqiConfig) {
        String checkStr = acrcManualInvoiceHongqiConfigService.checkValid(acrcManualInvoiceHongqiConfig);
        if (StringUtils.isNotEmpty(checkStr)) {
            throw new ServiceException(checkStr);
        }
        acrcManualInvoiceHongqiConfig.setMidClass(String.join(",", acrcManualInvoiceHongqiConfig.getMidClassList()));
        return R.ok(acrcManualInvoiceHongqiConfigService.saveOrUpdate(acrcManualInvoiceHongqiConfig));
    }

    /**
     * 删除人工开票-红旗配置表
     */
    @DeleteMapping("/remove")
    public R<Boolean> remove(@RequestParam("ids") List<Long> ids) {
        acrcManualInvoiceHongqiConfigService.removeBatchByIds(ids);
        return R.ok();
    }

    @ApiOperation("查询全部有效的物料中类")
    @GetMapping("/getAllMidClass")
    public R<List<MdmMaterialMidClass>> getAllMidClass() {
        return remoteMdmService.getAllMidClass(SecurityConstants.INNER);
    }

    @ApiOperation("查询全部有效的物料中类")
    @GetMapping("/directInvoiceHandler")
    public R<List<MdmMaterialMidClass>> directInvoiceHandler() throws Exception {
        fsscAcrcJob.directInvoiceHandler();
        return R.ok();
    }
}
