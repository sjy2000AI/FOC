package com.wilmar.common.esign.domain;

import lombok.Data;

/**
 * e签宝返回的组织信息
 * @author zhouming
 * @date: 2025年4月19日 17:19
 */
@Data
public class ESignOrganizeInfo {
    //经办人id
    private String agentId;
    //经办人名称
    private String agentName;
    //创建时间
    private String createTime;
    //机构id
    private String id;
    //机构名称
    private String name;
    //修改时间
    private String modifyTime;
    //唯一标识
    private String uniqueId;
}
