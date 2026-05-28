package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcRedLetterHead;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AcrcRedLetterHeadMapper extends BaseMapper<AcrcRedLetterHead> {
    /**
     * 查询红字确认单信息
     *
     * @param filter 查询条件
     * @return List<AcrcRedLetterHead>
     */
    List<AcrcRedLetterHead> searchByFilter(@Param("filter") AcrcRedLetterFilterDto filter);
}
