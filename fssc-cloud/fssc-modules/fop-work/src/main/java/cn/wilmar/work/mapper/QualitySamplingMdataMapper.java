package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.QualitySamplingMdata;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 质量抽检主数据维护Mapper接口
 * 
 * @author lujunda
 * @date 2026-02-24
 */
public interface QualitySamplingMdataMapper extends BaseMapper<QualitySamplingMdata>
{
    /**
     * 查询质量抽检主数据维护
     * 
     * @param id 质量抽检主数据维护主键
     * @return 质量抽检主数据维护
     */
    public QualitySamplingMdata selectQualitySamplingMdataById(String id);

    /**
     * 查询质量抽检主数据维护列表
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 质量抽检主数据维护集合
     */
    public List<QualitySamplingMdata> selectQualitySamplingMdataList(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 新增质量抽检主数据维护
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    public int insertQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 修改质量抽检主数据维护
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    public int updateQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 删除质量抽检主数据维护
     * 
     * @param id 质量抽检主数据维护主键
     * @return 结果
     */
    public int deleteQualitySamplingMdataById(String id);

    /**
     * 批量删除质量抽检主数据维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQualitySamplingMdataByIds(String[] ids);
}
