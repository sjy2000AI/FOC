package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.FlawissueTypeMdata;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 瑕疵问题类别主数据Service接口
 * 
 * @author lujunda
 * @date 2025-05-29
 */
public interface IFlawissueTypeMdataService extends IService<FlawissueTypeMdata>
{
    /**
     * 查询
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 瑕疵问题类别主数据
     */
    public FlawissueTypeMdata selectFlawissueTypeMdataById(String id);

    /**
     * 查询列表
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 瑕疵问题类别主数据集合
     */
    public List<FlawissueTypeMdata> selectFlawissueTypeMdataList(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 新增
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    public boolean insertFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 修改
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    public boolean updateFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵问题类别主数据主键集合
     * @return 结果
     */
    public boolean deleteFlawissueTypeMdataByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 结果
     */
    public boolean deleteFlawissueTypeMdataById(String id);

    /**
     * 导入
     *
     */
    public String importFlawissueTypeMdata(List<FlawissueTypeMdata> dataList, boolean updateSupport, String operName);

    List<FlawissueTypeMdata.FlawTypeTree> getFlawTypeTree(String processTypeCode);
}
