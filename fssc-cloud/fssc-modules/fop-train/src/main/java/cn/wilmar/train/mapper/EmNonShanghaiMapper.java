package cn.wilmar.train.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.wilmar.train.domain.EmNonShangHaiTime;

import java.util.List;

public interface EmNonShanghaiMapper extends BaseMapper<EmNonShangHaiTime> {
    List<EmNonShangHaiTime> selectEmLeaveList(EmNonShangHaiTime emLeave);

}
