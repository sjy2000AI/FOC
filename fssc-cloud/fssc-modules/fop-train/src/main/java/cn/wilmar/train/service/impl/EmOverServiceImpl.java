package cn.wilmar.train.service.impl;

import cn.wilmar.train.mapper.EmOverMapper;
import cn.wilmar.train.service.EmOverService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.train.domain.EmOvertime;
import org.springframework.stereotype.Service;

@Service
public class EmOverServiceImpl extends ServiceImpl<EmOverMapper, EmOvertime> implements EmOverService {
}
