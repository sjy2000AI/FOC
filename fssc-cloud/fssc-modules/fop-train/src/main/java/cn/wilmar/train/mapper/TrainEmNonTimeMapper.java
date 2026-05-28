package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainEmNonTime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 员工非作业信息接口Mapper接口
 * 
 * @author kongjie
 * @date 2024-04-26
 */
public interface TrainEmNonTimeMapper extends BaseMapper<TrainEmNonTime>
{
    /**
     * 查询员工非作业信息接口
     * 
     * @param ids 员工非作业信息接口主键
     * @return 员工非作业信息接口
     */
    public TrainEmNonTime selectTrainEmNonTimeByIds(Long ids);

    /**
     * 查询员工非作业信息接口列表
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 员工非作业信息接口集合
     */
    public List<TrainEmNonTime> selectTrainEmNonTimeList(TrainEmNonTime trainEmNonTime);

    /**
     * 新增员工非作业信息接口
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    public int insertTrainEmNonTime(TrainEmNonTime trainEmNonTime);

    /**
     * 修改员工非作业信息接口
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    public int updateTrainEmNonTime(TrainEmNonTime trainEmNonTime);

    /**
     * 删除员工非作业信息接口
     * 
     * @param ids 员工非作业信息接口主键
     * @return 结果
     */
    public int deleteTrainEmNonTimeByIds(Long ids);

    /**
     * 批量删除员工非作业信息接口
     * 
     * @param idss 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainEmNonTimeByIdss(Long[] idss);
}
