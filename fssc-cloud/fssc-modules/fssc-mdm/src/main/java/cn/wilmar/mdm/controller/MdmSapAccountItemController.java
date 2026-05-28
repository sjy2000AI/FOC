package cn.wilmar.mdm.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.domain.SapMaterialIdoc;
import cn.wilmar.mdm.service.IMdmSapAccountItemService;
import cn.wilmar.mdm.service.IMdmSapMaterialService;
import cn.wilmar.mdm.service.IMdmSapWbsService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmSapWbs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Api(tags = "总账科目接口")
@RestController
@RequestMapping("/accountItem")
@Validated
public class MdmSapAccountItemController extends BaseController {
    /**
     * 总账科目服务
     */
    private final IMdmSapAccountItemService accountItemService;
    private final IMdmSapWbsService wbsService;
    private final IMdmSapMaterialService sapMaterialService;

    @Autowired
    public MdmSapAccountItemController(IMdmSapAccountItemService accountItemService, IMdmSapWbsService wbsService, IMdmSapMaterialService sapMaterialService) {
        this.accountItemService = accountItemService;
        this.wbsService = wbsService;
        this.sapMaterialService = sapMaterialService;
    }

    /**
     * 获取所有总账科目
     *
     * @return R
     */
    @InnerAuth
    @GetMapping("/inner/getAllAccountItem")
    public R<List<MdmSapAccountItem>> getAllAccountItem() {
        return R.ok(accountItemService.getAllAccountItem());
    }

    @ApiOperation(value = "根据总账科目编码或者描述进行模糊查询,只返回编码和描述字段")
    @GetMapping("/getFilteredAccountItem")
    public R<List<MdmSapAccountItem>> getFilteredAccountItem(@RequestParam("filter")
                                                             @NotEmpty(message = "请输入编码或者描述进行模糊查询")
                                                             String filter) {
        return R.ok(accountItemService.getFilteredAccountItem(filter));
    }

    /**
     * 根据公司代码查询总账科目信息（分页）
     *
     * @param companyCode 公司代码
     * @return 分页结果
     */
    @ApiOperation("根据公司代码查询总账科目信息（分页）")
    @RequiresPermissions("system:accountitem:query")
    @GetMapping("/byCompanyCode")
    public TableDataInfo<MdmSapAccountItem> getByCompanyCode(
            @ApiParam(value = "公司代码", required = true)
            @NotBlank(message = "公司代码不能为空")
            @RequestParam String companyCode) {
        startPage();
        return getDataTable(accountItemService.selectByCompanyCode(companyCode));
    }


    @GetMapping("/test1")
    public void test1(String start, String end) {
        List<MdmSapWbs> mdmSapWbsList = wbsService.getMdmSapWbsFromSap(start, end);
        if (CollUtil.isEmpty(mdmSapWbsList)) {
            return;
        }
        wbsService.receiveSapWbsData(mdmSapWbsList);
    }

    @GetMapping("/test2")
    public void test2(@RequestBody List<SapMaterialIdoc> list) throws Exception {
        sapMaterialService.receiveSapMaterialData(list);
    }
}
