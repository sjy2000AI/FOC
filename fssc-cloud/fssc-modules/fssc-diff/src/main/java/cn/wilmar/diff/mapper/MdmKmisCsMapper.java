package cn.wilmar.diff.mapper;

import cn.wilmar.diff.api.domain.MdmKmisCs;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_kmis_cs(kmis厂编主数据表)】的数据库操作Mapper
* @createDate 2024-03-08 15:14:02
* @Entity cn.wilmar.diff.api.domain.MdmKmisCs
*/
@Component
public interface MdmKmisCsMapper extends BaseMapper<MdmKmisCs> {
    /**
     * @Description 根据唯一主键判断新增和更新
     * @param csList 入库数据
     * @return int
     * @Author xinpu
     * @Date 2024-03-12 14:12
     */
    int saveOrUpdateBatch(List<MdmKmisCs> csList);
}




