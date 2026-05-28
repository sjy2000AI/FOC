package cn.wilmar.acrc.domain.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 查询活动单列表参数
 *
 * @author zhouming
 * @date 2024年12月11日 13:36
 */
@Data
@Builder
public class ActCbpaInfoFilterVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    //域账号
    private String adAccount;
    //员工号
    private String emplId;
    // 销售组织
    private String vkorg;
    //客户系统
    private String kdgrp;
    //MDG标准系统代码
    private String standardSystem;
    //流程类型
    private List<String> procTypeList;

}
