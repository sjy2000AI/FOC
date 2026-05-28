package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.domain.MdmSapBuslineProdgrp;
import cn.wilmar.mdm.mapper.MdmSapBuslineProdgrpMapper;
import cn.wilmar.mdm.service.IMdmSapBuslineProdgrpService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_busline_prodgrp(业务线和产品组关联关系)】的数据库操作Service实现
 * @createDate 2024-05-10 11:43:21
 */
@Service
public class MdmSapBuslineProdgrpServiceImpl extends ServiceImpl<MdmSapBuslineProdgrpMapper, MdmSapBuslineProdgrp>
        implements IMdmSapBuslineProdgrpService {

    private final MdmSapBuslineProdgrpMapper mapper;

    @Autowired
    public MdmSapBuslineProdgrpServiceImpl(MdmSapBuslineProdgrpMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public int saveOrUpdate(List<MdmSapBuslineProdgrp> list) {
        return mapper.saveOrUpdate(list);
    }
}




