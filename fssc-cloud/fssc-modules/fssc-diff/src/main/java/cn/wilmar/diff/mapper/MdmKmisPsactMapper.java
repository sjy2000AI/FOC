package cn.wilmar.diff.mapper;

import cn.wilmar.diff.api.domain.MdmKmisPsact;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_psact(dz08可用活动单类型的价策单)】的数据库操作Mapper
 * @createDate 2024-03-08 15:14:02
 * @Entity cn.wilmar.diff.api.domain.MdmKmisPsact
 */
@Component
public interface MdmKmisPsactMapper extends BaseMapper<MdmKmisPsact> {
    /**
     * @Description 根据唯一主键判断新增和更新
     * @param psactList 入库数据
     * @return int
     * @Author xinpu
     * @Date 2024-03-12 14:11
     */
    int saveOrUpdateBatch(List<MdmKmisPsact> psactList);
}




