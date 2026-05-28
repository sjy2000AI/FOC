package cn.wilmar.work.domain.vo;

import lombok.Data;

@Data
public class TypePost {
    //主岗
    private Long zhuId;
    private String zhuName;
    private String zhuPostion;
    private String zhuMaturity;
    //跨岗
    private Long kuaId;
    private String kuaName;
    private String kuaPostion;
    private String kuaMaturity;
    //兼岗
    private Long jianId;
    private String jianName;
    private String jianPostion;
    private String jianMaturity;
}
