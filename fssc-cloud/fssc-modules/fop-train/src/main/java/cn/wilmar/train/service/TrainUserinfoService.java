package cn.wilmar.train.service;

import cn.wilmar.train.domain.TrainUserinfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface TrainUserinfoService extends IService<TrainUserinfo> {
    void sendAll(Long[] array);
}
