package cn.wilmar.train.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.wilmar.train.domain.EmNonShangHaiDetailTime;
import cn.wilmar.train.domain.EmNonShangHaiTime;

import java.util.List;

public interface EmNonShanghaiService extends IService<EmNonShangHaiTime> {
    List<EmNonShangHaiTime> selectEmLeaveList(EmNonShangHaiTime emLeave);

    List<EmNonShangHaiDetailTime> listSun(EmNonShangHaiDetailTime emNonShangHaiDetailTime);
}
