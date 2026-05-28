package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.SysExportTemplate;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_export_template(excel导出模板表)】的数据库操作Service
 * @createDate 2025-06-18 10:09:19
 */
public interface ISysExportTemplateService extends IService<SysExportTemplate> {

    /**
     * 根据模块id查询
     *
     * @param moduleId 模块id
     */
    List<SysExportTemplate> listByModuleId(String moduleId);

    /**
     * 新增Excel导出模板
     *
     * @param sysExportTemplate 模板信息
     */
    SysExportTemplate add(SysExportTemplate sysExportTemplate);

    /**
     * 根据模板id删除
     *
     * @param id 模板id
     */
    boolean deleteById(Long id);

}
