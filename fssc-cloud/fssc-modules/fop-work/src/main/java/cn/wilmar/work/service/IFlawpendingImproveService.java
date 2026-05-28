package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawpendingImprove;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 改善措施Service接口
 * 
 * @author lujunda
 * @date 2025-06-03
 */
public interface IFlawpendingImproveService extends IService<FlawpendingImprove>
{
    /**
     * 查询
     * 
     * @param id 改善措施主键
     * @return 改善措施
     */
    public FlawpendingImprove selectFlawpendingImproveById(String id);

    /**
     * 查询列表
     * 
     * @param flawpendingImprove 改善措施
     * @return 改善措施集合
     */
    public List<FlawpendingImprove> selectFlawpendingImproveList(FlawpendingImprove flawpendingImprove);

    /**
     * 新增
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    public boolean insertFlawpendingImprove(FlawpendingImprove flawpendingImprove);

    /**
     * 修改
     * 
     * @param flawpendingImprove 改善措施
     * @return 结果
     */
    public boolean updateFlawpendingImprove(FlawpendingImprove flawpendingImprove);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的改善措施主键集合
     * @return 结果
     */
    public boolean deleteFlawpendingImproveByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 改善措施主键
     * @return 结果
     */
    public boolean deleteFlawpendingImproveById(String id);

    /**
     * 导入
     *
     */
    public String importFlawpendingImprove(List<FlawpendingImprove> dataList, boolean updateSupport, String operName);
}
