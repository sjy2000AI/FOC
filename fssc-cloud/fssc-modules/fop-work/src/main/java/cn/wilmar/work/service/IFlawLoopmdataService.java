package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawLoopmdata;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 质量循环管理-循环明细主数据Service接口
 * 
 * @author lujunda
 * @date 2025-06-09
 */
public interface IFlawLoopmdataService extends IService<FlawLoopmdata>
{
    /**
     * 查询
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 质量循环管理-循环明细主数据
     */
    public FlawLoopmdata selectFlawLoopmdataById(String id);

    /**
     * 查询列表
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 质量循环管理-循环明细主数据集合
     */
    public List<FlawLoopmdata> selectFlawLoopmdataList(FlawLoopmdata flawLoopmdata);

    /**
     * 新增
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    public boolean insertFlawLoopmdata(FlawLoopmdata flawLoopmdata);

    /**
     * 修改
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    public boolean updateFlawLoopmdata(FlawLoopmdata flawLoopmdata);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量循环管理-循环明细主数据主键集合
     * @return 结果
     */
    public boolean deleteFlawLoopmdataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 结果
     */
    public boolean deleteFlawLoopmdataById(String id);

    /**
     * 导入
     *
     */
    public String importFlawLoopmdata(List<FlawLoopmdata> dataList, boolean updateSupport, String operName);

    /**
     * 获取全量数据（树形结构）
     * 返回格式：
     * [
     *   {
     *     "title": "循环名称A",
     *     "value": "loopNameA",
     *     "children": [
     *       { "title": "明细A1", "value": "detailA1" }
     *     ]
     *   }
     * ]
     */
    List<FlawLoopmdata.LoopNode> getLoopNameDetailTree();
}
