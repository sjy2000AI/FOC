package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.TrainUserinfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

public interface TrainUserinfoMapper extends BaseMapper<TrainUserinfo> {
    void sendAlls(Long Id);
}
