package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.domain.SapInvoiceStatusResponseDetail;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: TaxBillingInfoVo
 * @Description: 金税开票信息VO
 * @Author: yangmingrui
 * @CreateAt: 2024-11-05 10:16
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-05 10:16
 * @Comments: 金税开票信息VO
 * @version: V1.0
 */
@Data
public class TaxBillingInfoVo extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private AcrcFormBatchHead batchHead;

    private List<SapInvoiceStatusResponseDetail> statusList;
}
