package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingImproveCopy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 改善措施实体Service接口
 * 
 * @author shijunyi
 * @date 2025-07-21
 */
public interface IFlawpendingImproveCopyService extends IService<FlawpendingImproveCopy>
{
    /**
     * 查询
     * 
     * @param id 改善措施实体主键
     * @return 改善措施实体
     */
    public FlawpendingImproveCopy selectFlawpendingImproveCopyById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 改善措施实体集合
     */
    public List<FlawpendingImproveCopy> selectFlawpendingImproveCopyList(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 新增
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    public boolean insertFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 修改
     * 
     * @param flawpendingImproveCopy 改善措施实体
     * @return 结果
     */
    public boolean updateFlawpendingImproveCopy(FlawpendingImproveCopy flawpendingImproveCopy);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的改善措施实体主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingImproveCopyByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 改善措施实体主键
     * @return 结果
     */
    public boolean deleteFlawpendingImproveCopyById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingImproveCopy(List<FlawpendingImproveCopy> dataList, boolean updateSupport, String operName);

}
