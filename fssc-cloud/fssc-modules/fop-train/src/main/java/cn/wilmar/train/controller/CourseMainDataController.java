package cn.wilmar.train.controller;

import cn.wilmar.train.domain.CourseMainData;
import cn.wilmar.train.service.ICourseMainDataService;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.poi.ExcelUtil;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 共享中心课程主数据Controller
 * 
 * @author kongjie
 * @date 2024-03-12
 */
@Api("共享中心课程主数据")
@RestController
@RequestMapping("/courseMainData")
public class CourseMainDataController extends BaseController
{
    @Autowired
    private ICourseMainDataService courseMainDataService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:data:list")
    @GetMapping("/list")
    public TableDataInfo list(CourseMainData courseMainData)
    {
        startPage();
        List<CourseMainData> list = courseMainDataService.selectCourseMainDataList(courseMainData);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:data:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(courseMainDataService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:data:export")
    @FopLog(title = "共享中心课程主数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CourseMainData courseMainData)
    {
        List<CourseMainData> list = courseMainDataService.selectCourseMainDataList(courseMainData);
        ExcelUtil<CourseMainData> util = new ExcelUtil<CourseMainData>(CourseMainData.class);
        util.exportExcel(response, list, "共享中心课程主数据数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:data:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(courseMainDataService.selectCourseMainDataById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:data:add")
    @FopLog(title = "共享中心课程主数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CourseMainData courseMainData)
    {
        return toAjax(courseMainDataService.saveOrUpdate(courseMainData));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("train:data:edit")
    @FopLog(title = "共享中心课程主数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<CourseMainData> courseMainDataList)
    {
        try{
            boolean b = courseMainDataService.saveOrUpdateBatch(courseMainDataList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:data:remove")
    @FopLog(title = "共享中心课程主数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(courseMainDataService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CourseMainData> util = new ExcelUtil<>(CourseMainData.class);
        util.importTemplateExcel(response, "共享中心课程主数据数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "共享中心课程主数据", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:data:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CourseMainData> util = new ExcelUtil<>(CourseMainData.class);
        List<CourseMainData> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = courseMainDataService.importCourseMainData(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("获取课程-部门List")
    @GetMapping("/allCategory")
    public R getAllCategory(){
        // 查询所有distinct部门
        QueryWrapper<CourseMainData> wrapper = new QueryWrapper<>();
        wrapper.select("distinct subject_name");
        List<CourseMainData> distinctDeptList = courseMainDataService.list(wrapper);
        JSONArray resMapList = new JSONArray();
        for (CourseMainData item : distinctDeptList){
            JSONObject resMap = new JSONObject();
            resMap.put("deptName", item.getSubjectName());
            LambdaQueryWrapper<CourseMainData> lmWrapper = new LambdaQueryWrapper<>();
            lmWrapper.eq(CourseMainData::getSubjectName, item.getSubjectName());
            JSONArray itemList = new JSONArray();
            for (CourseMainData c : courseMainDataService.list(lmWrapper)){
                itemList.add(c);
            }
            resMap.put("itemList", itemList);
            resMapList.add(resMap);
        }
        return R.ok(resMapList);
    }
}
