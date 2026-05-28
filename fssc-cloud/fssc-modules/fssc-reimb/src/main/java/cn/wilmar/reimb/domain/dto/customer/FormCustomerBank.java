package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户银行信息
 * @date 2025/4/27 15:07
 */
@Data
@ApiModel(value = "客户银行信息")
public class FormCustomerBank {
    private Long id;
    private String businessId;
    private String processId;
    private String zzxz;
    private String zzxzms;
    private String bankId;
    private String bpHeader;
    private String accname;
    private String bankl;
    private String banka;
    private String bankn;
    private String banks;
    private String landx;
    private String bkext;
    private String bkont;
    private String bkref;
    private String iban;
    private String koinh;
    private java.sql.Date moveDat;
    private java.sql.Date valFrom;
    private java.sql.Date valTo;
    private String xezer;
    private String zzbkbztp;
    private String zzfkyhbs;
    private String zzkpyhbs;
    private String zzskyhbs;
    private String zzbkbztpTxt;
    private String bankCity;
    private String brnch;
    private String delFlag;
}
