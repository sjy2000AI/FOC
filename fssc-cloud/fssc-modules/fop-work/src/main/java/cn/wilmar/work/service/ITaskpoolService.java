package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.Taskpool;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * taskPoolViewService接口
 * 
 * @author lujunda
 * @date 2025-02-08
 */
public interface ITaskpoolService extends IService<Taskpool>
{
    /**
     * 查询
     * 
     * @param id taskPoolView主键
     * @return taskPoolView
     */
    public Taskpool selectTaskpoolById(String id);

    /**
     * 查询列表
     * 
     * @param taskpool taskPoolView
     * @return taskPoolView集合
     */
    public List<Taskpool> selectTaskpoolList(Taskpool taskpool);

    /**
     * 新增
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    public boolean insertTaskpool(Taskpool taskpool);

    /**
     * 修改
     * 
     * @param taskpool taskPoolView
     * @return 结果
     */
    public boolean updateTaskpool(Taskpool taskpool);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的taskPoolView主键集合
     * @return 结果
     */
    public boolean deleteTaskpoolByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id taskPoolView主键
     * @return 结果
     */
    public boolean deleteTaskpoolById(String id);

    /**
     * 导入
     *
     */
    public String importTaskpool(List<Taskpool> dataList, boolean updateSupport, String operName);
}
