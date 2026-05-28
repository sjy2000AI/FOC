package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.TrainUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 人员管理Mapper接口
 * 
 * @author shijunyi
 * @date 2023-12-28
 */
public interface TrainUserMapper extends BaseMapper<TrainUser>
{
    /**
     * 查询人员管理
     * 
     * @param id 人员管理主键
     * @return 人员管理
     */
    public TrainUser selectTrainUserById(Long id);

    /**
     * 查询人员管理列表
     * 
     * @param trainUser 人员管理
     * @return 人员管理集合
     */
    public List<TrainUser> selectTrainUserList(TrainUser trainUser);

    /**
     * 新增人员管理
     * 
     * @param trainUser 人员管理
     * @return 结果
     */
    public int insertTrainUser(TrainUser trainUser);

    /**
     * 修改人员管理
     * 
     * @param trainUser 人员管理
     * @return 结果
     */
    public int updateTrainUser(TrainUser trainUser);

    /**
     * 删除人员管理
     * 
     * @param id 人员管理主键
     * @return 结果
     */
    public int deleteTrainUserById(Long id);

    /**
     * 批量删除人员管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteTrainUserByIds(Long[] ids);
}
