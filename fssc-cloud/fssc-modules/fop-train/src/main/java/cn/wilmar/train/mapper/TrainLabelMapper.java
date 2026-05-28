package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.TrainLabel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 培训标签Mapper接口
 *
 * @author shijunyi
 * @date 2023-12-29
 */
public interface TrainLabelMapper extends BaseMapper<TrainLabel>
{
    /**
     * 查询培训标签
     *
     * @param id 培训标签主键
     * @return 培训标签
     */
    public TrainLabel selectTrainLabelById(Long id);

    /**
     * 查询培训标签列表
     *
     * @param trainLabel 培训标签
     * @return 培训标签集合
     */
    public List<TrainLabel> selectTrainLabelList(TrainLabel trainLabel);

    /**
     * 新增培训标签
     *
     * @param trainLabel 培训标签
     * @return 结果
     */
    public int insertTrainLabel(TrainLabel trainLabel);


    /**
     * 批量删除培训标签
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainLabelByIds(Long[] ids);
}
