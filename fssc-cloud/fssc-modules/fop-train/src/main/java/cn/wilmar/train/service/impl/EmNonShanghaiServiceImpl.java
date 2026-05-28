package cn.wilmar.train.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.train.domain.EmNonShangHaiDetailTime;
import cn.wilmar.train.domain.EmNonShangHaiTime;
import cn.wilmar.train.mapper.EmNonShanghaiMapper;
import cn.wilmar.train.service.EmNonShanghaiDetailService;
import cn.wilmar.train.service.EmNonShanghaiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmNonShanghaiServiceImpl extends ServiceImpl<EmNonShanghaiMapper, EmNonShangHaiTime> implements EmNonShanghaiService {

    @Autowired
    private EmNonShanghaiMapper emNonShanghaiMapper;
    @Autowired
    private EmNonShanghaiDetailService emNonShanghaiDetailService;

    @Override
    public List<EmNonShangHaiTime> selectEmLeaveList(EmNonShangHaiTime emLeave) {
        return emNonShanghaiMapper.selectEmLeaveList(emLeave);
    }

    @Override
    public List<EmNonShangHaiDetailTime> listSun(EmNonShangHaiDetailTime emNonShangHaiDetailTime) {
        List<EmNonShangHaiDetailTime> list = emNonShanghaiDetailService.lambdaQuery().eq(EmNonShangHaiDetailTime::getShanghaiId, emNonShangHaiDetailTime.getShanghaiId()).list();
        return list;
    }
}
