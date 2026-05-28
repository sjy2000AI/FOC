package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainEnrollRegister;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 岗位资质报名记录
 */
public interface ITrainEnrollRegisterService extends IService<TrainEnrollRegister> {

    List<TrainEnrollRegister> selectList(TrainEnrollRegister query);

    int insertRegister(TrainEnrollRegister row);
}
