package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainOaRecordTurnover;
import cn.wilmar.train.service.ITrainOaRecordTurnoverService;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Api("考勤日志")
@RestController
@RequestMapping("/oaRecordTurnover")
public class TrainOaRecordTurnoverController  extends BaseController {
    @Autowired
    private ITrainOaRecordTurnoverService trainOaRecordTurnoverService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:turnover:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainOaRecordTurnover trainOaRecordTurnover)
    {
        startPage();
        List<TrainOaRecordTurnover> list = trainOaRecordTurnoverService.selectTrainOaRecordTurnoverList(trainOaRecordTurnover);
        return getDataTable(list);
    }

    @ApiOperation("导出列表")
    @RequiresPermissions("train:turnover:export")
    @FopLog(title = "考勤日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOaRecordTurnover trainOaRecordTurnover)
    {
        List<TrainOaRecordTurnover> list = trainOaRecordTurnoverService.selectTrainOaRecordTurnoverList(trainOaRecordTurnover);
        ExcelUtil<TrainOaRecordTurnover> util = new ExcelUtil<TrainOaRecordTurnover>(TrainOaRecordTurnover.class);
        util.exportExcel(response, list, "考勤日志数据");
    }
}
