package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.MaycurCarOrder;
import cn.wilmar.train.domain.MaycurFlightOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MaycurFetchMapper extends BaseMapper<MaycurFlightOrder> {
    List<MaycurFlightOrder> listByQuery(String query);

    List<MaycurFlightOrder> listByQueryFlights(@Param("querys") List<String> querys);
}
