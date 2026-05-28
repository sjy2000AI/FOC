package com.ruoyi.system.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class IamUserAttribute {
    //姓名
    private String realName;
    //员工号
    private String employeeNum;
    //邮箱
    private String email;
    //手机号
    private String phone;
    //ad账号
    private String adAccount;
    //用户类型
    private String userType;
    //过期时间
    private String expirationTime;
    //企业微信
    private String weCom;
    //职级
    private String level;
    //兼职部门id
    private String partTimeJobDepNum;
    //部门id(OA)
    private String oaDepNum;
    //人员身份
    private String identity;
    //公司代码
    private String companyCode;
    //性别
    private String sex;

}
