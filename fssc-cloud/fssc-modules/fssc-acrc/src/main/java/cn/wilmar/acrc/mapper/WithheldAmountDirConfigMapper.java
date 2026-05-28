package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.WithheldAmountDirConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface WithheldAmountDirConfigMapper extends BaseMapper<WithheldAmountDirConfig> {

    /**
     * 通配符匹配：配置记录中 null 字段视为通配，非 null 字段必须与入参完全一致
     *
     * @param grp          集团（入参为 null 时只匹配配置中该字段为 null 的记录）
     * @param systemCode   系统编码
     * @param customerCode 客户编码
     * @return 存在匹配记录返回 1，否则返回 0
     */
    int existsWildcardMatch(@Param("grp") String grp,
                            @Param("systemCode") String systemCode,
                            @Param("customerCode") String customerCode);
}
