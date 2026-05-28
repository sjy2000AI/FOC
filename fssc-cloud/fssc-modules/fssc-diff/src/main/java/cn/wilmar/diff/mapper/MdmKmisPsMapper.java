package cn.wilmar.diff.mapper;

import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_ps(kmis直连价策单主数据)】的数据库操作Mapper
 * @createDate 2024-03-08 15:14:02
 * @Entity cn.wilmar.diff.api.domain.MdmKmisPs
 */
@Component
public interface MdmKmisPsMapper extends BaseMapper<MdmKmisPs> {
    /**
     * @Description 根据唯一主键判断新增和更新
     * @param psList 入库数据
     * @return int
     * @Author xinpu
     * @Date 2024-03-12 14:12
     */
    int saveOrUpdateBatch(List<MdmKmisPs> psList);
}




