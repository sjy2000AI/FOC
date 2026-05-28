package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingCopy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 瑕疵备份Mapper接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface FlawpendingCopyMapper extends BaseMapper<FlawpendingCopy>
{
    /**
     * 查询瑕疵备份
     * 
     * @param id 瑕疵备份主键
     * @return 瑕疵备份
     */
    public FlawpendingCopy selectFlawpendingCopyById(String id);

    /**
     * 查询瑕疵备份列表
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 瑕疵备份集合
     */
    public List<FlawpendingCopy> selectFlawpendingCopyList(FlawpendingCopy flawpendingCopy);

    /**
     * 新增瑕疵备份
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    public int insertFlawpendingCopy(FlawpendingCopy flawpendingCopy);

    /**
     * 修改瑕疵备份
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    public int updateFlawpendingCopy(FlawpendingCopy flawpendingCopy);

    /**
     * 删除瑕疵备份
     * 
     * @param id 瑕疵备份主键
     * @return 结果
     */
    public int deleteFlawpendingCopyById(String id);

    /**
     * 批量删除瑕疵备份
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFlawpendingCopyByIds(String[] ids);
}
