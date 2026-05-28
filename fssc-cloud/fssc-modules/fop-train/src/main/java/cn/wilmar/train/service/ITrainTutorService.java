package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.TrainTutor;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 带教管理Service接口
 *
 * @author shijunyi
 * @date 2024-02-03
 */
public interface ITrainTutorService extends IService<TrainTutor>
{
    /**
     * 查询
     *
     * @param id 带教管理主键
     * @return 带教管理
     */
    public TrainTutor selectTrainTutorById(Long id);

    /**
     * 查询列表
     *
     * @param trainTutor 带教管理
     * @return 带教管理集合
     */
    public List<TrainTutor> selectTrainTutorList(TrainTutor trainTutor);

    /**
     * 新增
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    public boolean insertTrainTutor(TrainTutor trainTutor);

    /**
     * 修改
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    public boolean updateTrainTutor(TrainTutor trainTutor);

    /**
     * 批量删除
     *
     * @param ids 需要删除的带教管理主键集合
     * @return 结果
     */
    public boolean deleteTrainTutorByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 带教管理主键
     * @return 结果
     */
    public boolean deleteTrainTutorById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainTutor(List<TrainTutor> dataList, boolean updateSupport, String operName);
}
