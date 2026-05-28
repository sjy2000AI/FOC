package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainChecktime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface TrainChecktimeMapper  extends BaseMapper<TrainChecktime> {
    /**
     * 查询checktime
     *
     * @param id checktime主键
     * @return checktime
     */
    public TrainChecktime selectTrainChecktimeById(Long id);

    /**
     * 查询checktime列表
     *
     * @param trainChecktime checktime
     * @return checktime集合
     */
    public List<TrainChecktime> selectTrainChecktimeList(TrainChecktime trainChecktime);

    /**
     * 新增checktime
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    public int insertTrainChecktime(TrainChecktime trainChecktime);

    /**
     * 修改checktime
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    public int updateTrainChecktime(TrainChecktime trainChecktime);

    /**
     * 删除checktime
     *
     * @param id checktime主键
     * @return 结果
     */
    public int deleteTrainChecktimeById(Long id);

    /**
     * 批量删除checktime
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainChecktimeByIds(Long[] ids);

    TrainChecktime getUserTime(@Param("name") String name, @Param("date") Date date);
}
