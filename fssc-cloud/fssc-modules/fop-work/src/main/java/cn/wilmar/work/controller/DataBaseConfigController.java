package cn.wilmar.work.controller;

import cn.wilmar.work.domain.DataBaseConfig;
import cn.wilmar.work.service.IDataBaseConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.domain.AjaxResult;

@RestController
@RequestMapping("/db")
public class DataBaseConfigController {

    @Autowired
    private IDataBaseConfigService dataBaseConfigService;

    /**
     * 表字段操作：新增/修改/删除字段
     */
    @PostMapping("/manageColumn")
    public AjaxResult manageColumn(@RequestBody DataBaseConfig dataBaseConfig) {
        try {
            dataBaseConfigService.manageColumn(dataBaseConfig);
            return AjaxResult.success("表字段操作执行成功！");
        } catch (Exception e) {
            return AjaxResult.error("表字段操作失败：" + e.getMessage());
        }
    }

    /**
     * 表记录操作：更新表数据
     */
    @PostMapping("/manageRecord")
    public AjaxResult manageRecord(@RequestBody DataBaseConfig dataBaseConfig) {
        try {
            dataBaseConfigService.manageRecord(dataBaseConfig);
            return AjaxResult.success("表记录操作执行成功！");
        } catch (Exception e) {
            return AjaxResult.error("表记录操作失败：" + e.getMessage());
        }
    }
}
