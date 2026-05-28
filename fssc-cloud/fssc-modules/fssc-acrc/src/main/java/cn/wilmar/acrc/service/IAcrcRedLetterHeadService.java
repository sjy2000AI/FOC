package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcRedLetterHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.redinvoice.AcrcRedLetterFilterDto;
import cn.wilmar.invoice.dto.RedConfirmOrderInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IAcrcRedLetterHeadService extends IService<AcrcRedLetterHead> {
    /**
     * 接收红字信息
     *
     * @param info 红字信息
     * @return Boolean
     */
    Boolean receiveRedLetterInfo(RedConfirmOrderInfo info);

    /**
     * 查询红字确认单信息
     *
     * @param filter 查询条件
     * @return List<AcrcRedLetterHead>
     */
    List<AcrcRedLetterHead> searchByFilter(AcrcRedLetterFilterDto filter);
}
