package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.SapSoInvoiceConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.rfc.SoInputDto;
import cn.wilmar.acrc.domain.rfc.YhInvoiceInputDto;
import cn.wilmar.acrc.domain.rfc.YhInvoiceVbelnDto;
import cn.wilmar.acrc.mapper.DiffFormLoanMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.YhsoUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_loan(借贷项抬头/明细信息;dz08,dz09借贷项抬头/明细信息)】的数据库操作Service实现
 * @createDate 2024-03-07 10:55:29
 */
@Service
public class DiffFormLoanServiceImpl extends ServiceImpl<DiffFormLoanMapper, DiffFormLoan>
        implements IDiffFormLoanService {
    // 对账公共表头服务
    private final ICommCcpHeadService commCcpHeadService;
    // 业务对账表头
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    // 外部接口服务
    private final IExternalInterfaceService externalInterfaceService;
    // 主数据封装服务
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public DiffFormLoanServiceImpl(ICommCcpHeadService commCcpHeadService,
                                   IDiffFormBatchHeadService diffFormBatchHeadService,
                                   IExternalInterfaceService externalInterfaceService,
                                   IAcrcMdmService acrcMdmService) {
        this.commCcpHeadService = commCcpHeadService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.externalInterfaceService = externalInterfaceService;
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    public List<DiffFormLoan> searchSendYhsoData(String businessId) {
        // 推送借贷项接口改为了CCP2的接口，需要查询整单借贷项数据
        // .isNull(DiffFormLoan::getYhsoVbeln)
        return list(new LambdaQueryWrapper<DiffFormLoan>()
                .eq(DiffFormLoan::getBusinessId, businessId));
    }

    @Override
    public List<DiffFormLoan> searchSendYhInvoiceData(String businessId) {
        // 查询条件：业务单号，记凭证号不为空
        return list(new LambdaQueryWrapper<DiffFormLoan>()
                .select(DiffFormLoan::getYhsoVbeln)
                .eq(DiffFormLoan::getBusinessId, businessId)
                .isNotNull(DiffFormLoan::getYhsoVbeln)
                .isNull(DiffFormLoan::getVf01Invoice)
                .groupBy(DiffFormLoan::getYhsoVbeln));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R sentToSap(String businessId) {
        // 需要回写推送标识，不能加@Slave注解
        List<String> messages = new ArrayList<>();
        // 创建借贷项
        R yhsoR = createYhso(businessId);
        messages.add(yhsoR.getMsg());
        // 创建系统发票，获取推送发票的借贷项凭证号
        R yhInvoiceR = createYhInvoice(businessId);
        messages.add(yhInvoiceR.getMsg());
        if (Constants.SUCCESS == yhsoR.getCode() || Constants.SUCCESS == yhInvoiceR.getCode()) {
            return R.ok(null, messages.toString());
        } else {
            // 生成借贷项凭证号时，推送失败，开票凭证处理消息赋值:推送失败，SAP未接收到数据
            String msgTxt = "推送失败，SAP未接收到数据";
            this.update(new LambdaUpdateWrapper<DiffFormLoan>()
                    .set(DiffFormLoan::getVf01InvoiceMsg, msgTxt)
                    .eq(DiffFormLoan::getBusinessId, businessId));
            return R.fail(messages.toString());
        }

    }

    @Override
    public R createYhso(String businessId) {
        // 查询待推送借贷项凭证号的数据
        List<DiffFormLoan> loanData = searchSendYhsoData(businessId);
        if (CollUtil.isEmpty(loanData)) {
            return R.fail(MessageFormat.format("单据：{0}没有找到借贷项数据，不能创建借贷项！", businessId));
        } else {
            // 判断是否都生成了借贷项凭证，如果都生成了，不需要再次推送sap
            if (loanData.stream().anyMatch(item -> item.getYhsoVbeln() == null)) {
                // 查询业务表头
                CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
                // 取业务员HR员工编码
                String salesManHrId = null;
                DiffFormBatchHead diffFormBatchHead = diffFormBatchHeadService.searchBatchHeadFromMaster(businessId);
                if (diffFormBatchHead != null) {
                    String saleEmployees = diffFormBatchHead.getSaleEmployees();
                    if (StringUtils.isNotEmpty(saleEmployees)) {
                        // 根据业务员域账号查询HR员工编码
                        SysUser sysUser = acrcMdmService.querySysUser(saleEmployees);
                        if (sysUser != null) {
                            salesManHrId = sysUser.getUserHrId();
                        }
                    }
                }
                if (StringUtils.isEmpty(salesManHrId)) {
                    salesManHrId = head.getCreateBy();
                }
                // 转换借贷项数据
                SoInputDto soInput = YhsoUtil.coverLoanData(head, loanData, salesManHrId);
                // 调用mule接口推送数据
                R yhsoR = externalInterfaceService.createYhso(JSONUtil.toJsonStr(soInput));
                if (Constants.SUCCESS == yhsoR.getCode()) {
                    // 更新推送借贷项凭证标识
                    List<Long> idList = loanData.stream().map(DiffFormLoan::getId).toList();
                    List<List<Long>> partition = ListUtil.partition(idList, 1000);
                    LambdaUpdateWrapper<DiffFormLoan> updateWrapper = new LambdaUpdateWrapper<DiffFormLoan>()
                            .set(DiffFormLoan::getYhsoFlag, SapSoInvoiceConstant.SEND_TO_FLAG);
                    updateWrapper.and(o -> partition.forEach(sublist -> o.or().in(DiffFormLoan::getId, sublist)));
                    update(updateWrapper);
                    // 返回结果
                    return R.ok(null, "推送创建借贷项凭证号成功");
                }
                return R.fail("推送创建借贷项凭证号失败：" + yhsoR.getMsg());
            }
            return R.ok(null, "单据行项目都成功创建了借贷项，不需要再次推送借贷项");
        }
    }

    @Override
    public R createYhInvoice(String businessId) {
        // 查询借贷项凭证不为空且开票凭证为空的待发票数据，已做去重处理
        List<DiffFormLoan> loanData = searchSendYhInvoiceData(businessId);
        if (CollUtil.isEmpty(loanData)) {
            return R.ok(null, "无可做发票的借贷项凭证，不需推送vf01发票");
        }
        final String budat = LocalDate.now().format(DateTimeFormatter.ofPattern(DatePattern.PURE_DATE_PATTERN));
        List<YhInvoiceVbelnDto> invoiceData = loanData.stream()
                .map(diffFormLoan -> {
                    YhInvoiceVbelnDto yhInvoiceVbeln = new YhInvoiceVbelnDto();
                    yhInvoiceVbeln.setCcpid(businessId); // 业务单号
                    yhInvoiceVbeln.setProcType(SpreadConstant.PROC_TYPE); // 流程类型编码
                    yhInvoiceVbeln.setVbeln(diffFormLoan.getYhsoVbeln()); // 借贷项凭证号
                    yhInvoiceVbeln.setBudat(budat); // 开票日期
                    return yhInvoiceVbeln;
                }).toList();
        YhInvoiceInputDto input = new YhInvoiceInputDto();
        // 必须大写
        input.setTcode(SapSoInvoiceConstant.CREATE_SYS_INVOICE_TCODE_VF01);
        input.setItVbeln(invoiceData);
        // 调用mule接口推送数据
        R vf01R = externalInterfaceService.createYhInvoice(JSONUtil.toJsonStr(input));
        List<String> yhsoVbelnList = loanData.stream().map(DiffFormLoan::getYhsoVbeln).toList();
        List<List<String>> partition = ListUtil.partition(yhsoVbelnList, 1000);
        if (Constants.SUCCESS == vf01R.getCode()) {
            // 标记已推送
            update(new LambdaUpdateWrapper<DiffFormLoan>()
                    .set(DiffFormLoan::getYhinvoiceFlag, SapSoInvoiceConstant.SEND_TO_FLAG)
                    .eq(DiffFormLoan::getBusinessId, businessId)
                    .and(o -> partition.forEach(sublist -> o.or().in(DiffFormLoan::getYhsoVbeln, sublist))));
            return R.ok(null, "推送创建VF01发票成功");
        } else {
            // 生成系统发票号时，推送失败，开票凭证处理消息赋值:推送失败，SAP未接收到数据
            String msgTxt = "借贷项订单生成失败";
            update(new LambdaUpdateWrapper<DiffFormLoan>()
                    .set(DiffFormLoan::getVf01InvoiceMsg, msgTxt)
                    .eq(DiffFormLoan::getBusinessId, businessId)
                    .and(o -> partition.forEach(sublist -> o.or().in(DiffFormLoan::getYhsoVbeln, sublist))));
            return R.fail("推送创建VF01发票失败：" + vf01R.getMsg());
        }
    }
}