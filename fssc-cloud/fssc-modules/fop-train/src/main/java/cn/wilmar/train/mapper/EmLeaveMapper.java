package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.EmLeave;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 员工请休假信息Mapper接口
 * 
 * @author kongjie
 * @date 2024-03-19
 */
public interface EmLeaveMapper extends BaseMapper<EmLeave>
{
    /**
     * 查询员工请休假信息
     * 
     * @param id 员工请休假信息主键
     * @return 员工请休假信息
     */
    public EmLeave selectEmLeaveById(Long id);

    /**
     * 查询员工请休假信息列表
     * 
     * @param emLeave 员工请休假信息
     * @return 员工请休假信息集合
     */
    public List<EmLeave> selectEmLeaveList(EmLeave emLeave);

    /**
     * 新增员工请休假信息
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    public int insertEmLeave(EmLeave emLeave);

    /**
     * 修改员工请休假信息
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    public int updateEmLeave(EmLeave emLeave);

    /**
     * 删除员工请休假信息
     * 
     * @param id 员工请休假信息主键
     * @return 结果
     */
    public int deleteEmLeaveById(Long id);

    /**
     * 批量删除员工请休假信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEmLeaveByIds(Long[] ids);



    List<EmLeave> getYear(EmLeave emLeave);
}
