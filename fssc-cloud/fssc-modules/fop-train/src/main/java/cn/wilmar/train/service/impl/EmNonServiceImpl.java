package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.TrainEmNonTime;
import cn.wilmar.train.mapper.EmNonMapper;
import cn.wilmar.train.service.EmNonService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class EmNonServiceImpl extends ServiceImpl<EmNonMapper, TrainEmNonTime> implements EmNonService {
}
