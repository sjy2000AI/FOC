package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: SapInvoiceStatusResponseDetail
 * @Description: 更新开票状态接口返回结果类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-17 11:46
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-17 11:46
 * @Comments: 更新开票状态接口返回结果信息
 * @version: V1.0
 */
@Data
public class SapInvoiceStatusResponseDetail implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Alias("VKORG")
    private String vkorg;
    @Alias("ZNO")
    private String zno;
    @Alias("ZPOSNR")
    private String zposnr;
    @Alias("VBELNFP")
    private String vbelnfp;
    @Alias("POSNR")
    private String posnr;
    @Alias("VATNUM")
    private String vatNum;
    @Alias("BTYPE")
    private String btype;
    @Alias("ZNO1")
    private String zno1;
    @Alias("ZNO2")
    private String zno2;
    @Alias("ZIVDATE")
    private String zivDate;
    @Alias("SAPBTYPE")
    private String sapbtype;
    @Alias("BSTATUS")
    private String bStatus;
    @Alias("VATSTA")
    private String vatsta;
    @Alias("VATNETWR")
    private Double vatnetwr;
    @Alias("YMWSBP")
    private Double ymwsbp;
    @Alias("VATCO")
    private String vatco;
    @Alias("ZEVAT_SFHC")
    private String vatSfhc;
    @Alias("KUNAG")
    private String kunag;
    @Alias("NAME1")
    private String name1;
    @Alias("YLINE")
    private String yline;
    @Alias("ZBUKRS")
    private String zbukrs;
    /**
     * 结算单号
     */
    @Alias("DOC_NO")
    private String docNo;

}
