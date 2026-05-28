package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.TrainTutor;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 带教管理Mapper接口
 *
 * @author shijunyi
 * @date 2024-02-03
 */
public interface TrainTutorMapper extends BaseMapper<TrainTutor>
{
    /**
     * 查询带教管理
     *
     * @param id 带教管理主键
     * @return 带教管理
     */
    public TrainTutor selectTrainTutorById(Long id);

    /**
     * 查询带教管理列表
     *
     * @param trainTutor 带教管理
     * @return 带教管理集合
     */
    public List<TrainTutor> selectTrainTutorList(TrainTutor trainTutor);

    /**
     * 新增带教管理
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    public int insertTrainTutor(TrainTutor trainTutor);

    /**
     * 修改带教管理
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    public int updateTrainTutor(TrainTutor trainTutor);

    /**
     * 删除带教管理
     *
     * @param id 带教管理主键
     * @return 结果
     */
    public int deleteTrainTutorById(Long id);

    /**
     * 批量删除带教管理
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainTutorByIds(Long[] ids);
}
