package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.DiffFormMatchUpdate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @author xinpu
 * @description 针对表【diff_form_match_update(未匹配数据跟进流程-对账平台推送变更数据表)】的数据库操作Mapper
 * @createDate 2024-01-03 08:49:37
 * @Entity cn.wilmar.acrc.domain.DiffFormMatchUpdate
 */
public interface DiffFormMatchUpdateMapper extends BaseMapper<DiffFormMatchUpdate> {

    int confirmUpdateData(String businessId);

}




