package cn.wilmar.train.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.train.domain.EmNonShangHaiDetailTime;
import cn.wilmar.train.mapper.EmNonShanghaiDetailMapper;
import cn.wilmar.train.service.EmNonShanghaiDetailService;
import org.springframework.stereotype.Service;

@Service
public class EmNonShanghaiDetailServiceImpl extends ServiceImpl<EmNonShanghaiDetailMapper, EmNonShangHaiDetailTime> implements EmNonShanghaiDetailService {
}
