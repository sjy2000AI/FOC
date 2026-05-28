package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormBillMergeDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【diff_form_bill_merge_detail(票折合并数据明细表)】的数据库操作Service
* @createDate 2025-03-18 21:32:30
*/
public interface IDiffFormBillMergeDetailService extends IService<DiffFormBillMergeDetail> {

    /**
     * @MethodName: searchByBatchNoFromMaster
     * @Description: 根据对账批次号从主库查询数据
     * @Author: yangmingrui
     * @Date: 2025/4/9 14:50
     * @param: batchNo
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormBillMergeDetail>
     */
    List<DiffFormBillMergeDetail> searchByBatchNoFromMaster(String batchNo);

}
