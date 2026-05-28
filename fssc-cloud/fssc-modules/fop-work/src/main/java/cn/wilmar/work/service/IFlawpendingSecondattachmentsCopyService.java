package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingSecondattachmentsCopy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审核岗二次实体Service接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface IFlawpendingSecondattachmentsCopyService extends IService<FlawpendingSecondattachmentsCopy>
{
    /**
     * 查询
     * 
     * @param id 审核岗二次实体主键
     * @return 审核岗二次实体
     */
    public FlawpendingSecondattachmentsCopy selectFlawpendingSecondattachmentsCopyById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 审核岗二次实体集合
     */
    public List<FlawpendingSecondattachmentsCopy> selectFlawpendingSecondattachmentsCopyList(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 新增
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    public boolean insertFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 修改
     * 
     * @param flawpendingSecondattachmentsCopy 审核岗二次实体
     * @return 结果
     */
    public boolean updateFlawpendingSecondattachmentsCopy(FlawpendingSecondattachmentsCopy flawpendingSecondattachmentsCopy);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核岗二次实体主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingSecondattachmentsCopyByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 审核岗二次实体主键
     * @return 结果
     */
    public boolean deleteFlawpendingSecondattachmentsCopyById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingSecondattachmentsCopy(List<FlawpendingSecondattachmentsCopy> dataList, boolean updateSupport, String operName);
}
