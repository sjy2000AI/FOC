package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.PositionPermitBasic;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PositionPermitBasicMapper extends BaseMapper<PositionPermitBasic> {
    List<PositionPermitBasic> selectByUserCode(@Param("userCode") String userCode);
}

