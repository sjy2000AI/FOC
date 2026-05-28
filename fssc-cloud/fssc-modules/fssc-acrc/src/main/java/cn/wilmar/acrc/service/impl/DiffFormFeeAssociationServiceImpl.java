package cn.wilmar.acrc.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.DiffFormFeeAssociation;
import cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO;
import cn.wilmar.acrc.mapper.DiffFormFeeAssociationMapper;
import cn.wilmar.acrc.service.IDiffFormFeeAssociationService;
import cn.wilmar.acrc.service.IFssc2Service;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_fee_association(费用关联关系表)】的数据库操作Service实现
 * @createDate 2024-12-12 17:28:06
 */
@Service
public class DiffFormFeeAssociationServiceImpl extends ServiceImpl<DiffFormFeeAssociationMapper, DiffFormFeeAssociation>
        implements IDiffFormFeeAssociationService {

    private final IFssc2Service fssc2Service;

    @Autowired
    public DiffFormFeeAssociationServiceImpl(IFssc2Service fssc2Service){
        this.fssc2Service = fssc2Service;
    }

    @Override
    public List<DiffFormFeeAssociation> getAssociationData(String businessId, String vkorg, String bu, String cust) {
        //查询2.0关联返还信息
        Fssc2RelatedReturnDataDTO fssc2Data = fssc2Service.getRelatedReturnInfo(businessId, vkorg, bu, cust);
        List<DiffFormFeeAssociation> fssc2UnRelatedList = ObjectUtil.isNotEmpty(fssc2Data) ?
                TicketDiscountUtils.convertToCcp3ReturnList(fssc2Data.getUnrelatedList())
                : Collections.emptyList();
        List<DiffFormFeeAssociation> fssc2RelatedList = ObjectUtil.isNotEmpty(fssc2Data) ?
                TicketDiscountUtils.convertToCcp3ReturnList(fssc2Data.getRelatedList())
                : Collections.emptyList();
        //查询3.0关联返还信息
        return List.of();
    }

    @Override
    public List<DiffFormFeeAssociation> getFssc3AvailableAssocData(String businessId, String vkorg, String bu, String cust) {
        //获取3.0关联返还信息，需要查询已关联数据
        return List.of();
    }
}




