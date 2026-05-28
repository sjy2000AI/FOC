package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteBatchFormService;
import cn.wilmar.acrc.api.domain.AcrcBatchForm;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.factory
 * @ClassName: RemoteAcrcBatchFormFallbackFactory
 * @Description: 对账批次数据外部服务服务降级类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-09 14:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-09 14:31
 * @Comments: 提供对账批次数据跨服务调用降级处理方法
 * @version: V1.0
 */
@Component
public class RemoteBatchFormFallbackFactory implements FallbackFactory<RemoteBatchFormService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteBatchFormFallbackFactory.class);

    @Override
    public RemoteBatchFormService create(Throwable throwable) {
        log.error("对账批次数据服务调用失败:{}", throwable.getMessage());
        return new RemoteBatchFormService() {
            @Override
            public R saveBatchForm(AcrcBatchForm acrcBatchForm, String source) {
                return R.fail("保存对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R deleteBatchForm(AcrcBatchForm acrcBatchForm, String source) {
                return R.fail("删除对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R deleteFormByBatchNo(String batchNo, String source) {
                return R.fail("根据对账批次号删除对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R saveOrUpdateBatchForm(AcrcBatchForm acrcBatchForm, String source) {
                return R.fail("更新对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R<AcrcBatchForm> queryBatchForm(String batchNo, String sourceType, String source) {
                return R.fail("查询对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R<AcrcBatchForm> queryBatchForm(String batchNo, String source) {
                return R.fail("查询对账批次信息失败:" + throwable.getMessage());
            }

            @Override
            public R matchDataByBatchNo(AcrcBatchForm batchForm, String source) {
                return R.fail("对特定对账批次匹配数据失败:" + throwable.getMessage());
            }

            @Override
            public R saveOrUpdateItemProc(List<AcrcFormItemProcess> list, String source) {
                return R.fail("更新行项目子流程信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<AcrcFormItemProcess>> getItemProcess(
                    String batchNo, String businessId, String procType, Long itemId, String dataCatg, String source) {
                return R.fail("查询行项目子流程信息失败:" + throwable.getMessage());
            }

            @Override
            public R deleteItemProcess(List<AcrcFormItemProcess> list, String source) {
                return R.fail("删除行项目子流程信息失败:" + throwable.getMessage());
            }

            @Override
            public R saveItemProc(List<AcrcFormItemProcess> list, String source) {
                return R.fail("保存行项目子流程信息失败:" + throwable.getMessage());
            }
        };
    }
}
