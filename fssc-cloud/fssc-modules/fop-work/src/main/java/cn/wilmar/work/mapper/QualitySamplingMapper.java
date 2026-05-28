package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.QualitySampling;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 质量抽检管理Mapper接口
 * 
 * @author lujunda
 * @date 2025-12-24
 */
public interface QualitySamplingMapper extends BaseMapper<QualitySampling>
{
    /**
     * 查询质量抽检管理
     * 
     * @param id 质量抽检管理主键
     * @return 质量抽检管理
     */
    public QualitySampling selectQualitySamplingById(String id);

    /**
     * 查询质量抽检管理列表
     * 
     * @param qualitySampling 质量抽检管理
     * @return 质量抽检管理集合
     */
    public List<QualitySampling> selectQualitySamplingList(QualitySampling qualitySampling);

    /**
     * 新增质量抽检管理
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    public int insertQualitySampling(QualitySampling qualitySampling);

    /**
     * 修改质量抽检管理
     * 
     * @param qualitySampling 质量抽检管理
     * @return 结果
     */
    public int updateQualitySampling(QualitySampling qualitySampling);

    /**
     * 删除质量抽检管理
     * 
     * @param id 质量抽检管理主键
     * @return 结果
     */
    public int deleteQualitySamplingById(String id);

    /**
     * 批量删除质量抽检管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteQualitySamplingByIds(String[] ids);

    List<QualitySampling> selectHistorySamplingList(QualitySampling query);
}
