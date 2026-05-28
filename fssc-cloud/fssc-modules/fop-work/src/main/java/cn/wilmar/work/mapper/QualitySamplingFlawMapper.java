package cn.wilmar.work.mapper;

import java.util.List;

import cn.wilmar.work.domain.QualitySamplingFlaw;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 抽检瑕疵生成Mapper接口
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
public interface QualitySamplingFlawMapper extends BaseMapper<QualitySamplingFlaw>
{
    /**
     * 查询抽检瑕疵生成
     * 
     * @param id 抽检瑕疵生成主键
     * @return 抽检瑕疵生成
     */
    public QualitySamplingFlaw selectWorkQualitySamplingFlawById(String id);

    /**
     * 查询抽检瑕疵生成列表
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 抽检瑕疵生成集合
     */
    public List<QualitySamplingFlaw> selectWorkQualitySamplingFlawList(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 新增抽检瑕疵生成
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    public int insertWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 修改抽检瑕疵生成
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    public int updateWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 删除抽检瑕疵生成
     * 
     * @param id 抽检瑕疵生成主键
     * @return 结果
     */
    public int deleteWorkQualitySamplingFlawById(String id);

    /**
     * 批量删除抽检瑕疵生成
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkQualitySamplingFlawByIds(String[] ids);
}
