package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingFirstattachmentsCopy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核岗第一次实体Service接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface IFlawpendingFirstattachmentsCopyService extends IService<FlawpendingFirstattachmentsCopy>
{
    /**
     * 查询
     * 
     * @param id 审核岗第一次实体主键
     * @return 审核岗第一次实体
     */
    public FlawpendingFirstattachmentsCopy selectFlawpendingFirstattachmentsCopyById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 审核岗第一次实体集合
     */
    public List<FlawpendingFirstattachmentsCopy> selectFlawpendingFirstattachmentsCopyList(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 新增
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    public boolean insertFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 修改
     * 
     * @param flawpendingFirstattachmentsCopy 审核岗第一次实体
     * @return 结果
     */
    public boolean updateFlawpendingFirstattachmentsCopy(FlawpendingFirstattachmentsCopy flawpendingFirstattachmentsCopy);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗第一次实体主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingFirstattachmentsCopyByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核岗第一次实体主键
     * @return 结果
     */
    public boolean deleteFlawpendingFirstattachmentsCopyById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingFirstattachmentsCopy(List<FlawpendingFirstattachmentsCopy> dataList, boolean updateSupport, String operName);

}
