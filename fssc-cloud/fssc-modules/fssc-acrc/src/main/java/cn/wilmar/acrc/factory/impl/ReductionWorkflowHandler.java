package cn.wilmar.acrc.factory.impl;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.enums.StacBillFeeHandMethodEnum;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.mapper.StacFormBillFeeItemMapper;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormReductionDetailService;
import cn.wilmar.acrc.service.IStacFormBillFeeItemService;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author xinpu
 */
@Slf4j
public class ReductionWorkflowHandler implements AcrcWorkflowOperator {
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean workflowComplete(String businessId) {
        log.info("流程审批完成的后续处理，业务单号：{}", businessId);
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }
        ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        if (head == null) {
            return false;
        }
        if (StringUtils.equals(AcrcProcTypeEnum.AR07.getProcType(), head.getProcType())) {
            String parentBusinessId = head.getParentBusinessId();
            if (StringUtils.isNotEmpty(parentBusinessId)
                    && parentBusinessId.contains(AcrcProcTypeEnum.AR11.getProcType())) {
                log.info("扣费流程审批完成后，处理方式和原因分类，扣费流程业务单号：{}", businessId);
                IStacFormBillFeeItemService stacFormBillFeeItemService = SpringUtils.getBean(IStacFormBillFeeItemService.class);
                StacFormBillFeeItemMapper mapper = (StacFormBillFeeItemMapper) stacFormBillFeeItemService.getBaseMapper();
                // 回写原因分类
                mapper.writeBackHandMethod(businessId, parentBusinessId);
                // 回写处理方式：根据扣费差异流程行项目与账扣费用行项目关系，取账扣费用数据，后根据账扣费用处理方式枚举类进行转换
                writeBackHandMethodByEnum(businessId, stacFormBillFeeItemService);
            }
        }

        return true;
    }

    private void writeBackHandMethodByEnum(String riBusinessId, IStacFormBillFeeItemService stacFormBillFeeItemService) {
        IDiffFormReductionDetailService reductionDetailService = SpringUtils.getBean(IDiffFormReductionDetailService.class);
        List<DiffFormReductionDetail> reductionDetails = reductionDetailService.getByBusinessId(riBusinessId);
        if (reductionDetails == null || reductionDetails.isEmpty()) {
            log.warn("扣费差异流程行项目为空，跳过处理方式回写，riBusinessId={}", riBusinessId);
            return;
        }
        // 构建 parentItemId → 转换后的账扣费用处理方式编码 映射
        Map<Long, String> itemIdToHandMethod = reductionDetails.stream()
                .filter(d -> d.getParentItemId() != null && StringUtils.isNotEmpty(d.getRefundType()))
                .collect(Collectors.toMap(
                        DiffFormReductionDetail::getParentItemId,
                        d -> {
                            StacBillFeeHandMethodEnum handMethodEnum = StacBillFeeHandMethodEnum.getByProcessCode(d.getRefundType());
                            return handMethodEnum != null ? handMethodEnum.getCode() : "";
                        },
                        (v1, v2) -> v2
                ));
        if (itemIdToHandMethod.isEmpty()) {
            return;
        }
        // 查询对应的账扣费用行项目并更新处理方式
        List<Long> itemIds = itemIdToHandMethod.keySet().stream().filter(Objects::nonNull).toList();
        List<StacFormBillFeeItem> feeItems = stacFormBillFeeItemService.listByIds(itemIds);
        for (StacFormBillFeeItem feeItem : feeItems) {
            String convertedHandMethod = itemIdToHandMethod.get(feeItem.getId());
            if (convertedHandMethod != null) {
                feeItem.setHandMethod(convertedHandMethod);
            }
        }
        stacFormBillFeeItemService.updateBatchById(feeItems);
    }
}