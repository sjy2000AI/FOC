package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.PositionDesc;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 岗位描述Mapper接口
 * 
 * @author kongjie
 * @date 2023-11-21
 */
@Repository
public interface PositionDescMapper extends BaseMapper<PositionDesc>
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
     * 删除岗位描述
     * 
     * @param id 岗位描述主键
     * @return 结果
     */
    public int deletePositionDescById(String id);

    /**
     * 批量删除岗位描述
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePositionDescByIds(String[] ids);

    public PositionDesc selectpermit(String postDesc);

    List<PositionDesc> getpermitli();

    int checkPostDesc(@Param("postDesc") String postDesc);

    int checkPostName(@Param("postName") String postName);
}
