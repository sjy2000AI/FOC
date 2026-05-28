package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawissueTypeMdata;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 瑕疵问题类别主数据Mapper接口
 * 
 * @author lujunda
 * @date 2025-05-29
 */
public interface FlawissueTypeMdataMapper extends BaseMapper<FlawissueTypeMdata>
{
    /**
     * 查询瑕疵问题类别主数据
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 瑕疵问题类别主数据
     */
    public FlawissueTypeMdata selectFlawissueTypeMdataById(String id);

    /**
     * 查询瑕疵问题类别主数据列表
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 瑕疵问题类别主数据集合
     */
    public List<FlawissueTypeMdata> selectFlawissueTypeMdataList(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 新增瑕疵问题类别主数据
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    public int insertFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 修改瑕疵问题类别主数据
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    public int updateFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 删除瑕疵问题类别主数据
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 结果
     */
    public int deleteFlawissueTypeMdataById(String id);

    /**
     * 批量删除瑕疵问题类别主数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawissueTypeMdataByIds(String[] ids);
}
