package com.wilmar.common.esign.service;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.utils.SysConfigCacheUtil;
import com.wilmar.common.esign.constant.ESignConstant;
import com.wilmar.common.esign.domain.ESignResponse;
import com.wilmar.common.esign.domain.OrganizationResp;
import com.wilmar.common.esign.domain.ESignOrganizeInfo;
import com.wilmar.common.esign.enums.MuleServiceName;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @version 1.0
 * @description: ESign机构信息服务
 * @date 2025年4月12日 15:45
 */
@Slf4j
@Service
public class ESignOrganizeService {

    private final HttpMuleService httpMuleService;

    public ESignOrganizeService(HttpMuleService httpMuleService) {
        this.httpMuleService = httpMuleService;
    }

    /**
     * 根据机构名称查询内部机构详情
     * @param licenseNumber 证件号码
     * @return 机构信息列表
     */
    public List<ESignOrganizeInfo> getInternalOrgsByCredit(String licenseNumber) {
        String url = SysConfigCacheUtil.getCacheObject(ESignConstant.ESIGN_INTERNAL_ORG_URL);
        try {
            return callMuleService(url, ESignConstant.LICENSE_TYPE_CREDIT, licenseNumber);
        } catch (Exception e) {
            log.error("查询内部机构详情失败", e);
            throw new ServiceException("查询内部机构详情失败");
        }
    }

    /**
     * 根据机构名称查询内部机构详情
     * @param licenseType 机构名称
     * @param licenseNumber 证件类型
     * @return 机构信息列表
     */
    public List<ESignOrganizeInfo> queryInternalOrgsByNo(String licenseType, String licenseNumber) {
        String url = SysConfigCacheUtil.getCacheObject(ESignConstant.ESIGN_INTERNAL_ORG_URL);
        try {
            return callMuleService(url, licenseType, licenseNumber);
        } catch (Exception e) {
            log.error("查询内部机构详情失败", e);
            throw new ServiceException("查询内部机构详情失败");
        }
    }


    /**
     * 根据机构名称查询外部机构详情
     * @param licenseType 机构名称
     * @param licenseNumber 证件类型
     * @return 机构信息列表
     */
    public List<ESignOrganizeInfo> queryExternalOrgsByNo(String licenseType, String licenseNumber) {
        String url = SysConfigCacheUtil.getCacheObject(ESignConstant.ESIGN_EXTERNAL_ORG_URL);
        try {
            return callMuleService(url, licenseType, licenseNumber);
        } catch (Exception e) {
            log.error("查询外部机构详情失败", e);
            throw new ServiceException("查询外部机构详情失败");
        }
    }

    private List<ESignOrganizeInfo> callMuleService(String url, String licenseType, String licenseNumber) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("pageIndex", 1);
        paramMap.put("pageSize", 30);
        if (StringUtils.isNotBlank(licenseType)) {
            paramMap.put("orgName", licenseType);
        }

        if (StringUtils.isNotBlank(licenseNumber)) {
            paramMap.put("idType", licenseNumber);
        }

        MuleServiceName queryByMgrListsSrv = MuleServiceName.QUERY_BY_MGR_LISTS;
        //请求header参数
        Map<String, String> headers = new HashMap<>();
        headers.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FSSC3);
        headers.put(MuleHeaderContants.TARGET_SYS_ID, SystemIdConstants.ESIGN);
        headers.put(MuleHeaderContants.SERVICE_NAME, queryByMgrListsSrv.getServiceName());
        headers.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        //发送请求
        String respEntity = httpMuleService.doGet(url, paramMap, headers, queryByMgrListsSrv.getServiceDesc()
                , InterfaceType.ESIGN_SERVICE);
        ESignResponse<OrganizationResp> esignResp  = JSONUtil.toBean(respEntity, new TypeReference<>() {}, true);
        if(esignResp.isSuccess()){
            return esignResp.getData().getOrganize();
        }

        return List.of();
    }

}
