package cn.wilmar.train.controller;

import cn.wilmar.train.domain.CourseDirectory;
import cn.wilmar.train.service.ICourseDirectoryService;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 共享中心课程Controller
 * 
 * @author kongjie
 * @date 2024-03-13
 */
@Api("共享中心课程")
@RestController
@RequestMapping("/CourseDirectory")
public class CourseDirectoryController extends BaseController
{
    @Autowired
    private ICourseDirectoryService courseDirectoryService;

    @ApiOperation("查询列表")
    @RequiresPermissions("train:CourseDirectory:list")
    @GetMapping("/list")
    public TableDataInfo list(CourseDirectory courseDirectory)
    {
        startPage();
        List<CourseDirectory> list = courseDirectoryService.selectCourseDirectoryList(courseDirectory);
        return getDataTable(list);
    }

    @ApiOperation("获取全量数据")
    @RequiresPermissions("train:CourseDirectory:list")
    @GetMapping("/listAll")
    public TableDataInfo listAll()
    {
        return getDataTable(courseDirectoryService.list());
    }


    @ApiOperation("导出列表")
    @RequiresPermissions("train:CourseDirectory:export")
    @FopLog(title = "共享中心课程", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CourseDirectory courseDirectory)
    {
        List<CourseDirectory> list = courseDirectoryService.selectCourseDirectoryList(courseDirectory);
        ExcelUtil<CourseDirectory> util = new ExcelUtil<CourseDirectory>(CourseDirectory.class);
        util.exportExcel(response, list, "共享中心课程数据");
    }

    @ApiOperation("获取详细信息")
    @RequiresPermissions("train:CourseDirectory:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(courseDirectoryService.selectCourseDirectoryById(id));
    }

    @ApiOperation("新增")
    @RequiresPermissions("train:CourseDirectory:add")
    @FopLog(title = "共享中心课程", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CourseDirectory courseDirectory)
    {
        return toAjax(courseDirectoryService.saveOrUpdate(courseDirectory));
    }

    @ApiOperation("保存（新增或修改）")
    @RequiresPermissions("train:CourseDirectory:edit")
    @FopLog(title = "共享中心课程", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody List<CourseDirectory> courseDirectoryList)
    {
        try{
            boolean b = courseDirectoryService.saveOrUpdateBatch(courseDirectoryList);
            if (!b) {
                throw new CustomException("修改失败, 原因：并发限制");
            }
            return AjaxResult.success();
        } catch (Exception e) {
            return AjaxResult.error(e.toString());
        }
    }

    @ApiOperation("删除")
    @RequiresPermissions("train:CourseDirectory:remove")
    @FopLog(title = "共享中心课程", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(courseDirectoryService.removeBatchByIds(Arrays.asList(ids)));
    }

    @ApiOperation("下载导入模板")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException
    {
        ExcelUtil<CourseDirectory> util = new ExcelUtil<>(CourseDirectory.class);
        util.importTemplateExcel(response, "共享中心课程数据模板");
    }

    @ApiOperation("导入excel")
    @FopLog(title = "共享中心课程", businessType = BusinessType.IMPORT)
    @RequiresPermissions("train:CourseDirectory:import")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<CourseDirectory> util = new ExcelUtil<>(CourseDirectory.class);
        List<CourseDirectory> dataList = util.importExcel(file.getInputStream());
        String operName = FopSecurityUtils.getUsername();
        String message = courseDirectoryService.importCourseDirectory(dataList, updateSupport, operName);
        return success(message);
    }

    @ApiOperation("根据maindataId获取课程详细清单")
    @GetMapping("/courseList/{mainDataId}")
    public R getCourseList(@PathVariable("mainDataId") String mainDataId){
        LambdaQueryWrapper<CourseDirectory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseDirectory::getMainDataId,mainDataId);
        return R.ok(courseDirectoryService.list(wrapper));
    }

    @Transactional
    @ApiOperation("更新课程明细数据")
    @PutMapping("/courseList")
    public R updateCourseList(@RequestBody JSONArray dataList){
        // 删除所有课程清单数据
        LambdaQueryWrapper<CourseDirectory> wrapper = new LambdaQueryWrapper<>();
        courseDirectoryService.remove(wrapper);
        List<CourseDirectory> courseDirectoryList = new ArrayList<>();
        for (int i=0; i < dataList.size(); i++){
            Map<String, Object> data = (Map<String,Object>) dataList.get(i);
            String mainDataId = (String) data.get("maindataId");
            List<Map<String,Object>> courseDetailList = (List<Map<String,Object>>) data.get("courseDetailList");
            for (Map<String,Object> map : courseDetailList) {
                CourseDirectory courseDirectory = new CourseDirectory();
                courseDirectory.setMainDataId(mainDataId);
                courseDirectory.setCourseCode(Integer.toString((Integer)map.get("id")));
                courseDirectory.setCourseName((String) map.get("name"));
                courseDirectory.setImgUrl((String) map.get("productUrl"));
                courseDirectoryList.add(courseDirectory);
            }
        }
        // 保存课程清单数据
        return R.ok(courseDirectoryService.saveBatch(courseDirectoryList));
    }
}
