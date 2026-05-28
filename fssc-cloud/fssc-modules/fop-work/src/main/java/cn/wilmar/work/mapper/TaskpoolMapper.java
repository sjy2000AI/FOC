package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.Taskpool;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * taskPoolViewMapper接口
 * 
 * @author lujunda
 * @date 2025-02-08
 */
public interface TaskpoolMapper extends BaseMapper<Taskpool>
{
    /**
     * 查询taskPoolView
     * 
     * @param id taskPoolView主键
     * @return taskPoolView
     */
    public Taskpool selectTaskpoolById(String id);

    /**
     * 查询taskPoolView列表
     * 
     * @param taskpool taskPoolView
     * @return taskPoolView集合
     */
    public List<Taskpool> selectTaskpoolList(Taskpool taskpool);

    /**
     * 新增taskPoolView
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    public int insertTaskpool(Taskpool taskpool);

    /**
     * 修改taskPoolView
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    public int updateTaskpool(Taskpool taskpool);

    /**
     * 删除taskPoolView
     * 
     * @param id taskPoolView主键
     * @return 结果
     */
    public int deleteTaskpoolById(String id);

    /**
     * 批量删除taskPoolView
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTaskpoolByIds(String[] ids);
}
