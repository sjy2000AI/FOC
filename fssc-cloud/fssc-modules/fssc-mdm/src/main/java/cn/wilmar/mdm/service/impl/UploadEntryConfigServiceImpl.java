package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import cn.wilmar.mdm.service.IUploadEntryConfigService;
import org.springframework.stereotype.Service;

/**
 * 入口启用配置实现。默认全部启用；D7 可改为从配置表或 Apollo 读取。
 */
@Service
public class UploadEntryConfigServiceImpl implements IUploadEntryConfigService {

    @Override
    public boolean isEnabled(UploadEntryEnum entry) {
        return entry != null;
    }
}
