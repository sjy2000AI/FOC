package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.domain.UploadTargetSwitch;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利润目标达成-目标上传全局开关 Mapper
 */
@Mapper
public interface UploadTargetSwitchMapper extends BaseMapper<UploadTargetSwitch> {

    /**
     * 按入口枚举值查询开关记录
     */
    UploadTargetSwitch selectByEntryType(@Param("entryType") String entryType);

    /**
     * 更新开关状态；若记录不存在则插入（upsert）
     */
    int upsert(UploadTargetSwitch record);
}
