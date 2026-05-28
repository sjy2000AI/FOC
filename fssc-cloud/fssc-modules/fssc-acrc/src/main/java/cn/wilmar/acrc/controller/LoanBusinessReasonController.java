package cn.wilmar.acrc.controller;

import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import cn.wilmar.acrc.domain.vo.LoanBusinessReasonVo;
import cn.wilmar.acrc.service.ICfgLoanBusinessReasonService;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: 借贷项业务原因接口
 * @Author: xinpu
 * @Date: 2024-03-18 10:34
 * @Version: v1.0
 **/
@Api(tags = "借贷项业务原因接口")
@RestController
@RequestMapping("/loanBusinessReason")
public class LoanBusinessReasonController {
    private final ICfgLoanBusinessReasonService cbrService;

    @Autowired
    public LoanBusinessReasonController(ICfgLoanBusinessReasonService cbrService) {
        this.cbrService = cbrService;
    }

    @ApiOperation(value = "查询业务原因", httpMethod = "POST")
    @PostMapping("/query")
    public R<List<CfgLoanBusinessReason>> searchCfgLoanBusinessReason(@ApiParam(name = "filter", value = "查询条件", required = true)
                                                                      @RequestBody LoanBusinessReasonVo voData) {
        return R.ok(cbrService.searchCfgLoanBusinessReason(voData));
    }
}