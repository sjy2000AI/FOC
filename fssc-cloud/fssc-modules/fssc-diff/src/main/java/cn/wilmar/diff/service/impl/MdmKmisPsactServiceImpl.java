package cn.wilmar.diff.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.MdmKmisPsact;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import cn.wilmar.diff.constant.KmisConstant;
import cn.wilmar.diff.domain.dto.KmisPsactMessageDto;
import cn.wilmar.diff.domain.vo.KmisPriceActivityOrderVo;
import cn.wilmar.diff.mapper.MdmKmisPsactMapper;
import cn.wilmar.diff.service.IMdmKmisPsactService;
import cn.wilmar.diff.util.Ccp2Util;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author xinpu
 * @description 针对表【mdm_kmis_psact(dz08可用活动单类型的价策单)】的数据库操作Service实现
 * @createDate 2024-03-08 15:14:02
 */
@Service
public class MdmKmisPsactServiceImpl extends ServiceImpl<MdmKmisPsactMapper, MdmKmisPsact>
        implements IMdmKmisPsactService {
    private final MdmKmisPsactMapper psactMapper;

    @Autowired
    public MdmKmisPsactServiceImpl(MdmKmisPsactMapper psactMapper) {
        this.psactMapper = psactMapper;
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public List<KmisPsactMessageDto> saveAndUpdatePsactData(List<KmisPriceActivityOrderVo> data, String transId) {
        List<KmisPsactMessageDto> output = new ArrayList<>();
        // JSONUtil.toJsonStr() 方法默认不会包含值为 null 的属性，在此设置false
        // yyyy-MM-dd HH:mm:ss
        JSONConfig jsonConfig = new JSONConfig();
        jsonConfig.setDateFormat(DatePattern.NORM_DATETIME_PATTERN);
        jsonConfig.setIgnoreNullValue(false);
        // 数据转换
        List<MdmKmisPsact> mdmKmisPsactList = this.coventPsactData(data);
        if (CollUtil.isNotEmpty(mdmKmisPsactList) && psactMapper.saveOrUpdateBatch(mdmKmisPsactList) >= 0) {
            // 推送CCP2
            Ccp2Util.callCcp2Service(KmisConstant.DIFF_CCP2_URL_PSACT,
                    Ccp2Util.getBasicAuthHeader(),
                    JSONUtil.toJsonStr(data, jsonConfig));

            data.forEach(item -> {
                KmisPsactMessageDto tempMsgBean = new KmisPsactMessageDto();
                tempMsgBean.setBgActapplyId(item.getBgActapplyId());
                tempMsgBean.setDetailId(item.getDetailId());
                tempMsgBean.setStatus(1);
                tempMsgBean.setMessage(item.getBgActapplyId() + "," + item.getDetailId());
                output.add(tempMsgBean);
            });

        } else {
            data.forEach(item -> {
                KmisPsactMessageDto tempMsgBean = new KmisPsactMessageDto();
                tempMsgBean.setBgActapplyId(item.getBgActapplyId());
                tempMsgBean.setDetailId(item.getDetailId());
                tempMsgBean.setStatus(0);
                tempMsgBean.setMessage("CCP3接收失败：" + item.getBgActapplyId() + "," + item.getDetailId());
                output.add(tempMsgBean);
            });
        }
        return output;
    }

    @Override
    public List<MdmKmisPs> searchYjsoRppiData(SpreadPsFilterVo filter) {
        // 家乐氏查询价策活动单
        boolean bKdgrp = StringUtils.isNotEmpty(filter.getKdgrp());
        List<String> mrtlList = filter.getMrtlList();
        List<Date> salesOrderDateList = filter.getSalesOrderDateList();
        LambdaQueryWrapper<MdmKmisPsact> qw = new LambdaQueryWrapper<MdmKmisPsact>()
                .eq(MdmKmisPsact::getVkorg, filter.getVkorg())
                .and(o -> {
                    o.or(bKdgrp, i -> i.eq(MdmKmisPsact::getKdgrp, filter.getKdgrp()));
                    o.or().eq(MdmKmisPsact::getCust, filter.getCust());
                })
                .and(CollUtil.isNotEmpty(mrtlList), o -> ListUtil.partition(mrtlList, 1000).forEach(sublist -> o.or().in(MdmKmisPsact::getMatnr, sublist)));
        if (CollUtil.isNotEmpty(salesOrderDateList)) {
            Date startDate;
            Date endDate;
            if (salesOrderDateList.size() == 1) {
                startDate = salesOrderDateList.getFirst();
                qw.le(MdmKmisPsact::getBeginDate, startDate);
                qw.ge(MdmKmisPsact::getEndDate, startDate);
            } else {
                // 对日期进行排序
                salesOrderDateList.sort(Date::compareTo);
                startDate = salesOrderDateList.getFirst();
                endDate = salesOrderDateList.getLast();
                qw.le(MdmKmisPsact::getBeginDate, startDate);
                qw.ge(MdmKmisPsact::getEndDate, endDate);
            }
        }
        return Optional.ofNullable(psactMapper.selectList(qw))
                .orElse(Collections.emptyList())
                .stream()
                .map(o -> {
                    MdmKmisPs ps = new MdmKmisPs();
                    // 赋值
                    ps.setAppNo(o.getActvApplyNo());
                    ps.setCust(o.getCust());
                    ps.setCustTxt(o.getCust());
                    ps.setMatnr(o.getMatnr());
                    ps.setMaktx(o.getMaktx());
                    ps.setStartDate(o.getBeginDate());
                    ps.setEndDate(o.getEndDate());
                    ps.setKaBasicBox(o.getOriginalPrice());
                    ps.setKaSpecialBox(o.getCurrentPrice());
                    // 限量：申请数量（箱） = 预估销量（盒）
                    ps.setPsLimit(o.getSalesBox());
                    return ps;
                }).toList();
    }

    /**
     * @Description 转换为入库数据
     * @param data 接口传输原始数据
     * @return java.util.List<cn.wilmar.diff.api.domain.MdmKmisPsact>
     * @Author xinpu
     * @Date 2024-03-12 13:24
     */
    private List<MdmKmisPsact> coventPsactData(List<KmisPriceActivityOrderVo> data) {
        List<MdmKmisPsact> output = new ArrayList<>();
        for (KmisPriceActivityOrderVo itemVo : data) {
            MdmKmisPsact psact = new MdmKmisPsact();
            // 活动单ID
            psact.setActvApplyId(itemVo.getBgActapplyId());
            // 活动单编号
            psact.setActvApplyNo(itemVo.getBgActapplyNo());
            // 明细ID
            psact.setBillId(itemVo.getDetailId());
            // 明细编号
            psact.setBillNo(itemVo.getDetailNo());
            // 销售组织
            psact.setVkorg(itemVo.getOrgCodeSap());
            // 零售商系统代码：所属系统
            psact.setKdgrp(itemVo.getSystemCode());
            // 所属系统名称
            psact.setKtext(itemVo.getSystemName());
            // 客户编码
            psact.setCust(itemVo.getCustSapCode());
            // 客户名称
            psact.setCustTxt(itemVo.getCustName());
            // 物料编码
            psact.setMatnr(itemVo.getProdCode());
            // 物料名称
            psact.setMaktx(itemVo.getProdName());
            // 活动开始日期
            psact.setBeginDate(itemVo.getBeginDate());
            // 活动结束日期
            psact.setEndDate(itemVo.getEndDate());
            // 原供价
            psact.setOriginalPrice(itemVo.getOprice());
            // 现供价
            psact.setCurrentPrice(itemVo.getNprice());
            // 预估销量（盒）
            psact.setSalesBox(itemVo.getSaleForecast());
            // 费用金额
            psact.setExpenseAmount(itemVo.getAmount());
            // 是否可用
            psact.setDisabled(itemVo.getDisabled());
            // 创建人
            psact.setCreateBy(itemVo.getCreateBy());
            // 修改人
            psact.setUpdateBy(itemVo.getUpdateBy());
            output.add(psact);
        }
        return output;
    }
}




