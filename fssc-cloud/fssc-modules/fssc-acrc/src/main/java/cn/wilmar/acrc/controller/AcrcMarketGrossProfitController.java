package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.domain.AcrcMarketGrossProfit;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.AcrcMarketGrossProfitVO;
import cn.wilmar.acrc.service.IAcrcMarketGrossProfitService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.api.domain.MdmSapYwx;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 营销毛利controller
 * @date 2025/6/24 16:18
 */
@Api(tags = "营销毛利表")
@RestController
@RequestMapping("/marketGrossProfit")
public class AcrcMarketGrossProfitController extends BaseController {

    private final IAcrcMarketGrossProfitService acrcMarketGrossProfitService;

    private final RemoteMdmDataService mdmService;

    private final RemoteMdmCustomerService mdmCustomerService;

    @Autowired
    public AcrcMarketGrossProfitController(IAcrcMarketGrossProfitService acrcMarketGrossProfitService, RemoteMdmDataService mdmService, RemoteMdmCustomerService mdmCustomerService) {
        this.acrcMarketGrossProfitService = acrcMarketGrossProfitService;
        this.mdmService = mdmService;
        this.mdmCustomerService = mdmCustomerService;
    }

    @ApiOperation("分页查询营销毛利列表")
    @PostMapping("/list")
    public TableDataInfo<AcrcMarketGrossProfit> list(@RequestBody AcrcMarketGrossProfitVO acrcMarketGrossProfitVO) {
        startPage();
        return getDataTable(acrcMarketGrossProfitService.listByConditions(acrcMarketGrossProfitVO));
    }

    @ApiOperation("查询事业部")
    @GetMapping("/businessUnit/list")
    public R<List<MasterData>> getBusinessUnit() {
        R<List<MdmSapYwx>> ywxList = mdmService.ywxList();
        if (HttpStatus.SUCCESS == ywxList.getCode() && CollUtil.isNotEmpty(ywxList.getData())) {
            return R.ok(
                    ywxList.getData()
                            .stream()
                            .filter(item -> StringUtils.isNotBlank(item.getZzsyb()))
                            .map(item -> new MasterData(item.getZzsyb(), item.getZzsybDes()))
                            .distinct()
                            .toList()
            );
        }
        return R.fail("未查询到事业部信息！");
    }

    @ApiOperation("模糊查询客户")
    @GetMapping("/customer/fuzzy/list")
    public R<List<MasterData>> getCustomer(@RequestParam("filter") String filter) {
        R<List<MdmCustomerBasic>> result = mdmCustomerService.getCustomer(filter, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            return R.ok(
                    result.getData().stream().map(item -> new MasterData(item.getKunnr(), item.getName())).toList()
            );
        }
        return R.fail("未查询到客户信息！");
    }
}
