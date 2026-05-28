package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.MessageConstant;
import cn.wilmar.acrc.constant.TallyConstant;
import cn.wilmar.acrc.domain.DiffFormTally;
import cn.wilmar.acrc.domain.vo.TallyVo;
import cn.wilmar.acrc.mapper.DiffFormTallyMapper;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormTallyService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.List;
import java.util.Map;

/**
 * @Description: 针对表【diff_form_tally(未理货跟进表)】的数据库操作Service实现
 * @Author: xinpu
 * @Date: 2024-01-02 17:25
 * @Version: v1.0
 **/
@Service
public class DiffFormTallyServiceImpl extends ServiceImpl<DiffFormTallyMapper, DiffFormTally>
        implements IDiffFormTallyService {
    private final ICommCcpHeadService headService;
    private final IAcrcFormItemProcessService itemProcessService;
    private final IAcrcMdmService acrcMdmService;
    private final IProcessService processService;
    // 系统发票主数据远程服务
    private final RemoteMdmSapInvoiceService remoteMdmSapInvoiceService;

    @Autowired
    public DiffFormTallyServiceImpl(ICommCcpHeadService headService,
                                    IAcrcFormItemProcessService itemProcessService,
                                    IAcrcMdmService acrcMdmService,
                                    IProcessService processService,
                                    RemoteMdmSapInvoiceService remoteMdmSapInvoiceService) {
        this.headService = headService;
        this.itemProcessService = itemProcessService;
        this.remoteMdmSapInvoiceService = remoteMdmSapInvoiceService;
        this.processService = processService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createForm(TallyVo data) throws Exception {
        try {
            CommCcpHead head = data.getHead();
            // 赋值流程类型和业务类型
            head.setProcType(TallyConstant.PROC_TYPE);
            head.setProcTypeTxt(TallyConstant.PROC_TYPE_TXT);
            head.setBusinessType(TallyConstant.BUSINESS_TYPE);
            head.setBusinessTypeTxt(TallyConstant.BUSINESS_TYPE_TXT);

            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            final String businessId = processService.generateBusinessId(head);
            // 赋值业务单号
            List<AcrcFormItemProcess> itemProcesslist = data.getItemProcesslist();
            List<DiffFormTally> items = data.getItems();
            itemProcesslist.forEach(item -> {
                item.setBusinessId(businessId);
                item.setProcType(head.getProcType());
            });
            items.forEach(item -> {
                item.setBusinessId(businessId);
                item.setTallyStatus(TallyConstant.TALLY_STATUS_NO_ZDF);
            });
            // 执行入库，失败后抛出服务异常
            if (headService.completeAndSaveHead(head)
                    && itemProcessService.saveBatch(itemProcesslist)
                    && super.saveBatch(data.getItems())) {
                // 发起流程
                return processService.startProc(head);
            } else {
                // 标记事务为回滚
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        } catch (Exception e) {
            // 标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw e;
        }
    }

    @Override
    public boolean saveAndUpdateItem(List<DiffFormTally> tallyList) {
        return baseMapper.saveAndUpdateItem(tallyList) >= 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delDataByBusinessId(String businessId) {
        return headService.remove(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId))
                && itemProcessService.remove(new LambdaQueryWrapper<AcrcFormItemProcess>().eq(AcrcFormItemProcess::getBusinessId, businessId))
                && super.remove(new LambdaQueryWrapper<DiffFormTally>().eq(DiffFormTally::getBusinessId, businessId));
    }

    @Override
    public boolean updateTallyMark(List<DiffFormTally> data) {
        // 获取处理人
        SysUser currentUser = acrcMdmService.queryCurrentUser();
        // 基本更新，不需要加事务
        // in表达式超出1000限制 将查询list拆分后用or连接
        String businessId = data.getFirst().getBusinessId();
        // 获取更新数据ID清单
        List<Long> idList = data.stream().map(DiffFormTally::getId).toList();
        // 理货标识赋值：已推送
        LambdaUpdateWrapper<DiffFormTally> qw = new LambdaUpdateWrapper<>();
        qw.set(DiffFormTally::getTallyMark, TallyConstant.TALLY_MARK_YES)
                .set(DiffFormTally::getTallyEmpld, currentUser.getUserHrId())
                .set(DiffFormTally::getTallyEmpname, currentUser.getUserFullName())
                .set(DiffFormTally::getTallyTime, DateUtil.date());
        qw.eq(DiffFormTally::getBusinessId, businessId);
        qw.and(wrapper -> ListUtil.partition(idList, 1000)
                .forEach(sublist -> wrapper.or().in(DiffFormTally::getId, sublist)));
        return super.update(qw);
    }

    @Override
    @Slave
    public List<DiffFormTally> searchDataByBusinessId(String businessId, String dataType, Map<String, MultiVauleFilterVo> filters) {
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormTally> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormTally.class);
        qw.eq(DiffFormTally::getBusinessId, businessId)
                .eq(DiffFormTally::getTallyStatus, dataType);
        List<DiffFormTally> resultList = baseMapper.selectList(qw);
        // 处理：验收数量是否只读
        handleTallyStatusDisabled(resultList);
        return resultList;
    }

    @Override
    @Slave
    public int searchNotTallyData(String businessId) {
        LambdaQueryWrapper<DiffFormTally> qw = new LambdaQueryWrapper<DiffFormTally>()
                .eq(DiffFormTally::getBusinessId, businessId)
                .eq(DiffFormTally::getBatchFlag, TallyConstant.BATCH_FLAG_YES)
                .and(o -> o.ne(DiffFormTally::getTallyStatus, TallyConstant.TALLY_STATUS_YES_ZDF)
                        .or().isNull(DiffFormTally::getTallyStatus));
        return baseMapper.selectList(qw).size();
    }

    @Override
    public R synchronizeTallyStatus(String businessId) {
        // 查询未理货数据
        List<DiffFormTally> handleData = list(new LambdaQueryWrapper<DiffFormTally>()
                .eq(DiffFormTally::getBusinessId, businessId)
                .ne(DiffFormTally::getTallyStatus, TallyConstant.TALLY_STATUS_YES_ZDF));
        if (CollUtil.isNotEmpty(handleData)) {
            List<String> bolNoList = handleData.stream().map(DiffFormTally::getBolNo).distinct().toList();
            R<List<MdmSapInvoiceHead>> invoiceStatusR = remoteMdmSapInvoiceService.getSapInvoiceStatusByBolNo(bolNoList, ServiceNameConstants.ACRC_SERVICE);
            List<MdmSapInvoiceHead> invoiceStatusData = invoiceStatusR.getData();
            if (invoiceStatusR.getCode() == 200 && CollUtil.isNotEmpty(invoiceStatusData)) {
                // 更新理货状态，有系统发票的，理货状态为：已zdf，否则为：未zdf
                List<String> invoiceBolNoList = MatchUtil.getInvoiceBolNoList(invoiceStatusData);
                for (DiffFormTally tallyEntry : handleData) {
                    tallyEntry.setTallyStatus(invoiceBolNoList.contains(tallyEntry.getBolNo()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF);
                }
            } else {
                // 理货状态未理货
                handleData.forEach(tallyEntry -> tallyEntry.setTallyStatus(TallyConstant.TALLY_STATUS_NO_ZDF));
            }
            // 执行更新
            super.updateBatchById(handleData);
        }
        return R.ok(null, MessageUtil.getMessage(MessageConstant.TALLY_SYNC_TALLY_STATUS_SUCCESS));
    }

    // 私有方法

    /**
     * @Description 验收数量是否只读
     * @param data 未理货数据
     * @Author xinpu
     * @Date 2024-03-02 10:02
     */
    private void handleTallyStatusDisabled(List<DiffFormTally> data) {
        // 理货状态：非ZDF的或理货标识为已推送时，只读
        data.forEach(tallyBean ->
                tallyBean.setDisabledQuantity(
                        !ObjectUtil.equals(TallyConstant.TALLY_STATUS_NO_ZDF, tallyBean.getTallyStatus())
                                || tallyBean.getTallyMark() == TallyConstant.TALLY_MARK_YES));
    }
}