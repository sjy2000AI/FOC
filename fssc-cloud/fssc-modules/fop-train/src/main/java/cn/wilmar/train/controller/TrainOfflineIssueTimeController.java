package cn.wilmar.train.controller;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.io.IOException;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import cn.wilmar.train.domain.*;
import cn.wilmar.train.service.ITrainOfflineAttendInfoService;
import cn.wilmar.train.service.ITrainOfflineAttendUserScoreService;
import cn.wilmar.train.service.ITrainOfflineAttendUserService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import cn.wilmar.train.service.ITrainOfflineIssueTimeService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.ruoyi.common.core.web.page.TableDataInfo;

/**
 * 培训场次信息Controller
 * 
 * @author shijunyi
 * @date 2026-03-25
 */
@Api("培训场次信息")
@RestController
@RequestMapping("/time")
public class TrainOfflineIssueTimeController extends BaseController
{
    @Autowired
    private ITrainOfflineIssueTimeService trainOfflineIssueTimeService;

    @Autowired
    private ITrainOfflineAttendUserService trainOfflineAttendUserService;

    @Autowired
    private ITrainOfflineAttendInfoService trainOfflineAttendInfoService;

    @Autowired
    private ITrainOfflineAttendUserScoreService trainOfflineAttendUserScoreService;

    @GetMapping("delFileLes/{id}")
    public R<?> delFileLes(@PathVariable String id) {
        trainOfflineIssueTimeService.delFileLes(id);
        return R.ok();
    }

    @GetMapping("delFilePhoto/{id}")
    public R<?> delFilePhoto(@PathVariable String id) {
        trainOfflineIssueTimeService.delFilePhoto(id);
        return R.ok();
    }

    @ApiOperation("查询列表")
    @GetMapping("/list")
    public TableDataInfo list(TrainOfflineIssueTime trainOfflineIssueTime)
    {
        startPage();
        List<TrainOfflineIssueTime> list = trainOfflineIssueTimeService.selectTrainOfflineIssueTimeList(trainOfflineIssueTime);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(trainOfflineIssueTimeService.list());
    }



    @ApiOperation("导出培训场次信息")
    @Log(title = "培训场次信息", businessType = BusinessType.EXPORT)
    @PostMapping("/exportSingle")
    public void exportSingle(HttpServletResponse response, TrainOfflineIssueTime trainOfflineIssueTime) {
        // 1. 查询原有数据（不动）
        List<TrainOfflineIssueTime> list = trainOfflineIssueTimeService.selectTrainOfflineIssueTimeList(trainOfflineIssueTime);

        // 2. 转换成 导出专用VO（只导出你要的字段）
        List<TrainOfflineExportVO> exportList = list.stream().map(s -> {
            TrainOfflineExportVO vo = new TrainOfflineExportVO();
            vo.setHappenTime(s.getHappenTime());
            vo.setEndTime(s.getEndTime());
            vo.setTrueTime(s.getTrueTime());
            vo.setTrainId(s.getTrainId());
            vo.setSubject(s.getSubject());
            vo.setTrainRemark(s.getTrainRemark());
            vo.setLecturer(s.getLecturer());
            vo.setAttendDept(s.getAttendDept());
            vo.setAttendNumber(s.getAttendNumber());
            vo.setAttendPercent(s.getAttendPercent());
            vo.setAverScore(s.getAverScore());
            vo.setState(s.getState());
            return vo;
        }).toList();

        // 3. 使用专用VO导出（完美控制列，不影响原实体）
        ExcelUtil<TrainOfflineExportVO> util = new ExcelUtil<>(TrainOfflineExportVO.class);
        util.exportExcel(response, exportList, "培训场次信息");
    }

    @ApiOperation("导出培训综合报告（4合1 Excel）")
    @Log(title = "培训场次信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrainOfflineIssueTime trainOfflineIssueTime) {
        // 1. 获取主表ID
        String id = trainOfflineIssueTime.getId();
        if (StringUtils.isBlank(id)) {
            throw new ServiceException("培训ID不能为空");
        }

        // 2. 查询4个表数据
        // 主表
        List<TrainOfflineIssueTime> listTime = trainOfflineIssueTimeService.selectTrainOfflineIssueTimeList(trainOfflineIssueTime);

        // 签到
        TrainOfflineAttendUser userQuery = new TrainOfflineAttendUser();
        userQuery.setRelatedId(id);
        List<TrainOfflineAttendUser> listUser = trainOfflineAttendUserService.selectTrainOfflineAttendUserList(userQuery);

        // 评估
        TrainOfflineAttendInfo infoQuery = new TrainOfflineAttendInfo();
        infoQuery.setRelatedId(id);
        List<TrainOfflineAttendInfo> listInfo = trainOfflineAttendInfoService.selectTrainOfflineAttendInfoList(infoQuery);

        // 成绩
        TrainOfflineAttendUserScore scoreQuery = new TrainOfflineAttendUserScore();
        scoreQuery.setRelatedId(id);
        List<TrainOfflineAttendUserScore> listScore = trainOfflineAttendUserScoreService.selectTrainOfflineAttendUserScoreList(scoreQuery);

        // ================== 改用 exportExcelManySheet 格式 ==================
        Map<String, List<TrainOfflineIssueTime>> map = new LinkedHashMap<>();
        Map<String, Class> classMap = new LinkedHashMap<>();

        map.put("培训信息", listTime);
        classMap.put("培训信息", TrainOfflineIssueTime.class);

        map.put("签到信息", (List<TrainOfflineIssueTime>) (List<?>) listUser);
        classMap.put("签到信息", TrainOfflineAttendUser.class);

        map.put("评估统计", (List<TrainOfflineIssueTime>) (List<?>) listInfo);
        classMap.put("评估统计", TrainOfflineAttendInfo.class);

        map.put("测试成绩", (List<TrainOfflineIssueTime>) (List<?>) listScore);
        classMap.put("测试成绩", TrainOfflineAttendUserScore.class);

        // 调用【原生POI多Sheet导出】→ 就是你要的 exportExcelManySheet
        ExcelUtil<TrainOfflineIssueTime> util = new ExcelUtil<>(TrainOfflineIssueTime.class);
        util.exportExcelManySheet(response, map, classMap, "培训综合报告");
    }

    @ApiOperation("获取详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(trainOfflineIssueTimeService.selectTrainOfflineIssueTimeById(id));
    }

    @ApiOperation("新增")
    @Log(title = "培训场次信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainOfflineIssueTime trainOfflineIssueTime)
    {
        return toAjax(trainOfflineIssueTimeService.saveOrUpdate(trainOfflineIssueTime));
    }

    @ApiOperation("修改")
    @Log(title = "培训场次信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrainOfflineIssueTime trainOfflineIssueTime)
    {
        try{

            boolean b = trainOfflineIssueTimeService.updateTrainOfflineIssueTime(trainOfflineIssueTime);
            if (!b) {
                throw new RuntimeException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @Log(title = "培训场次信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(trainOfflineIssueTimeService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<TrainOfflineIssueTime> util = new ExcelUtil<>(TrainOfflineIssueTime.class);
        util.importTemplateExcel(response, "培训场次信息数据模板");
    }


    @GetMapping("updateDataList")
    public AjaxResult updateDataList() {
        trainOfflineIssueTimeService.updateDataList();
        return success("计算完成");
    }

}
