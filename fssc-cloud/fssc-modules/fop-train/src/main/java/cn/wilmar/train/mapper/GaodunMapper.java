package cn.wilmar.train.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GaodunMapper {

    String checkUsername(String username);
}
