package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormConfirmationHead;
import cn.wilmar.acrc.service.IAcrcFormConfirmationHeadService;
import cn.wilmar.acrc.mapper.AcrcFormConfirmationHeadMapper;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_confirmation_head(询证函表头信息)】的数据库操作Service实现
* @createDate 2025-04-09 13:14:14
*/
@Service
public class AcrcFormConfirmationHeadServiceImpl extends ServiceImpl<AcrcFormConfirmationHeadMapper, AcrcFormConfirmationHead>
    implements IAcrcFormConfirmationHeadService {

    private final AcrcFormConfirmationHeadMapper confirmationHeadMapper;

    @Autowired
    public AcrcFormConfirmationHeadServiceImpl(AcrcFormConfirmationHeadMapper confirmationHeadMapper){
        this.confirmationHeadMapper = confirmationHeadMapper;
    }

    @Slave
    @Override
    public List<ConfirmationReportDTO> queryConfirmationReport(ConfirmationReportVO confirmationReportVO) {
        return confirmationHeadMapper.queryConfirmationReport(confirmationReportVO);
    }
}




