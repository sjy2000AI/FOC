package cn.wilmar.voucher.api.controller;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.RemoteMdmService;
import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.voucher.dto.CodeName;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 主数据controller
 */
@Api(tags = "主数据controller")
@RestController
@RequestMapping("/mdm")
@Validated
@Slf4j
public class MdmDataController {
    /**
     * 主数据服务
     */
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;
    /**
     * 主数据服务
     */
    private final RemoteMdmService remoteMdmService;

    @Autowired
    public MdmDataController(RemoteMdmSapBukrsService remoteMdmSapBukrsService, RemoteMdmService remoteMdmService) {
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
        this.remoteMdmService = remoteMdmService;
    }

    @ApiOperation(value = "获取所有公司代码主数据")
    @PostMapping("/getAllCompanies")
    public R<Set<CodeName>> getAllCompanies() {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapBukrs>> r = remoteMdmSapBukrsService.getAllCompanies();
        if (R.isSuccess(r) && CollUtil.isNotEmpty(r.getData())) {
            List<MdmSapBukrs> mdmSapBukrsList = r.getData();
            mdmSapBukrsList.forEach(mdmSapBukrs -> {
                if (Objects.nonNull(mdmSapBukrs) && StringUtils.isNotEmpty(mdmSapBukrs.getBukrs()) && StringUtils.isNotEmpty(mdmSapBukrs.getName1())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapBukrs.getBukrs());
                    codeName.setName(mdmSapBukrs.getName1());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }

    @ApiOperation(value = "模糊查询公司代码主数据")
    @GetMapping("/getFilteredCompanies")
    public R<Set<CodeName>> getFilteredCompanies(@RequestParam("filter") String filter) {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapBukrs>> r = remoteMdmSapBukrsService.getFilteredCompanies(filter, SecurityConstants.INNER);
        if (R.isSuccess(r) && CollUtil.isNotEmpty(r.getData())) {
            List<MdmSapBukrs> mdmSapBukrsList = r.getData();
            mdmSapBukrsList.forEach(mdmSapBukrs -> {
                if (Objects.nonNull(mdmSapBukrs) && StringUtils.isNotEmpty(mdmSapBukrs.getBukrs()) && StringUtils.isNotEmpty(mdmSapBukrs.getName1())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapBukrs.getBukrs());
                    codeName.setName(mdmSapBukrs.getName1());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }

    @ApiOperation(value = "获取成本中心")
    @PostMapping("/getCostCenter")
    public R<Set<CodeName>> getCostCenter() {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapCostCenter>> result = remoteMdmService.getAllCostCenter(SecurityConstants.INNER);
        if (R.isSuccess(result) && CollUtil.isNotEmpty(result.getData())) {
            result.getData().forEach(mdmSapCostCenter -> {
                if (Objects.nonNull(mdmSapCostCenter) && StringUtils.isNotEmpty(mdmSapCostCenter.getCostCenter()) && StringUtils.isNotEmpty(mdmSapCostCenter.getCostCenterTxt())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapCostCenter.getCostCenter());
                    codeName.setName(mdmSapCostCenter.getCostCenterTxt());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }

    @ApiOperation(value = "模糊查询成本中心")
    @GetMapping("/getFilteredCostCenter")
    public R<Set<CodeName>> getFilteredCostCenter(@RequestParam("filter") String filter) {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapCostCenter>> result = remoteMdmService.getFilteredCostCenter(filter, SecurityConstants.INNER);
        if (R.isSuccess(result) && CollUtil.isNotEmpty(result.getData())) {
            result.getData().forEach(mdmSapCostCenter -> {
                if (Objects.nonNull(mdmSapCostCenter) && StringUtils.isNotEmpty(mdmSapCostCenter.getCostCenter()) && StringUtils.isNotEmpty(mdmSapCostCenter.getCostCenterTxt())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapCostCenter.getCostCenter());
                    codeName.setName(mdmSapCostCenter.getCostCenterTxt());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }

    @ApiOperation(value = "获取总账科目")
    @PostMapping("/getAccountItem")
    public R<Set<CodeName>> getAccountItem() {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapAccountItem>> result = remoteMdmService.getAllAccountItem(SecurityConstants.INNER);
        if (Boolean.TRUE.equals(R.isSuccess(result)) && CollUtil.isNotEmpty(result.getData())) {
            result.getData().forEach(mdmSapAccountItem -> {
                if (Objects.nonNull(mdmSapAccountItem) && StringUtils.isNotEmpty(mdmSapAccountItem.getSubjectCode())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapAccountItem.getSubjectCode());
                    codeName.setName(mdmSapAccountItem.getSubjectText());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }

    @ApiOperation(value = "根据总账科目编码或者描述模糊查询总账科目")
    @GetMapping("/getFilteredAccountItem")
    public R<Set<CodeName>> getFilteredAccountItem(@RequestParam("filter")
                                                   @NotEmpty(message = "请输入编码或者描述进行模糊查询")
                                                   String filter) {
        Set<CodeName> codeNameList = CollUtil.newHashSet();
        R<List<MdmSapAccountItem>> result = remoteMdmService.getFilteredAccountItem(filter, SecurityConstants.INNER);
        if (Boolean.TRUE.equals(R.isSuccess(result)) && CollUtil.isNotEmpty(result.getData())) {
            result.getData().forEach(mdmSapAccountItem -> {
                if (Objects.nonNull(mdmSapAccountItem) && StringUtils.isNotEmpty(mdmSapAccountItem.getSubjectCode())) {
                    CodeName codeName = new CodeName();
                    codeName.setCode(mdmSapAccountItem.getSubjectCode());
                    codeName.setName(mdmSapAccountItem.getSubjectText());
                    codeNameList.add(codeName);
                }
            });
        }
        return R.ok(codeNameList);
    }
}
