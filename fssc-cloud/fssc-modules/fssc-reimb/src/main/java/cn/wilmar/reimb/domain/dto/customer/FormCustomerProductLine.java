package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 产品线
 * @date 2025/4/27 16:18
 */
@Data
@ApiModel(value = "产品线")
public class FormCustomerProductLine implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String assgnmId;
    private String bpHeader;
    private String spart;
    private String vkorg;
    private String vtweg;
    private String zzspart;
    private String zzywx;
    private String zzspartf;
    private String vtextSpart;

    private String kunnr;
    private String name1;
    private String vtextVkorg;
    private String vtextVtweg;
    private String zywxms;
    //归属项目组编码
    private String itemGroup;
    //归属项目组
    private String itemGroupName;
    //管理品牌编码
    private String productMgtbrand;
    //管理品牌
    private String productMgtbrandName;
    //营业所编码
    private String businessPlace;
    //营业所
    private String businessPlaceName;
    //县级城市编码
    private String county;
    //县级城市
    private String countyName;
    //客户系统
    private String customerSystem;
    //客户订单冻结状态
    private String orderFreeze;
    //类型
    private String operateType;
    //类型描述
    private String operateTypeDes;
}
