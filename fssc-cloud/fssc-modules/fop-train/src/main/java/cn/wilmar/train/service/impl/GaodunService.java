package cn.wilmar.train.service.impl;

import cn.wilmar.train.mapper.GaodunMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GaodunService {
    @Autowired
    private GaodunMapper gaodunMapper;

    public String checkUsername(String username) {
        return gaodunMapper.checkUsername(username);
    }
}
