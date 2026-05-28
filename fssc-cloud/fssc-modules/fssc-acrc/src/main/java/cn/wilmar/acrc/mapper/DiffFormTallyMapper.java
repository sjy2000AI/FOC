package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.DiffFormTally;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_tally(未理货跟进表)】的数据库操作Mapper
 * @createDate 2023-12-25 16:44:04
 * @Entity cn.wilmar.acrc.domain.DiffFormTally
 */
public interface DiffFormTallyMapper extends BaseMapper<DiffFormTally> {
    int saveAndUpdateItem(List<DiffFormTally> tallyList);

}




