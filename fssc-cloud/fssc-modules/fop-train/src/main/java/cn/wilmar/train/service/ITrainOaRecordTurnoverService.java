package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainOaRecordTurnover;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ITrainOaRecordTurnoverService  extends IService<TrainOaRecordTurnover> {
    List<TrainOaRecordTurnover> selectTrainOaRecordTurnoverList(TrainOaRecordTurnover trainOaRecordTurnover);
}
