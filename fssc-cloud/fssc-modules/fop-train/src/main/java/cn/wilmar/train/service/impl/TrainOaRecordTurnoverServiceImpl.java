package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainOaRecordTurnover;
import cn.wilmar.train.mapper.TrainOaRecordTurnoverMapper;
import cn.wilmar.train.service.ITrainOaRecordTurnoverService;
import com.baomidou.dynamic.datasource.annotation.Slave;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainOaRecordTurnoverServiceImpl extends ServiceImpl<TrainOaRecordTurnoverMapper, TrainOaRecordTurnover> implements ITrainOaRecordTurnoverService {

    @Autowired
    private TrainOaRecordTurnoverMapper trainOaRecordTurnoverMapper;

    /**
     * 查询列表
     *
     * @param trainOaRecordTurnover 考勤日志
     * @return 考勤日志
     */
    @Slave
    @Override
    public List<TrainOaRecordTurnover> selectTrainOaRecordTurnoverList(TrainOaRecordTurnover trainOaRecordTurnover) {
        return trainOaRecordTurnoverMapper.selectTrainOaRecordTurnoverList(trainOaRecordTurnover);
    }
}
