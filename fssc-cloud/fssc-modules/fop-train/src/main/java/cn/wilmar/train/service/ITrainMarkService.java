package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainMark;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 员工积分档案Service接口
 * 
 * @author shijunyi
 * @date 2024-05-17
 */
public interface ITrainMarkService extends IService<TrainMark>
{
    /**
     * 查询
     * 
     * @param id 员工积分档案主键
     * @return 员工积分档案
     */
    public TrainMark selectTrainMarkById(String id);

    /**
     * 查询列表
     * 
     * @param trainMark 员工积分档案
     * @return 员工积分档案集合
     */
    public List<TrainMark> selectTrainMarkList(TrainMark trainMark);

    /**
     * 查询列表
     *
     *
     * @return 员工积分档案集合
     */
    List<LinkedHashMap<String,Object>> getMark( String nickName);

    /**
     * 新增
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    public int insertTrainMark(TrainMark trainMark);

    /**
     * 修改
     * 
     * @param trainMark 员工积分档案
     * @return 结果
     */
    public int updateTrainMark(TrainMark trainMark);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的员工积分档案主键集合
     * @return 结果
     */
    public boolean deleteTrainMarkByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 员工积分档案主键
     * @return 结果
     */
    public boolean deleteTrainMarkById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainMark(List<TrainMark> dataList, boolean updateSupport, String operName);
}
