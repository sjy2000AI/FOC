package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.WorkDocumenMdata;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 单据类型主数据Mapper接口
 * 
 * @author kongjie
 * @date 2024-01-25
 */
public interface WorkDocumenMdataMapper extends BaseMapper<WorkDocumenMdata>
{
    /**
     * 查询单据类型主数据
     * 
     * @param id 单据类型主数据主键
     * @return 单据类型主数据
     */
    public WorkDocumenMdata selectWorkDocumenMdataById(String id);

    public WorkDocumenMdata selectWorkDocumenMdataByCode(String documentTypeCode);
    /**
     * 查询单据类型主数据列表
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 单据类型主数据集合
     */
    public List<WorkDocumenMdata> selectWorkDocumenMdataList(WorkDocumenMdata workDocumenMdata);

    /**
     * 新增单据类型主数据
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    public int insertWorkDocumenMdata(WorkDocumenMdata workDocumenMdata);

    /**
     * 修改单据类型主数据
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    public int updateWorkDocumenMdata(WorkDocumenMdata workDocumenMdata);

    /**
     * 删除单据类型主数据
     * 
     * @param id 单据类型主数据主键
     * @return 结果
     */
    public int deleteWorkDocumenMdataById(String id);

    /**
     * 批量删除单据类型主数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkDocumenMdataByIds(String[] ids);
}
