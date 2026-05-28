package cn.wilmar.work.service;

import cn.wilmar.work.domain.PositionDesc;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 岗位描述Service接口
 * 
 * @author kongjie
 * @date 2023-11-21
 */
public interface IPositionDescService extends IService<PositionDesc>
{
    /**
     * 查询岗位描述
     * 
     * @param id 岗位描述主键
     * @return 岗位描述
     */
    public PositionDesc selectPositionDescById(String id);

    /**
     * 查询岗位描述列表
     * 
     * @param positionDesc 岗位描述
     * @return 岗位描述集合
     */
    public List<PositionDesc> selectPositionDescList(PositionDesc positionDesc);

    /**
     * 新增岗位描述
     * 
     * @param positionDesc 岗位描述
     * @return 结果
     */
    public int insertPositionDesc(PositionDesc positionDesc);

    /**
     * 修改岗位描述
     * 
     * @param positionDesc 岗位描述
     * @return 结果
     */
    public int updatePositionDesc(PositionDesc positionDesc);

    /**
     * 批量删除岗位描述
     * 
     * @param ids 需要删除的岗位描述主键集合
     * @return 结果
     */
    public int deletePositionDescByIds(String[] ids);

    /**
     * 删除岗位描述信息
     * 
     * @param id 岗位描述主键
     * @return 结果
     */
    public int deletePositionDescById(String id);

    Map<String,List<PositionDesc>> splitSelect();

    /**
     * 根据postCode进行in查询
     * @author kongjie
     */
    public List<PositionDesc> listByPostCodes(List<String> postCodeList);

    /**
     * 根据岗位编码查询岗位描述
     * @author kongjie
     */
    public PositionDesc getPostNameByCode(String postCode);

    List<PositionDesc> getpermitli();


    /**
     * 导入
     *
     */
    public String importPositionDesc(List<PositionDesc> dataList, boolean updateSupport, String operName);
}
