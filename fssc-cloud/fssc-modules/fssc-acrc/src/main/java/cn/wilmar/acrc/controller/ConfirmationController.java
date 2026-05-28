package cn.wilmar.acrc.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.ConfirmationConstant;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.vo.ConfirmationExportVO;
import cn.wilmar.acrc.domain.vo.ConfirmationFormVO;
import cn.wilmar.acrc.domain.vo.ConfirmationQueryVO;
import cn.wilmar.acrc.service.IAcrcFormConfirmationHeadService;
import cn.wilmar.acrc.service.IAcrcFormConfirmationItemService;
import cn.wilmar.acrc.service.IAcrcFormConfirmationService;
import cn.wilmar.acrc.util.DictUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: ConfirmationController
 * @Description: 询证函Controller
 * @Author: yangmingrui
 * @CreateAt: 2025-04-08 18:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-08 18:19
 * @Comments: 询证函Controller
 * @version: V1.0
 */
@Api(tags = "询证函接口服务")
@RestController
@RequestMapping("/confirmation")
public class ConfirmationController extends BaseController {

    private final IAcrcFormConfirmationHeadService confirmationHeadService;
    private final IAcrcFormConfirmationItemService confirmationItemService;
    private final IAcrcFormConfirmationService confirmationService;

    @Autowired
    public ConfirmationController(IAcrcFormConfirmationHeadService confirmationHeadService,
                                  IAcrcFormConfirmationItemService confirmationItemService,
                                  IAcrcFormConfirmationService confirmationService) {
        this.confirmationHeadService = confirmationHeadService;
        this.confirmationItemService = confirmationItemService;
        this.confirmationService = confirmationService;
    }

    /**
     * @MethodName: getPageInitData
     * @Description: 获取页面初始化数据
     * @Author: yangmingrui
     * @Date: 2025/4/9 13:43
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.util.List < cn.wilmar.acrc.domain.dto.DicDataDto>>>
     */
    @ApiOperation(value = "获取页面初始化数据", httpMethod = "GET")
    @GetMapping("/pageInitData")
    public R<Map<String, List<DicDataDto>>> getPageInitData() {
        return R.ok(DictUtil.getDicData(
                ConfirmationConstant.DICT_TYPE_CONFIRMATION_RESULT,
                ConfirmationConstant.DICT_TYPE_DIFF_REASON));
    }

    /**
     * @MethodName: getHeadData
     * @Description: 根据业务单号查询单据
     * @Author: yangmingrui
     * @Date: 2025/4/9 13:43
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.AcrcFormConfirmationHead>
     */
    @ApiOperation(value = "根据业务单号查询单据", httpMethod = "GET")
    @GetMapping("/head/{businessId}")
    public R<AcrcFormConfirmationHead> getHeadData(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                                       @PathVariable("businessId") String businessId){
        return R.ok(confirmationHeadService.getOne(
                new LambdaQueryWrapper<AcrcFormConfirmationHead>()
                        .eq(AcrcFormConfirmationHead::getBusinessId, businessId)
                        .last("limit 1")
        ));
    }

    /**
     * @MethodName: searchItemData
     * @Description: 根据业务单号查询单据行项目明细-分页
     * @Author: yangmingrui
     * @Date: 2025/4/9 13:44
     * @param: businessId
     * @param: filters
     * @return: com.ruoyi.common.core.web.page.TableDataInfo<cn.wilmar.acrc.domain.AcrcFormConfirmationItem>
     */
    @ApiOperation(value = "根据业务单号查询单据行项目明细-分页", httpMethod = "POST")
    @PostMapping("/items/{businessId}")
    public TableDataInfo<AcrcFormConfirmationItem> searchItemData(
            @ApiParam(name = "businessId", value = "业务单号", required = true)
            @PathVariable("businessId") String businessId,
            @ApiParam(name = "filters", value = "过滤参数")
            @RequestBody Map<String, MultiVauleFilterVo> filters) {
        // 分页查询
        startPage();
        return getDataTable(confirmationItemService.searchDataByBusinessId(businessId, filters));
    }

    @ApiOperation(value = "根据业务单号查询单据行项目明细-分页(无流程)", httpMethod = "POST")
    @PostMapping("/items/noProc")
    public TableDataInfo<AcrcFormConfirmationItem> searchItemDataNoProc(
            @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出", required = true)
            @RequestBody ConfirmationExportVO body) {
        // 分页查询
        startPage();
        return getDataTable(confirmationService.querItems(body.getFilter(), body.getMultiFilters()));
    }

    /**
     * @MethodName: updateBizHead
     * @Description: 更新业务抬头信息
     * @Author: yangmingrui
     * @Date: 2025/4/9 13:44
     * @param: data
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "更新业务抬头信息", httpMethod = "POST")
    @PostMapping("/head")
    @Log(title = "变更询证函抬头", businessType = BusinessType.UPDATE)
    public R updateBizHead(@ApiParam(name = "data", value = "业务抬头信息", required = true)
                            @RequestBody AcrcFormConfirmationHead data) {
        // 更新业务抬头信息
        if (confirmationHeadService.saveOrUpdate(data)) {
            return R.ok(MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    /**
     * @MethodName: saveAndUpdateItem
     * @Description: 保存或更新行项目信息
     * @Author: yangmingrui
     * @Date: 2025/4/9 13:45
     * @param: data
     * @return: com.ruoyi.common.core.domain.R
     */
    @ApiOperation(value = "变更单据（含新增和更新）", httpMethod = "POST")
    @PostMapping("/items")
    @Log(title = "变更询证函明细", businessType = BusinessType.UPDATE)
    public R saveAndUpdateItem(@ApiParam(name = "data", value = "询证函行项目信息", required = true)
                               @RequestBody @Validated ValidateList<AcrcFormConfirmationItem> data) {
        // 保存业务数据
        if (confirmationItemService.saveOrUpdateBatch(data)) {
            return R.ok(MessageUtil.getMessage(MessageConstant.SAVE_SUCCESS));
        } else {
            return R.fail(MessageUtil.getMessage(MessageConstant.SAVE_FAILED));
        }
    }

    /**
     * @MethodName: exportItemByBusinessId
     * @Description: 根据业务单号导出单据行项目明细
     * @Author: yangmingrui
     * @Date: 2025/4/15 10:20
     * @param: response
     * @param: businessId
     * @param: body
     */
    @ApiOperation(value = "导出关询证函行项目明细信息", httpMethod = "POST")
    @PostMapping("/item/excel/{businessId}")
    public void exportItemByBusinessId(HttpServletResponse response,
                                       @ApiParam(name = "businessId", value = "业务单号", required = true)
                               @PathVariable("businessId") String businessId,
                                       @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出")
                               @RequestBody ConfirmationExportVO body) {
        ExcelUtil<AcrcFormConfirmationItem> util = new ExcelUtil<>(AcrcFormConfirmationItem.class);
        // 默认勾选数据
        String sheetName = "询证函明细-勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<AcrcFormConfirmationItem> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "询证函明细-所有数据";
            data = confirmationItemService.searchDataByBusinessId(businessId, null);
        }
        List<String> hideColumns = util.getHideColumns(AcrcFormConfirmationItem.class, columns);
        util.hideColumn(hideColumns.toArray(new String[0]));
        util.exportExcel(response, data, sheetName);
    }

    /**
     * @MethodName: exportItemNoProc
     * @Description: 导出关询证函行项目明细信息(无流程)
     * @Author: yangmingrui
     * @Date: 2025/4/15 21:34
     * @param: response
     * @param: body
     */
    @ApiOperation(value = "导出关询证函行项目明细信息(无流程)", httpMethod = "POST")
    @PostMapping("/item/excel/noProc")
    public void exportItemNoProc(HttpServletResponse response,
                                 @ApiParam(name = "data", value = "导出数据参数，勾选数据有值时，仅导出勾选数据，否则按其他条件查询后导出", required = true)
                                 @RequestBody ConfirmationExportVO body) {
        ExcelUtil<AcrcFormConfirmationItem> util = new ExcelUtil<>(AcrcFormConfirmationItem.class);
        // 默认勾选数据
        String sheetName = "询证函明细-勾选数据";
        List<TableColumn> columns = body.getColumns();
        List<AcrcFormConfirmationItem> data = body.getData();
        if (CollUtil.isEmpty(data)) {
            sheetName = "询证函明细-所有数据";
            data = confirmationService.querItems(body.getFilter(), body.getMultiFilters());
        }
        List<String> hideColumns = util.getHideColumns(AcrcFormConfirmationItem.class, columns);
        util.hideColumn(hideColumns.toArray(new String[0]));
        util.exportExcel(response, data, sheetName);
    }

    /**
     * @MethodName: complementFormHead
     * @Description: 手动触发询证补全抬头信息
     * @Author: yangmingrui
     * @Date: 2025/4/17 16:33
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.vo.ConfirmationFormVO>
     */
    @ApiOperation(value = "手动触发询证补全抬头信息", httpMethod = "POST")
    @PostMapping("/manualFormHead")
    public R<ConfirmationFormVO> complementFormHead(@ApiParam(name = "filter", value = "询证条件", required = true)
                                                        @RequestBody ConfirmationQueryVO filter){
        if (null == filter || (StringUtils.isEmpty(filter.getBukrs()) && StringUtils.isEmpty(filter.getKunnr())
                && null == filter.getDeadLine())) {
            return R.fail("询证条件不能为空！");
        }
        return R.ok(confirmationService.complementFormHead(filter));
    }

    /**
     * @MethodName: submit
     * @Description: 提交客户询证流程
     * @Author: yangmingrui
     * @Date: 2025/4/18 16:10
     * @param: nodeType
     * @param: confirmationFormVO
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.CommFormSaveRespDto>
     */
    @ApiOperation(value = "提交客户询证流程", httpMethod = "POST")
    @PostMapping("/submit/{nodeType}")
    @Log(title = "客户询证流程提交", businessType = BusinessType.OTHER)
    public R<CommFormSaveRespDto> submit(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                         @PathVariable("nodeType") String nodeType,
                                         @RequestBody ConfirmationFormVO confirmationFormVO) {
        return R.ok(confirmationService.submitForm(confirmationFormVO, nodeType));
    }

    /**
     * @MethodName: saveForm
     * @Description: 保存客户询证单据
     * @Author: yangmingrui
     * @Date: 2025/4/18 16:56
     * @param: nodeType
     * @param: confirmationFormVO
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.dto.CommFormSaveRespDto>
     */
    @ApiOperation(value = "保存客户询证单据", httpMethod = "POST")
    @PostMapping("/saveForm/{nodeType}")
    @Log(title = "客户询证流程单据保存", businessType = BusinessType.INSERT)
    public R<CommFormSaveRespDto> saveForm(@ApiParam(name = "nodeType", value = "OA节点类型", required = true)
                                           @PathVariable("nodeType") String nodeType,
                                           @RequestBody ConfirmationFormVO confirmationFormVO) {
        try {
            return R.ok(confirmationService.saveForm(confirmationFormVO, nodeType));
        } catch (Exception e) {
            throw new CustomException("客户询证单据保存失败！", e);
        }
    }

    @ApiOperation(value = "发送客户询证邮件", httpMethod = "POST")
    @PostMapping("/mail/{businessId}")
    public R sendMail(@ApiParam(name = "businessId", value = "业务单号", required = true)
                                       @PathVariable("businessId") String businessId) {
        if(confirmationService.sendConfirmationEmail(businessId)){
            return R.ok("发送邮件成功！");
        }else{
            return R.fail("发送邮件失败！");
        }
    }

}
