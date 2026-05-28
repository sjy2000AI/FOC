package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_rppi(价差价策单信息)】的数据库操作Mapper
 * @createDate 2024-01-22 17:20:15
 * @Entity cn.wilmar.acrc.domain.DiffFormSpreadRppi
 */
public interface DiffFormSpreadRppiMapper extends BaseMapper<DiffFormSpreadRppi> {
    /**
     * @Description 根据唯一主键判断新增和更新
     * @param rppiList 入库数据
     * @return int
     * @Author xinpu
     * @Date 2024-03-12 14:12
     */
    int saveOrUpdateRppiBatch(List<DiffFormSpreadRppi> rppiList);

    /**
     * @Description 新增关联价策，根据价策单+物料编码判断是否存在，存在忽略，不存在新增
     * @param data 待新增价策数据
     * @return int
     * @Author xinpu
     * @Date 2024-03-17 16:00
     */
    int insertIgnoreRppiData(List<DiffFormSpreadRppi> data);
}




