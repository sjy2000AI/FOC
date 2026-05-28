package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.QualitySamplingMdata;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 质量抽检主数据维护Service接口
 * 
 * @author lujunda
 * @date 2026-02-24
 */
public interface IQualitySamplingMdataService extends IService<QualitySamplingMdata>
{
    /**
     * 查询
     * 
     * @param id 质量抽检主数据维护主键
     * @return 质量抽检主数据维护
     */
    public QualitySamplingMdata selectQualitySamplingMdataById(String id);

    /**
     * 查询列表
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 质量抽检主数据维护集合
     */
    public List<QualitySamplingMdata> selectQualitySamplingMdataList(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 新增
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    public boolean insertQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 修改
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    public boolean updateQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检主数据维护主键集合
     * @return 结果
     */
    public boolean deleteQualitySamplingMdataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 质量抽检主数据维护主键
     * @return 结果
     */
    public boolean deleteQualitySamplingMdataById(String id);

    /**
     * 导入
     *
     */
    public String importQualitySamplingMdata(List<QualitySamplingMdata> dataList, boolean updateSupport, String operName);

    /**
     * 查询质量抽检项目分类主数据（按 project_category 分组）
     */
    List<Map<String, Object>> listQualitySamplingMdataCategory();
}
