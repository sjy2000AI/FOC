package cn.wilmar.work.service;

import cn.wilmar.work.domain.PositionPermit;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 岗位权限Service接口
 * 
 * @author kongjie
 * @date 2023-11-21
 */
public interface IPositionPermitService extends IService<PositionPermit>
{
    /**
     * 查询岗位权限
     * 
     * @param id 岗位权限主键
     * @return 岗位权限
     */
    public PositionPermit selectPositionPermitById(String id);

    /**
     * 查询岗位权限列表
     * 
     * @param positionPermit 岗位权限
     * @return 岗位权限集合
     */
    public List<PositionPermit> selectPositionPermitList(PositionPermit positionPermit);

    /**
     * 新增岗位权限
     * 
     * @param positionPermit 岗位权限
     * @return 结果
     */
    public int insertPositionPermit(PositionPermit positionPermit);

    /**
     * 修改岗位权限
     * 
     * @param positionPermit 岗位权限
     * @return 结果
     */
    public int updatePositionPermit(PositionPermit positionPermit);

    /**
     * 批量删除岗位权限
     * 
     * @param ids 需要删除的岗位权限主键集合
     * @return 结果
     */
    public int deletePositionPermitByIds(String[] ids);

    /**
     * 删除岗位权限信息
     * 
     * @param id 岗位权限主键
     * @return 结果
     */
    public int deletePositionPermitById(String id);

    int zhu_savePermit(PositionPermit positionPermit);

    int zhu_savePermitXiu(PositionPermit positionPermit);

//    int zhu_delete(String usercode, String postcode, String[] postDescs);

    int zhu_delete(String usercode, String postcode, String[] ids);

    int kua_delete(String usercode, String postcode, String[] ids);

    List<PositionPermit> listByPostDescs(List<String> nodeList);

    List<PositionPermit> selectPositionPermitListExport(PositionPermit positionPermit);

    String importPermit(List<PositionPermit> dataList, boolean updateSupport, String operName);

    PositionPermit getByUserCode(String id,String keyword);
}
