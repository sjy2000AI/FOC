package com.ruoyi.file.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.file.config.Fssc2Properties;
import com.ruoyi.file.service.IFssc2Service;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.file.service.impl
 * @ClassName: Fssc2ServiceImpl
 * @Description: 2.0相关服务具体实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-29 9:46
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-29 9:46
 * @Comments: 2.0相关服务具体实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class Fssc2ServiceImpl implements IFssc2Service {

    private final Fssc2Properties fssc2Properties;

    private final HttpMuleService httpMuleService;

    @Autowired
    public Fssc2ServiceImpl(Fssc2Properties fssc2Properties,
                            HttpMuleService httpMuleService) {
        this.fssc2Properties = fssc2Properties;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public String queryFssc2SharePointUrl(String businessId, String fromUrl) {
        //接口地址
        String url = fssc2Properties.getConfigApi().getSharePointUrl();
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", getAuthorization());
        try {
            //参数
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessId", businessId);
            paramMap.put("fromURL", fromUrl);
            String respEntity = httpMuleService.doGet(url, paramMap, header, "查询2.0 sharepoint地址", InterfaceType.FSSC2_SERVICE);
            //返回
            JSONObject jsonObject = JSONUtil.parseObj(respEntity);
            if (jsonObject.containsKey("imageUrl")) {
                return jsonObject.getStr("imageUrl");
            }
        } catch (Exception e) {
            log.error("查询2.0 sharepoint地址异常，", e);
        }

        return StringUtils.EMPTY;
    }

    private String getAuthorization() {
        //Basic认证
        String username = fssc2Properties.getBasicAuth().getUsername();
        String password = fssc2Properties.getBasicAuth().getPassword();
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.US_ASCII));
        return "Basic " + new String(encodedAuth);
    }
}
