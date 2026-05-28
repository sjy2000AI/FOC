package cn.wilmar.train.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.train.domain.EmLeave;
import cn.wilmar.train.mapper.ApiMapper;
import cn.wilmar.train.service.ApiService;
import org.springframework.stereotype.Service;

@Service
public class ApiServiceImpl extends ServiceImpl<ApiMapper, EmLeave> implements ApiService {
}
