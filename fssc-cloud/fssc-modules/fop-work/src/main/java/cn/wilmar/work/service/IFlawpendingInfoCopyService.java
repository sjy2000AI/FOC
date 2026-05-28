package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingInfoCopy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵分析实际Service接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface IFlawpendingInfoCopyService extends IService<FlawpendingInfoCopy>
{
    /**
     * 查询
     * 
     * @param id 瑕疵分析实际主键
     * @return 瑕疵分析实际
     */
    public FlawpendingInfoCopy selectFlawpendingInfoCopyById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 瑕疵分析实际集合
     */
    public List<FlawpendingInfoCopy> selectFlawpendingInfoCopyList(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 新增
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    public boolean insertFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 修改
     * 
     * @param flawpendingInfoCopy 瑕疵分析实际
     * @return 结果
     */
    public boolean updateFlawpendingInfoCopy(FlawpendingInfoCopy flawpendingInfoCopy);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵分析实际主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingInfoCopyByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵分析实际主键
     * @return 结果
     */
    public boolean deleteFlawpendingInfoCopyById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingInfoCopy(List<FlawpendingInfoCopy> dataList, boolean updateSupport, String operName);

    List<FlawpendingInfoCopy> getFlawpendingInfoByProcessNumber(String processNumber);
}
