package com.ruoyi.system.domain;

import lombok.Data;

@Data
public class IamSyncData {
    private String syncType;
    private String dataType;
    private String timestamp;
    private String salt;
    private String sign;
    private String transactionId;
    private String syncData;
    private String syncId;

}
