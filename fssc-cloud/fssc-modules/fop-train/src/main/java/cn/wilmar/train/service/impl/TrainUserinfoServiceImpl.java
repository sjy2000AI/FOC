package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainUserinfo;
import cn.wilmar.train.mapper.TrainUserinfoMapper;
import cn.wilmar.train.service.TrainUserinfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainUserinfoServiceImpl extends ServiceImpl<TrainUserinfoMapper, TrainUserinfo> implements TrainUserinfoService {
    @Autowired
    private TrainUserinfoMapper trainUserinfoMapper;
    @Override
    public void sendAll(Long[] array) {
        for (Long Id : array) {
            trainUserinfoMapper.sendAlls(Id);
        }
    }
}
