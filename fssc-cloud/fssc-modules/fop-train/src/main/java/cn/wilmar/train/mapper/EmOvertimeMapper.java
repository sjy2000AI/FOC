package cn.wilmar.train.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.wilmar.train.domain.EmOvertime;

import java.util.List;

/**
 * 员工加班信息Mapper接口
 * 
 * @author shijunyi
 * @date 2024-04-25
 */
public interface EmOvertimeMapper extends BaseMapper<EmOvertime>
{
    /**
     * 查询员工加班信息
     * 
     * @param ids 员工加班信息主键
     * @return 员工加班信息
     */
    public EmOvertime selectEmOvertimeByIds(Long ids);

    /**
     * 查询员工加班信息列表
     * 
     * @param emOvertime 员工加班信息
     * @return 员工加班信息集合
     */
    public List<EmOvertime> selectEmOvertimeList(EmOvertime emOvertime);

    /**
     * 新增员工加班信息
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    public int insertEmOvertime(EmOvertime emOvertime);

    /**
     * 修改员工加班信息
     * 
     * @param emOvertime 员工加班信息
     * @return 结果
     */
    public int updateEmOvertime(EmOvertime emOvertime);

    /**
     * 删除员工加班信息
     * 
     * @param ids 员工加班信息主键
     * @return 结果
     */
    public int deleteEmOvertimeByIds(Long ids);

    /**
     * 批量删除员工加班信息
     * 
     * @param idss 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEmOvertimeByIdss(Long[] idss);
}
