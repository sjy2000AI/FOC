package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgDiscountTypeBear;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_discount_type_bear(票折扣款类型和差异承担方配置表)】的数据库操作Service
 * @createDate 2024-11-18 23:35:02
 */
public interface ICfgDiscountTypeBearService extends IService<CfgDiscountTypeBear> {

    String isCfgKeyExisted(List<CfgDiscountTypeBear> input);

    /**
     * @Description 根据流程编码，事业部和扣款类型查询配置的差异承担方
     * @param procType 流程编码
     * @param deductionTypeCode 扣款类型
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DicDataDto>
     * @Author xinpu
     * @Date 2024-12-24 10:50
     */
    List<DicDataDto> getBearByFilter(String procType, String deductionTypeCode);
}
