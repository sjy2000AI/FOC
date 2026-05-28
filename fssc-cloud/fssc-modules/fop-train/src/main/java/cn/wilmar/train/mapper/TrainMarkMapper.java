package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainMark;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 员工积分档案Mapper接口
 * 
 * @author shijunyi
 * @date 2024-05-17
 */
public interface TrainMarkMapper extends BaseMapper<TrainMark>
{
    /**
     * 查询员工积分档案
     * 
     * @param id 员工积分档案主键
     * @return 员工积分档案
     */
    public TrainMark selectTrainMarkById(String id);

    /**
     * 查询员工积分档案列表
     * 
     * @param trainMark 员工积分档案
     * @return 员工积分档案集合
     */
    public List<TrainMark> selectTrainMarkList(@Param("trainMark") TrainMark trainMark, @Param("fopSystemSchema") String fopSystemSchema);


    /**
     * 查询员工积分档案列表
     *
     *
     * @return 员工积分档案集合
     */
    List<LinkedHashMap<String, Object>> getMark( String nickName);
    /**
     * 新增员工积分档案
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    public int insertTrainMark(TrainMark trainMark);

    /**
     * 修改员工积分档案
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    public int updateTrainMark(TrainMark trainMark);

    /**
     * 删除员工积分档案
     * 
     * @param id 员工积分档案主键
     * @return 结果
     */
    public int deleteTrainMarkById(Long id);

    /**
     * 批量删除员工积分档案
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainMarkByIds(Long[] ids);
}
