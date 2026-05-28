package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainEmNonTime;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 员工非作业信息接口Service接口
 * 
 * @author kongjie
 * @date 2024-04-26
 */
public interface ITrainEmNonTimeService extends IService<TrainEmNonTime>
{
    /**
     * 查询
     * 
     * @param ids 员工非作业信息接口主键
     * @return 员工非作业信息接口
     */
    public TrainEmNonTime selectTrainEmNonTimeByIds(Long ids);

    /**
     * 查询列表
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 员工非作业信息接口集合
     */
    public List<TrainEmNonTime> selectTrainEmNonTimeList(TrainEmNonTime trainEmNonTime);

    /**
     * 新增
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    public boolean insertTrainEmNonTime(TrainEmNonTime trainEmNonTime);

    /**
     * 修改
     * 
     * @param trainEmNonTime 员工非作业信息接口
     * @return 结果
     */
    public boolean updateTrainEmNonTime(TrainEmNonTime trainEmNonTime);

    /**
     * 批量删除
     * 
     * @param idss 需要删除的员工非作业信息接口主键集合
     * @return 结果
     */
    public boolean deleteTrainEmNonTimeByIdss(Long[] idss);

    /**
     * 删除信息
     * 
     * @param ids 员工非作业信息接口主键
     * @return 结果
     */
    public boolean deleteTrainEmNonTimeByIds(Long ids);

    /**
     * 导入
     *
     */
    public String importTrainEmNonTime(List<TrainEmNonTime> dataList, boolean updateSupport, String operName);
}
