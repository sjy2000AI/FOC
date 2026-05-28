package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.UploadTargetSwitch;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import cn.wilmar.mdm.mapper.UploadTargetSwitchMapper;
import cn.wilmar.mdm.service.IUploadTargetSwitchService;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 目标上传全局开关实现：从 upload_target_switch 表读取/写入，不区分用户。
 * 若表中无对应记录，默认关闭（false）。
 */
@Service
public class UploadTargetSwitchServiceImpl implements IUploadTargetSwitchService {

    private final UploadTargetSwitchMapper switchMapper;

    public UploadTargetSwitchServiceImpl(UploadTargetSwitchMapper switchMapper) {
        this.switchMapper = switchMapper;
    }

    @Override
    public boolean canUploadTarget(String username, UploadEntryEnum entry) {
        if (entry == null) {
            return false;
        }
        if (entry == UploadEntryEnum.GROUP_FINANCE) {
            return true;
        }
        UploadTargetSwitch record = switchMapper.selectByEntryType(entry.name());
        return record != null && Boolean.TRUE.equals(record.getEnabled());
    }

    @Override
    public UploadTargetSwitch getSwitch(UploadEntryEnum entry) {
        if (entry == null) {
            return null;
        }
        UploadTargetSwitch record = switchMapper.selectByEntryType(entry.name());
        if (record == null) {
            UploadTargetSwitch def = new UploadTargetSwitch();
            def.setEntryType(entry.name());
            def.setEnabled(false);
            return def;
        }
        return record;
    }

    @Override
    public void setSwitch(UploadEntryEnum entry, boolean enabled, String remark, String operator) {
        if (entry == null) {
            return;
        }
        Date now = new Date();
        String op = (operator != null && !operator.trim().isEmpty()) ? operator.trim() : "";
        UploadTargetSwitch record = new UploadTargetSwitch();
        record.setEntryType(entry.name());
        record.setEnabled(enabled);
        record.setRemark(remark);
        record.setCreateBy(op);
        record.setCreateTime(now);
        record.setUpdateBy(op);
        record.setUpdateTime(now);
        switchMapper.upsert(record);
    }
}
