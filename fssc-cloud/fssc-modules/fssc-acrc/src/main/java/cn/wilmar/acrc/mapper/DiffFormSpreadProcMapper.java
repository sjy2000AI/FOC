package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_proc(价差流程显示数据表)】的数据库操作Mapper
 * @createDate 2024-01-22 17:20:15
 * @Entity cn.wilmar.acrc.domain.DiffFormSpreadProc
 */
public interface DiffFormSpreadProcMapper extends BaseMapper<DiffFormSpreadProc> {

    List<Integer> searchGroupNoList(String businessId);

    int updateProcDataByGroupNoBatch(List<DiffFormSpreadProc> data);

}




