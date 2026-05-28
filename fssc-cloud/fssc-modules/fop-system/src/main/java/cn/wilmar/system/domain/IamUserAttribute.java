package cn.wilmar.system.domain;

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
}
