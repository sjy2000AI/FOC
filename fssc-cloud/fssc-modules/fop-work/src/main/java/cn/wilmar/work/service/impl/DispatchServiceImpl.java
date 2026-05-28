package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.vo.DispatchVo;
import cn.wilmar.work.mapper.DispatchMapper;
import cn.wilmar.work.service.DispatchService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;

@Service
public class DispatchServiceImpl implements DispatchService {

    @Autowired
    private DispatchMapper DispatchMapper;


    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    @Override
    public List<LinkedHashMap<String,Object>> getDispatch(DispatchVo dispatchVo) {
        String userCode = dispatchVo.getUserCode();
        String companyCode = dispatchVo.getCompanyCode();
        String peocessTypeDesc = dispatchVo.getPeocessTypeDesc();
        String documentTypeDesc = dispatchVo.getDocumentTypeDesc();
        String costTypeDesc = dispatchVo.getCostTypeDesc();
        String businessTypeDesc = dispatchVo.getBusinessTypeDesc();
        String documentNumber = dispatchVo.getDocumentNumber();
        if (ObjectUtils.isEmpty(userCode)) {
            dispatchVo.setUserCode("");
        }
        if (ObjectUtils.isEmpty(companyCode)) {
            dispatchVo.setCompanyCode("");
        }
        if (ObjectUtils.isEmpty(peocessTypeDesc)) {
            dispatchVo.setPeocessTypeDesc("");
        }
        if (ObjectUtils.isEmpty(documentTypeDesc)) {
            dispatchVo.setDocumentTypeDesc("");
        }
        if (ObjectUtils.isEmpty(costTypeDesc)) {
            dispatchVo.setCostTypeDesc("");
        }
        if (ObjectUtils.isEmpty(documentNumber)) {
            dispatchVo.setDocumentNumber("");
        }
        if (ObjectUtils.isEmpty(documentNumber)) {
            dispatchVo.setDocumentNumber("");
        }
        if (ObjectUtils.isEmpty(businessTypeDesc)) {
            dispatchVo.setBusinessTypeDesc("");
        }
        List<LinkedHashMap<String,Object>> datas = DispatchMapper.getDispatch(dispatchVo,fopSystemSchema);
        return datas;
    }
}
