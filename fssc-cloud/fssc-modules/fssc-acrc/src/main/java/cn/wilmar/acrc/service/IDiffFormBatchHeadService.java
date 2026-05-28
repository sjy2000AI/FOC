package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 业务对账表头【diff_form_batch_head】的数据库操作Service
 * @Author: xinpu
 * @Date: 2024-01-16 17:35
 * @Version: v1.0
 **/
public interface IDiffFormBatchHeadService extends IService<DiffFormBatchHead> {
    /**
     * @Description 根据业务单号查询业务对账表头数据
     * @param businessId 业务单号
     * @return cn.wilmar.diff.api.domain.DiffFormBatchHead
     * @Author xinpu
     * @Date 2024-01-31 16:40
     */
    DiffFormBatchHead searchBatchHead(String businessId);

    /**
     * @Description 根据业务单号从主库查询业务对账表头数据
     * @param businessId 业务单号
     * @return cn.wilmar.diff.api.domain.DiffFormBatchHead
     * @Author xinpu
     * @Date 2024-01-31 16:40
     */
    DiffFormBatchHead searchBatchHeadFromMaster(String businessId);
}
