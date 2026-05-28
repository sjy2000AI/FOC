package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_confirmation_head(询证函表头信息)】的数据库操作Service
* @createDate 2025-04-09 13:14:14
*/
public interface IAcrcFormConfirmationHeadService extends IService<AcrcFormConfirmationHead> {

    /**
     * @MethodName: queryConfirmationReport
     * @Description: 查询询证跟进报表
     * @Author: yangmingrui
     * @Date: 2025-4-23 13:06:36
     * @param: confirmationReportVO
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ConfirmationReportDTO>
     */
    List<ConfirmationReportDTO> queryConfirmationReport(ConfirmationReportVO confirmationReportVO);

}
