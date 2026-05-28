package cn.wilmar.reimb.domain.vo;

import lombok.Data;

/**
 * 2.0附件相关信息
 * @author zhoum
 * @date: 2025年1月13日 16:20
 */
@Data
public class FileInfoVo {
    private String fileId;
    private String businessId;
    private String fileName;
    private String fileSize;
    private String fileType;
    private String path;
    private java.sql.Timestamp createAt;
    private String createBy;
    private String createByTxt;
    private String company;
    private String companyTxt;
    private String attrType;
    private String deleteFlag;
    private String deleteBy;
    private String deleteByTxt;
    private java.sql.Timestamp deleteAt;
    private String deleteIp;
    private String isFssc;
    private String openType;// 默认0-拼接SharePoint打开，1-直接打开
}
