package cn.wilmar.train.service.impl;

import java.util.Date;
import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainLabelMapper;
import cn.wilmar.train.domain.TrainLabel;
import cn.wilmar.train.service.ITrainLabelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 培训标签Service业务层处理
 *
 * @author shijunyi
 * @date 2023-12-29
 */
@Service
public class TrainLabelServiceImpl extends ServiceImpl<TrainLabelMapper, TrainLabel> implements ITrainLabelService
{
    @Autowired
    private TrainLabelMapper trainLabelMapper;


    /**
     * 查询培训标签
     *
     * @param id 培训标签主键
     * @return 培训标签
     */
    @Slave
    @Override
    public TrainLabel selectTrainLabelById(Long id) {
        return trainLabelMapper.selectTrainLabelById(id);
    }

    /**
     * 查询培训标签列表
     *
     * @param trainLabel 培训标签
     * @return 培训标签
     */
    @Slave
    @Override
    public List<TrainLabel> selectTrainLabelList(TrainLabel trainLabel) {
        return trainLabelMapper.selectTrainLabelList(trainLabel);
    }

    /**
     * 新增培训标签
     *
     * @param trainLabel 培训标签
     * @return 结果
     */
    @Override
    public int insertTrainLabel(TrainLabel trainLabel) {
        trainLabel.setCreateTime(DateUtils.getNowDate());
        return trainLabelMapper.insertTrainLabel(trainLabel);
    }

    /**
     * 批量删除培训标签
     *
     * @param ids 需要删除的培训标签主键
     * @return 结果
     */
    @Override
    public int deleteTrainLabelByIds(Long[] ids)
    {
        return trainLabelMapper.deleteTrainLabelByIds(ids);
    }

    @Override
    public boolean adds(List<String> datas) {
        for (String data : datas) {
            TrainLabel trainLabel = new TrainLabel();
            trainLabel.setCreateTime(new Date());
            trainLabel.setTrainLabel(data);
            trainLabelMapper.insertTrainLabel(trainLabel);
        }
        return true;
    }

}
