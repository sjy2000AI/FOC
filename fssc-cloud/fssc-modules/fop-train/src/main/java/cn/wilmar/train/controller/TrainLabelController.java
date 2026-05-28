package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainLabel;
import cn.wilmar.train.service.ITrainLabelService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.FopLog;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 培训标签Controller
 *
 * @author shijunyi
 * @date 2023-12-29
 */
@RestController
@RequestMapping("/label")
public class TrainLabelController extends BaseController
{
    @Autowired
    private ITrainLabelService trainLabelService;

    /**
     * 查询培训标签列表
     */
    @RequiresPermissions("train:label:list")
    @GetMapping("/list")
    public TableDataInfo list(TrainLabel trainLabel)
    {
        startPage();
        List<TrainLabel> list = trainLabelService.selectTrainLabelList(trainLabel);
        return getDataTable(list);
    }

    /**
     * 获取培训标签详细信息
     */
    @RequiresPermissions("train:label:query")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trainLabelService.selectTrainLabelById(id));
    }

    /**
     * 新增培训标签
     */
    @RequiresPermissions("train:label:add")
    @FopLog(title = "培训标签", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrainLabel trainLabel)
    {
        return toAjax(trainLabelService.insertTrainLabel(trainLabel));
    }

    @PostMapping("adds")
    public AjaxResult adds(@RequestBody List<String> trainLabel)
    {
        return toAjax(trainLabelService.adds(trainLabel));
    }

    /**
     * 删除培训标签
     */
    @RequiresPermissions("train:label:remove")
    @FopLog(title = "培训标签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        int i = trainLabelService.deleteTrainLabelByIds(ids);
        return toAjax(i);
    }
}
