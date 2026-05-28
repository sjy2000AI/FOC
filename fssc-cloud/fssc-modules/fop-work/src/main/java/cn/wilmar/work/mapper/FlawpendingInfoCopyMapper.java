package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingInfoCopy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 瑕疵分析实际Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface FlawpendingInfoCopyMapper extends BaseMapper<FlawpendingInfoCopy>
{
    /**
     * 查询瑕疵分析实际
     * 
     * @param id 瑕疵分析实际主键
     * @return 瑕疵分析实际
     */
    public FlawpendingInfoCopy selectFlawpendingInfoCopyById(String id);

    /**
     * 查询瑕疵分析实际列表
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 瑕疵分析实际集合
     */
    public List<FlawpendingInfoCopy> selectFlawpendingInfoCopyList(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 新增瑕疵分析实际
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    public int insertFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 修改瑕疵分析实际
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    public int updateFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 删除瑕疵分析实际
     * 
     * @param id 瑕疵分析实际主键
     * @return 结果
     */
    public int deleteFlawpendingInfoCopyById(String id);

    /**
     * 批量删除瑕疵分析实际
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingInfoCopyByIds(String[] ids);
}
