package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.service.IAcrcBatchBizLogicService;
import cn.wilmar.acrc.service.IAcrcFormSapDataService;
import cn.wilmar.acrc.service.IAcrcSapWsService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.controller
 * @ClassName: AcrcSapDataController
 * @Description: 对账平台我司基础数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-01-08 16:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-08 16:28
 * @Comments: 对账平台我司基础数据处理
 * @version: V1.0
 */
@RestController
@RequestMapping("/acrcSapData")
@Api(tags = "对账平台我司基础数据信息")
@Slf4j
public class AcrcSapDataController extends BaseController {

    @Autowired
    IAcrcFormSapDataService sapDataService;
    @Autowired
    private IAcrcBatchBizLogicService acrcBatchBizLogicService;
    @Autowired
    private IAcrcFormSapDataService acrcFormSapDataService;
    @Autowired
    private IAcrcSapWsService acrcSapWsService;

    @ApiOperation(value = "查询SAP基础信息", notes = "根据filter查询SAP基础信息即待对账信息", httpMethod = "GET")
    @GetMapping("/basisData")
    R<List<AcrcFormSapData>> querySapBasisData(
            @ApiParam(value = "对账批次号") @RequestParam(value = "batchNo", required = false) String batchNo,
            @ApiParam(value = "销售组织") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "客户") @RequestParam(value = "kunnr", required = false) String kunnr,
            @ApiParam(value = "事业部") @RequestParam(value = "bu", required = false) String bu,
            @ApiParam(value = "是否判断PGI日期") @RequestParam(value = "judgePgiDate", required = false) int judgePgiDate){
        try {
            if(StringUtils.isNotEmpty(batchNo) || StringUtils.isNotEmpty(vkorg)
                    || StringUtils.isNotEmpty(kunnr) || StringUtils.isNotEmpty(bu)){
                BaseBatchVO filter = new BaseBatchVO();
                filter.setBatchNo(batchNo);
                filter.setSalesOrg(vkorg);
                filter.setCust(kunnr);
                filter.setBu(bu);
                filter.setJudgePgiDate(judgePgiDate);
                return R.ok(sapDataService.querySapBasisData(filter), "Success");
            }else{
                return R.fail("查询我司基础数据失败，查询条件为空！");
            }
        } catch (Exception e) {
            log.error("查询我司基础数据失败", e);
            return R.fail("查询我司基础数据失败");
        }
    }

    @PostMapping("/test")
    R<ReturnMsg> querySapBasisData(@RequestBody AcrcRuleForm acrcRuleForm) {
        /*BaseBatchVO filter = new BaseBatchVO();
        filter.setSalesOrg(acrcRuleForm.getSalesOrg());
        filter.setCust(acrcRuleForm.getCustomer());
        filter.setBu(acrcRuleForm.getBu());
        filter.setIsAllowDirectInvoice(CommonConstants.YES_FLAG);
        List<AcrcFormSapData> sapList = acrcFormSapDataService.querySapBasisData(filter);
        ReturnMsg rsMsg = acrcBatchBizLogicService.genBatchBySpecifiedData4JobForDirectInvoice(acrcRuleForm, sapList);*/
        //return R.ok(rsMsg);
        acrcSapWsService.submitToInvoice("YY202603AR99000026", true, null);
        return R.ok();
    }

}
