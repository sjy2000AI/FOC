package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.EmLeave;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 员工请休假信息Service接口
 * 
 * @author kongjie
 * @date 2024-03-19
 */
public interface IEmLeaveService extends IService<EmLeave>
{
    /**
     * 查询
     * 
     * @param id 员工请休假信息主键
     * @return 员工请休假信息
     */
    public EmLeave selectEmLeaveById(Long id);

    /**
     * 查询列表
     * 
     * @param emLeave 员工请休假信息
     * @return 员工请休假信息集合
     */
    public List<EmLeave> selectEmLeaveList(EmLeave emLeave);

    /**
     * 新增
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    public boolean insertEmLeave(EmLeave emLeave);

    /**
     * 修改
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    public boolean updateEmLeave(EmLeave emLeave);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的员工请休假信息主键集合
     * @return 结果
     */
    public boolean deleteEmLeaveByIds(Long[] ids);

    /**
     * 删除信息
     * 
     * @param id 员工请休假信息主键
     * @return 结果
     */
    public boolean deleteEmLeaveById(Long id);

    /**
     * 导入
     *
     */
    public String importEmLeave(List<EmLeave> dataList, boolean updateSupport, String operName);

    List<EmLeave> getYear(EmLeave emLeave);
}
