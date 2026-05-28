package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.domain.SysExportTemplate;
import com.ruoyi.system.mapper.SysExportTemplateMapper;
import com.ruoyi.system.service.ISysExportTemplateService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_export_template(excel导出模板表)】的数据库操作Service实现
 * @createDate 2025-06-18 10:09:19
 */
@Service
public class ISysExportTemplateServiceImpl extends ServiceImpl<SysExportTemplateMapper, SysExportTemplate>
        implements ISysExportTemplateService {

    @Override
    public List<SysExportTemplate> listByModuleId(String moduleId) {
        return list(
                Wrappers.<SysExportTemplate>lambdaQuery()
                        .eq(SysExportTemplate::getModuleId, moduleId)
        );
    }

    @Override
    public SysExportTemplate add(SysExportTemplate sysExportTemplate) {
        save(sysExportTemplate);
        return sysExportTemplate;
    }

    @Override
    public boolean deleteById(Long id) {
        return removeById(id);
    }
}




