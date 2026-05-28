package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.MaycurCarOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MaycurFetchCarMapper extends BaseMapper<MaycurCarOrder> {
    List<MaycurCarOrder> listByQueryCar(String query);
    List<MaycurCarOrder> listByQueryCars(@Param("querys") List<String> querys);
}
