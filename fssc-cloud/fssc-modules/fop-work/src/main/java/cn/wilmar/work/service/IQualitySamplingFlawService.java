package cn.wilmar.work.service;

import java.util.List;

import cn.wilmar.work.domain.QualitySamplingFlaw;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 抽检瑕疵生成Service接口
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
public interface IQualitySamplingFlawService extends IService<QualitySamplingFlaw>
{
    /**
     * 查询
     * 
     * @param id 抽检瑕疵生成主键
     * @return 抽检瑕疵生成
     */
    public QualitySamplingFlaw selectWorkQualitySamplingFlawById(String id);

    /**
     * 查询列表
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 抽检瑕疵生成集合
     */
    public List<QualitySamplingFlaw> selectWorkQualitySamplingFlawList(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 新增
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    public boolean insertWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 修改
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    public boolean updateWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的抽检瑕疵生成主键集合
     * @return 结果
     */
    public boolean deleteWorkQualitySamplingFlawByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 抽检瑕疵生成主键
     * @return 结果
     */
    public boolean deleteWorkQualitySamplingFlawById(String id);

    /**
     * 导入
     *
     */
    public String importWorkQualitySamplingFlaw(List<QualitySamplingFlaw> dataList, boolean updateSupport, String operName);
}
