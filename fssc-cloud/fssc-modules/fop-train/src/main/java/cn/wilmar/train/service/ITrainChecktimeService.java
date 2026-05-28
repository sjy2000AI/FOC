package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainChecktime;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

public interface ITrainChecktimeService extends IService<TrainChecktime> {
    /**
     * 查询
     *
     * @param id checktime主键
     * @return checktime
     */
    public TrainChecktime selectTrainChecktimeById(Long id);

    /**
     * 查询列表
     *
     * @param trainChecktime checktime
     * @return checktime集合
     */
    public List<TrainChecktime> selectTrainChecktimeList(TrainChecktime trainChecktime);

    /**
     * 新增
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    public boolean insertTrainChecktime(TrainChecktime trainChecktime);

    /**
     * 修改
     *
     * @param trainChecktime checktime
     * @return 结果
     */
    public boolean updateTrainChecktime(TrainChecktime trainChecktime);

    /**
     * 批量删除
     *
     * @param ids 需要删除的checktime主键集合
     * @return 结果
     */
    public boolean deleteTrainChecktimeByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id checktime主键
     * @return 结果
     */
    public boolean deleteTrainChecktimeById(Long id);

    /**
     * 导入
     *
     */
    public String importTrainChecktime(List<TrainChecktime> dataList, boolean updateSupport, String operName);

    TrainChecktime getUserTime(String name, Date date);

    List<TrainChecktime> selectMyTrainChecktimeList(TrainChecktime trainChecktime, String nickName);
}
