package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainOaRecordTurnover;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface TrainOaRecordTurnoverMapper  extends BaseMapper<TrainOaRecordTurnover> {

    /**
     * 查询考勤日志列表
     *
     * @param trainOaRecordTurnover 考勤日志
     * @return 考勤日志集合
     */
    public List<TrainOaRecordTurnover> selectTrainOaRecordTurnoverList(TrainOaRecordTurnover trainOaRecordTurnover);
}
