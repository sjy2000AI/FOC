package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_confirmation_head(询证函表头信息)】的数据库操作Mapper
* @createDate 2025-04-09 13:14:14
* @Entity cn.wilmar.acrc.domain.AcrcFormConfirmationHead
*/
public interface AcrcFormConfirmationHeadMapper extends BaseMapper<AcrcFormConfirmationHead> {

    /**
     * @MethodName: queryConfirmationReport
     * @Description: 查询询证跟进报表
     * @Author: yangmingrui
     * @Date: 2025/4/23 10:38
     * @param: confirmationReportVO
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ConfirmationReportDTO>
     */
    List<ConfirmationReportDTO> queryConfirmationReport(
            @Param("confirmationReportVO") ConfirmationReportVO confirmationReportVO);

}




