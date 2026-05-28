package cn.wilmar.diff.service;

import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.MdmKmisPsact;
import cn.wilmar.diff.domain.dto.KmisPsactMessageDto;
import cn.wilmar.diff.domain.vo.KmisPriceActivityOrderVo;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_psact(dz08可用活动单类型的价策单)】的数据库操作Service
 * @createDate 2024-03-08 15:14:02
 */
public interface IMdmKmisPsactService extends IService<MdmKmisPsact> {
    /**
     * @Description 保存和更新KMIS价策活动单
     * @param data KMIS价策活动单
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-12 1:59
     */
    List<KmisPsactMessageDto> saveAndUpdatePsactData(List<KmisPriceActivityOrderVo> data, String transId);

    /**
     * @Description 根据家乐氏可关联的价策活动单按数据
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.diff.api.domain.MdmKmisPs>
     * @Author xinpu
     * @Date 2024-03-12 1:58
     */
    List<MdmKmisPs> searchYjsoRppiData(SpreadPsFilterVo filter);
}
