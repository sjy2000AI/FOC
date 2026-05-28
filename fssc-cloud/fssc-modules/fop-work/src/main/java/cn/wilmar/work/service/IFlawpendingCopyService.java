package cn.wilmar.work.service;

import java.util.List;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.FlawpendingCopy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵备份Service接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface IFlawpendingCopyService extends IService<FlawpendingCopy>
{
    /**
     * 查询
     * 
     * @param id 瑕疵备份主键
     * @return 瑕疵备份
     */
    public FlawpendingCopy selectFlawpendingCopyById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 瑕疵备份集合
     */
    public List<FlawpendingCopy> selectFlawpendingCopyList(FlawpendingCopy flawpendingCopy);

    /**
     * 新增
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    public boolean insertFlawpendingCopy(FlawpendingCopy flawpendingCopy);

    /**
     * 修改
     * 
     * @param flawpendingCopy 瑕疵备份
     * @return 结果
     */
    public boolean updateFlawpendingCopy(FlawpendingCopy flawpendingCopy);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵备份主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingCopyByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵备份主键
     * @return 结果
     */
    public boolean deleteFlawpendingCopyById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingCopy(List<FlawpendingCopy> dataList, boolean updateSupport, String operName);

    /**
     * 查询
     *
     * @param processNumber 瑕疵代办主键
     * @return 瑕疵代办
     */
    public FlawpendingCopy selectFlawpendingByPro(String processNumber);
}
