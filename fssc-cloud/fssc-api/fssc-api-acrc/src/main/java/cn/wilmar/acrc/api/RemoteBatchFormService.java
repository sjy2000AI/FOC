package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.domain.AcrcBatchForm;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.factory.RemoteBatchFormFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api
 * @InterfaceName: RemoteAcrcBatchFormService
 * @Description: 对账批次数据外部服务类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-09 14:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-09 14:30
 * @Comments: 提供对账批次数据跨服务调用方法
 * @version: V1.0
 */
@FeignClient(contextId = "remoteBatchFormService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteBatchFormFallbackFactory.class)
public interface RemoteBatchFormService {

    /**
     * @MethodName: saveOrUpdateItemProc
     * @Description: 保存行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:00
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @PostMapping("/acrcBatchForm/itemProcess")
    R saveItemProc(
            @RequestBody List<AcrcFormItemProcess> list, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: deleteItemProcess
     * @Description: 删除行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:05
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @DeleteMapping("/acrcBatchForm/itemProcess")
    R deleteItemProcess(
            @RequestBody List<AcrcFormItemProcess> list, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: saveOrUpdateItemProc
     * @Description: 保存或更新行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 14:00
     * @param: list
     * @return: com.ruoyi.common.core.domain.R
     */
    @PutMapping("/acrcBatchForm/itemProcess")
    R saveOrUpdateItemProc(
            @RequestBody List<AcrcFormItemProcess> list, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getItemProcess
     * @Description: 查询行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 13:26
     * @param: acrcFormItemProcess
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.acrc.domain.AcrcFormItemProcess>>
     */
    @GetMapping("/acrcBatchForm/itemProcess")
    R<List<AcrcFormItemProcess>> getItemProcess(
            @RequestParam(value = "batchNo", required = false) String batchNo,
            @RequestParam(value = "businessId", required = false) String businessId,
            @RequestParam(value = "procType", required = false) String procType,
            @RequestParam(value = "itemId", required = false) Long itemId,
            @RequestParam(value = "dataCatg", required = false) String dataCatg,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 更新或保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:45
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @PostMapping("/acrcBatchForm/batchForm")
    R saveBatchForm(
            @RequestBody AcrcBatchForm acrcBatchForm, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: deleteBatchForm
     * @Description: 删除对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:47
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @DeleteMapping("/acrcBatchForm/batchForm")
    R deleteBatchForm(
            @RequestBody AcrcBatchForm acrcBatchForm, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: deleteFormByBatchNo
     * @Description: 根据对账批次号删除整个批次
     * @Author: yangmingrui
     * @Date: 2024/1/9 16:40
     * @param: batchNo
     * @return: com.ruoyi.common.core.domain.R
     */
    @DeleteMapping("/acrcBatchForm/batchFormAll/{batchNo}")
    R deleteFormByBatchNo(
            @PathVariable("batchNo") String batchNo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: saveOrUpdateBatchForm
     * @Description: 更新或保存对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:45
     * @param: acrcBatchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @PutMapping("/acrcBatchForm/batchForm")
    R saveOrUpdateBatchForm(
            @RequestBody AcrcBatchForm acrcBatchForm, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: queryBatchForm
     * @Description: 查询对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:53
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.AcrcBatchForm>
     */
    @GetMapping("/acrcBatchForm/batchForm/{batchNo}/{sourceType}")
    R<AcrcBatchForm> queryBatchForm(
            @PathVariable("batchNo") String batchNo,
            @PathVariable("sourceType") String sourceType,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: queryBatchForm
     * @Description: 查询对账批次信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:53
     * @param: batchNo 对账批次号
     * @return: com.ruoyi.common.core.domain.R<cn.wilmar.acrc.domain.AcrcBatchForm>
     */
    @GetMapping("/acrcBatchForm/batchForm/{batchNo}")
    R<AcrcBatchForm> queryBatchForm(
            @PathVariable("batchNo") String batchNo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: matchDataByBatchNo
     * @Description: 对特定对账批次匹配数据
     * @Author: yangmingrui
     * @Date: 2024-3-6 20:37:03
     * @param: batchForm
     * @return: com.ruoyi.common.core.domain.R
     */
    @PutMapping("/acrcBatchForm/matchBatch")
    R matchDataByBatchNo(@RequestBody AcrcBatchForm batchForm,
                                @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
