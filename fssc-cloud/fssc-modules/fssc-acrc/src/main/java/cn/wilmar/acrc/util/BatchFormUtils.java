package cn.wilmar.acrc.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.RemoteSysFormService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.mdm.api.RemoteMdmService;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.sse.config.SseClient;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.*;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.util
 * @ClassName: BatchFormUtils
 * @Description: 对账平台工具类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-04 15:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-04 15:53
 * @Comments: 提供对账平台各种共用方法
 * @version: V1.0
 */
@Slf4j
public class BatchFormUtils {

    public BatchFormUtils() {

    }

    /**
     * @MethodName: changeSettleToMktData
     * @Description: 将收退货结算单数据转换为卖场数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 17:12
     * @param: stList 收退货结算单数据
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> changeSettleToMktData(List<AcrcFormSettlementData> stList) {
        List<AcrcFormMarketData> mktList = new ArrayList<>();
        if (CollUtil.isNotEmpty(stList)) {
            stList.forEach(stBean -> {
                AcrcFormMarketData mktBean = copySettleToMktData(stBean, null, false);
                mktList.add(mktBean);
            });
        }
        return mktList;
    }

    /**
     * @MethodName: changeSettleToMktDeleData
     * @Description: 将收退货结算单数据转换为卖场删除数据
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:58
     * @param: stList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    public static List<AcrcFormMarketDataDele> changeSettleToMktDeleData(List<AcrcFormSettlementData> stList) {
        List<AcrcFormMarketDataDele> mktList = new ArrayList<>();
        if (CollUtil.isNotEmpty(stList)) {
            stList.forEach(stBean -> {
                AcrcFormMarketDataDele mktBean = copySettleToMktDeleData(stBean, null, false);
                mktList.add(mktBean);
            });
        }
        return mktList;
    }

    /**
     * @MethodName: changeDisctFeeToMktData
     * @Description: 将折让费用数据转换为卖场数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 20:54
     * @param: dfList 折让费用数据
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> changeDisctFeeToMktData(List<AcrcFormDiscountFee> dfList) {
        List<AcrcFormMarketData> mktList = new ArrayList<>();
        if (CollUtil.isNotEmpty(dfList)) {
            dfList.forEach(dfBean -> {
                AcrcFormMarketData mktBean = copyDisctFeeToMktData(dfBean, null, false);
                mktList.add(mktBean);
            });
        }
        return mktList;
    }

    /**
     * @MethodName: changeDisctFeeToMktDeleData
     * @Description: 将折让费用数据转换为卖场删除数据
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:59
     * @param: dfList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    public static List<AcrcFormMarketDataDele> changeDisctFeeToMktDeleData(List<AcrcFormDiscountFee> dfList) {
        List<AcrcFormMarketDataDele> mktList = new ArrayList<>();
        if (CollUtil.isNotEmpty(dfList)) {
            dfList.forEach(dfBean -> {
                AcrcFormMarketDataDele mktBean = copyDisctFeeToMktDeleData(dfBean, null, false);
                mktList.add(mktBean);
            });
        }
        return mktList;
    }

    /**
     * @MethodName: copySettleToMktData
     * @Description: 将结算单数据copy到卖场数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 22:19
     * @param: stBean 收退货结算数据
     * @param: mktBean 客户对账数据
     * @param: isWriteOff 是否冲销
     * @return: cn.wilmar.acrc.domain.AcrcFormMarketData
     */
    public static AcrcFormMarketData copySettleToMktData(AcrcFormSettlementData stBean, AcrcFormMarketData mktBean, boolean isWriteOff) {
        if (!isWriteOff) {
            //冲销的情况，更新数据，mktBean会直接传进来
            mktBean = new AcrcFormMarketData();
        }
        //获取转换系数用
        BigDecimal originAmtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
        BigDecimal originMinUnitNum = NumberUtil.nullToZero(mktBean.getMinUnitNum());
        //单据编号(结算单号)
        mktBean.setDocNo(stBean.getDjbh());
        mktBean.setAcctStatus(null);

        //结算单含税金额
        mktBean.setStmtAmt(stBean.getHsje());
        mktBean.setStmtTotalAmt(null);
        //单据类型（收退类型）
        mktBean.setVoucherType(stBean.getStlx());
        //单据类型描述
        mktBean.setVoucherTypeTxt(stBean.getStlx());
        //门店
        mktBean.setStore(stBean.getMdmc());
        //送达方
        mktBean.setSendTo(stBean.getSodf());
        mktBean.setSendToTxt(null);
        //收退货日期
        mktBean.setRrDate(stBean.getStrq());
        //采购订单号
        mktBean.setPoNo(stBean.getCgddh());
        //收货号
        mktBean.setMrNo(stBean.getShh());
        //商品编码
        mktBean.setGoods(stBean.getSpbm());
        //商品名称
        mktBean.setGoodsTxt(stBean.getSpms());
        //物料号
        mktBean.setMrtl(stBean.getWlh());
        //物料描述
        mktBean.setMrtlTxt(stBean.getWlms());
        //数量（卖场）
        mktBean.setAmount(stBean.getMcsl());
        //数量（计算箱数）
        mktBean.setAmtInbox(stBean.getJsxs());
        //单价（卖场）
        mktBean.setPrice(NumberUtil.toBigDecimal(StringUtils.isEmpty(stBean.getMcdj()) ? "0" : stBean.getMcdj()));
        //计算箱价
        mktBean.setPriceInbox(stBean.getJsxj());
        //税率
        mktBean.setTax(stBean.getSl());
        //折前金额（未税）
        mktBean.setPriceBefDiscExtax(stBean.getZqws());
        //折后金额（未税）
        mktBean.setPriceAftDiscExtax(stBean.getZhws());
        //折前金额（含税）
        mktBean.setPriceBefDisc(stBean.getZqhs());
        //折后金额（含税）
        mktBean.setPriceAftDisc(stBean.getZhhs());
        //扣点比率
        mktBean.setDeductPoint(stBean.getKd());
        mktBean.setSapDeductPoint(null);
        //费用名称
        mktBean.setExpenseName(null);
        //备注
        mktBean.setComments(stBean.getBz());
        //SAP客户编号
        mktBean.setSapCust(stBean.getSudf());
        //SAP销售订单
        mktBean.setSalesOrder(stBean.getSapSo());
        //SAP提单
        mktBean.setBolNo(stBean.getSapTo());
        //抓取账号
        mktBean.setFetchNo(stBean.getZqzh());
        //销售组织代码
        mktBean.setSalesOrg(stBean.getGsdm());
        mktBean.setAcctStatusTxt(null);
        //费用单号
        mktBean.setExpenseNo(null);
        mktBean.setOrigPrice(null);
        mktBean.setPromPrice(null);
        //售达方代码
        mktBean.setSaleTo(stBean.getSudf());
        mktBean.setSaleToTxt(null);
        //商联流水号
        mktBean.setSlNo(stBean.getUuid());
        mktBean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_SETTLEMENT);
        //原价
        mktBean.setBasePrice(stBean.getBasePrice());
        //数据源系统标识
        mktBean.setSourceSysId(stBean.getSourceSysId());
        //收货数量
        mktBean.setShsl(stBean.getShsl());
        //条码号
        mktBean.setBarCode(stBean.getBarCode());
        //上传人
        mktBean.setUploadBy(stBean.getUploadBy());
        //上传人姓名
        mktBean.setUploadByTxt(stBean.getUploadByTxt());
        //上传时间
        mktBean.setUploadTime(stBean.getUploadTime());
        //业态
        mktBean.setOperationType(stBean.getOperationType());
        mktBean.setOperationTypeTxt(null);
        //删除标记
        mktBean.setSlDele(stBean.getDele());
        mktBean.setSysCode(stBean.getSysCode());
        mktBean.setSysTxt(stBean.getSysTxt());
        mktBean.setBu(stBean.getBu());
        mktBean.setBuTxt(stBean.getBuTxt());
        mktBean.setGrpDesc(stBean.getGrp());

        //以下字段需要根据是否是冲销场景分别处理
        if (isWriteOff) {
            //由于数量可能发生变化，需要重新转换最小单位数量
            if (0 != originMinUnitNum.compareTo(BigDecimal.ZERO)) {
                BigDecimal amtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
                BigDecimal minUnitNum = NumberUtil.div(NumberUtil.mul(amtInBox, originAmtInBox), amtInBox, 0, RoundingMode.HALF_UP);
                mktBean.setMinUnitNum(minUnitNum);
            }
        } else {
            mktBean.setId(null);
            mktBean.setBatchNo(stBean.getBatchNo());
            mktBean.setMatchNo(null);
            mktBean.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            mktBean.setSumAmount(null);
            mktBean.setMergeUuid(null);
            mktBean.setIsMerge(null);
            mktBean.setMtchKey(null);
            mktBean.setDiffMoney(null);
            mktBean.setDiffPrice(null);
            mktBean.setDiffAmt(null);
            mktBean.setBearer(null);
            mktBean.setVirtualNo(null);
            mktBean.setMtchReasonRemark(null);
            mktBean.setMtchReason(null);
            mktBean.setMtchReasonTxt(null);
            mktBean.setOrderMtchReason(null);
            mktBean.setOrderMtchReasonTxt(null);
            mktBean.setCreateBy(null);
            mktBean.setCreateTime(null);
            mktBean.setUpdateBy(null);
            mktBean.setUpdateTime(null);
            mktBean.setMtchMode(null);
            //删除标记
            mktBean.setIsDelete(null);
            mktBean.setDeleteBy(null);
            mktBean.setDeleteReason(null);
            mktBean.setDeleteTime(null);
            mktBean.setSgbz(null);
        }

        return mktBean;
    }

    /**
     * @MethodName: copySettleToMktDeleData
     * @Description: 将收退货数据copy到卖场删除数据
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:55
     * @param: stBean
     * @param: mktBean
     * @param: isWriteOff
     * @return: cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele
     */
    public static AcrcFormMarketDataDele copySettleToMktDeleData(AcrcFormSettlementData stBean,
                                                                 AcrcFormMarketDataDele mktBean, boolean isWriteOff) {
        if (!isWriteOff) {
            //冲销的情况，更新数据，mktBean会直接传进来
            mktBean = new AcrcFormMarketDataDele();
        }
        //获取转换系数用
        BigDecimal originAmtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
        BigDecimal originMinUnitNum = NumberUtil.nullToZero(mktBean.getMinUnitNum());
        //单据编号(结算单号)
        mktBean.setDocNo(stBean.getDjbh());
        mktBean.setAcctStatus(null);

        //结算单含税金额
        mktBean.setStmtAmt(stBean.getHsje());
        mktBean.setStmtTotalAmt(null);
        //单据类型（收退类型）
        mktBean.setVoucherType(stBean.getStlx());
        //单据类型描述
        mktBean.setVoucherTypeTxt(stBean.getStlx());
        //门店
        mktBean.setStore(stBean.getMdmc());
        //送达方
        mktBean.setSendTo(stBean.getSodf());
        mktBean.setSendToTxt(null);
        //收退货日期
        mktBean.setRrDate(stBean.getStrq());
        //采购订单号
        mktBean.setPoNo(stBean.getCgddh());
        //收货号
        mktBean.setMrNo(stBean.getShh());
        //商品编码
        mktBean.setGoods(stBean.getSpbm());
        //商品名称
        mktBean.setGoodsTxt(stBean.getSpms());
        //物料号
        mktBean.setMrtl(stBean.getWlh());
        //物料描述
        mktBean.setMrtlTxt(stBean.getWlms());
        //数量（卖场）
        mktBean.setAmount(stBean.getMcsl());
        //数量（计算箱数）
        mktBean.setAmtInbox(stBean.getJsxs());
        //单价（卖场）
        mktBean.setPrice(NumberUtil.toBigDecimal(StringUtils.isEmpty(stBean.getMcdj()) ? "0" : stBean.getMcdj()));
        //计算箱价
        mktBean.setPriceInbox(stBean.getJsxj());
        //税率
        mktBean.setTax(stBean.getSl());
        //折前金额（未税）
        mktBean.setPriceBefDiscExtax(stBean.getZqws());
        //折后金额（未税）
        mktBean.setPriceAftDiscExtax(stBean.getZhws());
        //折前金额（含税）
        mktBean.setPriceBefDisc(stBean.getZqhs());
        //折后金额（含税）
        mktBean.setPriceAftDisc(stBean.getZhhs());
        //扣点比率
        mktBean.setDeductPoint(stBean.getKd());
        mktBean.setSapDeductPoint(null);
        //费用名称
        mktBean.setExpenseName(null);
        //备注
        mktBean.setComments(stBean.getBz());
        //SAP客户编号
        mktBean.setSapCust(stBean.getSudf());
        //SAP销售订单
        mktBean.setSalesOrder(stBean.getSapSo());
        //SAP提单
        mktBean.setBolNo(stBean.getSapTo());
        //抓取账号
        mktBean.setFetchNo(stBean.getZqzh());
        //销售组织代码
        mktBean.setSalesOrg(stBean.getGsdm());
        mktBean.setAcctStatusTxt(null);
        //费用单号
        mktBean.setExpenseNo(null);
        mktBean.setOrigPrice(null);
        mktBean.setPromPrice(null);
        //售达方代码
        mktBean.setSaleTo(stBean.getSudf());
        mktBean.setSaleToTxt(null);
        //商联流水号
        mktBean.setSlNo(stBean.getUuid());
        mktBean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_SETTLEMENT);
        //原价
        mktBean.setBasePrice(stBean.getBasePrice());
        //数据源系统标识
        mktBean.setSourceSysId(stBean.getSourceSysId());
        //收货数量
        mktBean.setShsl(stBean.getShsl());
        //条码号
        mktBean.setBarCode(stBean.getBarCode());
        //上传人
        mktBean.setUploadBy(stBean.getUploadBy());
        //上传人姓名
        mktBean.setUploadByTxt(stBean.getUploadByTxt());
        //上传时间
        mktBean.setUploadTime(stBean.getUploadTime());
        //业态
        mktBean.setOperationType(stBean.getOperationType());
        mktBean.setOperationTypeTxt(null);
        //删除标记
        mktBean.setSlDele(stBean.getDele());
        mktBean.setSysCode(stBean.getSysCode());
        mktBean.setSysTxt(stBean.getSysTxt());
        mktBean.setBu(stBean.getBu());
        mktBean.setBuTxt(stBean.getBuTxt());
        mktBean.setGrpDesc(stBean.getGrp());

        //以下字段需要根据是否是冲销场景分别处理
        if (isWriteOff) {
            //由于数量可能发生变化，需要重新转换最小单位数量
            if (0 != originMinUnitNum.compareTo(BigDecimal.ZERO)) {
                BigDecimal amtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
                BigDecimal minUnitNum = NumberUtil.div(NumberUtil.mul(amtInBox, originAmtInBox), amtInBox, 0, RoundingMode.HALF_UP);
                mktBean.setMinUnitNum(minUnitNum);
            }
        } else {
            mktBean.setId(null);
            mktBean.setBatchNo(stBean.getBatchNo());
            mktBean.setMatchNo(null);
            mktBean.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            mktBean.setSumAmount(null);
            mktBean.setMergeUuid(null);
            mktBean.setIsMerge(null);
            mktBean.setMtchKey(null);
            mktBean.setDiffMoney(null);
            mktBean.setDiffPrice(null);
            mktBean.setDiffAmt(null);
            mktBean.setBearer(null);
            mktBean.setVirtualNo(null);
            mktBean.setMtchReasonRemark(null);
            mktBean.setMtchReason(null);
            mktBean.setMtchReasonTxt(null);
            mktBean.setOrderMtchReason(null);
            mktBean.setOrderMtchReasonTxt(null);
            mktBean.setCreateBy(null);
            mktBean.setCreateTime(null);
            mktBean.setUpdateBy(null);
            mktBean.setUpdateTime(null);
            mktBean.setMtchMode(null);
            //删除标记
            mktBean.setIsDelete(null);
            mktBean.setDeleteBy(null);
            mktBean.setDeleteReason(null);
            mktBean.setDeleteTime(null);
            mktBean.setSgbz(null);
        }

        return mktBean;
    }

    /**
     * @MethodName: copyDisctFeeToMktData
     * @Description: 将折让费用数据copy到卖场数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 22:24
     * @param: dfBean 折让费用数据
     * @param: mktBean 客户对账数据
     * @param: isWriteOff 是否冲销处理
     * @return: cn.wilmar.acrc.domain.AcrcFormMarketData
     */
    public static AcrcFormMarketData copyDisctFeeToMktData(AcrcFormDiscountFee dfBean, AcrcFormMarketData mktBean, boolean isWriteOff) {
        if (!isWriteOff) {
            mktBean = new AcrcFormMarketData();
        }
        //获取转换系数用
        BigDecimal originAmtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
        BigDecimal originMinUnitNum = NumberUtil.nullToZero(mktBean.getMinUnitNum());
        //单据编号(结算单号)
        mktBean.setDocNo(dfBean.getDjbh());
        mktBean.setAcctStatus(null);
        mktBean.setStmtAmt(null);
        mktBean.setStmtTotalAmt(null);
        mktBean.setVoucherType(null);
        mktBean.setVoucherTypeTxt(null);
        // 单据类型（收退类型） = 票折费用
        mktBean.setVoucherType(dfBean.getVoucherType());
        // 单据类型描述
        mktBean.setVoucherTypeTxt(mktBean.getVoucherType());
        //门店
        mktBean.setStore(dfBean.getMdmc());
        //送达方
        mktBean.setSendTo(dfBean.getSodf());
        mktBean.setSendToTxt(null);
        mktBean.setRrDate(null);
        mktBean.setPoNo(null);
        mktBean.setMrNo(null);
        mktBean.setGoods(null);
        mktBean.setGoodsTxt(null);
        //物料号
        mktBean.setMrtl(dfBean.getMatnr());
        //物料描述
        mktBean.setMrtlTxt(dfBean.getMaktx());
        mktBean.setAmount(null);
        mktBean.setAmtInbox(null);
        mktBean.setPrice(null);
        mktBean.setPriceInbox(null);
        //税率
        mktBean.setTax(dfBean.getSl());
        //折前金额（未税）
        mktBean.setPriceBefDiscExtax(dfBean.getZqws());
        //折后金额（未税）
        mktBean.setPriceAftDiscExtax(dfBean.getZhws());
        //折前金额（含税）
        mktBean.setPriceBefDisc(dfBean.getZqhs());
        //折后金额（含税）
        mktBean.setPriceAftDisc(dfBean.getZhhs());
        //扣点比率
        mktBean.setDeductPoint(dfBean.getKd());
        mktBean.setSapDeductPoint(null);
        //费用名称
        mktBean.setExpenseName(dfBean.getFymc());
        //备注
        mktBean.setComments(dfBean.getBz());
        mktBean.setSapCust(dfBean.getSudf());
        mktBean.setSalesOrder(null);
        mktBean.setBolNo(null);
        //抓取账号
        mktBean.setFetchNo(dfBean.getZqzh());
        //销售组织代码
        mktBean.setSalesOrg(dfBean.getGsdm());
        mktBean.setAcctStatusTxt(null);
        //费用单号
        mktBean.setExpenseNo(dfBean.getFydh());
        mktBean.setOrigPrice(null);
        mktBean.setPromPrice(null);
        //售达方代码
        mktBean.setSaleTo(dfBean.getSudf());
        mktBean.setSaleToTxt(null);
        //商联流水号
        mktBean.setSlNo(dfBean.getUuid());
        //网站删除标记DELE
        mktBean.setSlDele(dfBean.getDele());
        mktBean.setSgbz(null);
        mktBean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
        mktBean.setBasePrice(null);
        mktBean.setProductLine(dfBean.getProductLine());
        //源系统标识
        mktBean.setSourceSysId(dfBean.getSourceSysId());
        mktBean.setShsl(null);
        mktBean.setBarCode(null);
        mktBean.setSumAmount(null);
        mktBean.setUploadBy(dfBean.getUploadBy());
        mktBean.setUploadByTxt(dfBean.getUploadByTxt());
        mktBean.setUploadTime(dfBean.getUploadTime());
        mktBean.setOperationType(null);
        mktBean.setOperationTypeTxt(null);
        mktBean.setSysCode(dfBean.getSysCode());
        mktBean.setSysTxt(dfBean.getSysTxt());
        mktBean.setBu(dfBean.getBu());
        mktBean.setBuTxt(dfBean.getBuTxt());
        mktBean.setGrpDesc(dfBean.getGrp());
        mktBean.setContractStartDate(dfBean.getContractStartDate());
        mktBean.setContractEndDate(dfBean.getContractEndDate());

        if (isWriteOff) {
            //由于数量可能发生变化，需要重新转换最小单位数量
            if (0 != originMinUnitNum.compareTo(BigDecimal.ZERO)) {
                BigDecimal amtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
                BigDecimal minUnitNum = NumberUtil.div(NumberUtil.mul(amtInBox, originAmtInBox), amtInBox, 0, RoundingMode.HALF_UP);
                mktBean.setMinUnitNum(minUnitNum);
            }
        } else {
            mktBean.setId(null);
            mktBean.setBatchNo(dfBean.getBatchNo());
            mktBean.setMtchKey(null);
            mktBean.setDiffMoney(null);
            mktBean.setDiffPrice(null);
            mktBean.setDiffAmt(null);
            mktBean.setBearer(null);
            mktBean.setVirtualNo(null);
            mktBean.setMatchNo(null);
            mktBean.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            mktBean.setIsDelete(null);
            mktBean.setDeleteReason(null);
            mktBean.setDeleteTime(null);
            mktBean.setDeleteBy(null);
            mktBean.setMtchReasonRemark(null);
            mktBean.setMtchReason(null);
            mktBean.setMtchReasonTxt(null);
            mktBean.setOrderMtchReason(null);
            mktBean.setOrderMtchReasonTxt(null);
            mktBean.setMtchMode(null);
            mktBean.setMergeUuid(null);
            mktBean.setIsMerge(null);
        }
        return mktBean;
    }

    /**
     * @MethodName: copyDisctFeeToMktDeleData
     * @Description: 将这染发费用数据copy到客户删除数据
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:57
     * @param: dfBean
     * @param: mktBean
     * @param: isWriteOff
     * @return: cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele
     */
    public static AcrcFormMarketDataDele copyDisctFeeToMktDeleData(AcrcFormDiscountFee dfBean,
                                                                   AcrcFormMarketDataDele mktBean, boolean isWriteOff) {
        if (!isWriteOff) {
            mktBean = new AcrcFormMarketDataDele();
        }
        //获取转换系数用
        BigDecimal originAmtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
        BigDecimal originMinUnitNum = NumberUtil.nullToZero(mktBean.getMinUnitNum());
        //单据编号(结算单号)
        mktBean.setDocNo(dfBean.getDjbh());
        mktBean.setAcctStatus(null);
        mktBean.setStmtAmt(null);
        mktBean.setStmtTotalAmt(null);
        mktBean.setVoucherType(null);
        mktBean.setVoucherTypeTxt(null);
        // 单据类型（收退类型） = 票折费用
        mktBean.setVoucherType(dfBean.getVoucherType());
        // 单据类型描述
        mktBean.setVoucherTypeTxt(mktBean.getVoucherType());
        //门店
        mktBean.setStore(dfBean.getMdmc());
        //送达方
        mktBean.setSendTo(dfBean.getSodf());
        mktBean.setSendToTxt(null);
        mktBean.setRrDate(null);
        mktBean.setPoNo(null);
        mktBean.setMrNo(null);
        mktBean.setGoods(null);
        mktBean.setGoodsTxt(null);
        //物料号
        mktBean.setMrtl(dfBean.getMatnr());
        //物料描述
        mktBean.setMrtlTxt(dfBean.getMaktx());
        mktBean.setAmount(null);
        mktBean.setAmtInbox(null);
        mktBean.setPrice(null);
        mktBean.setPriceInbox(null);
        //税率
        mktBean.setTax(dfBean.getSl());
        //折前金额（未税）
        mktBean.setPriceBefDiscExtax(dfBean.getZqws());
        //折后金额（未税）
        mktBean.setPriceAftDiscExtax(dfBean.getZhws());
        //折前金额（含税）
        mktBean.setPriceBefDisc(dfBean.getZqhs());
        //折后金额（含税）
        mktBean.setPriceAftDisc(dfBean.getZhhs());
        //扣点比率
        mktBean.setDeductPoint(dfBean.getKd());
        mktBean.setSapDeductPoint(null);
        //费用名称
        mktBean.setExpenseName(dfBean.getFymc());
        //备注
        mktBean.setComments(dfBean.getBz());
        mktBean.setSapCust(dfBean.getSudf());
        mktBean.setSalesOrder(null);
        mktBean.setBolNo(null);
        //抓取账号
        mktBean.setFetchNo(dfBean.getZqzh());
        //销售组织代码
        mktBean.setSalesOrg(dfBean.getGsdm());
        mktBean.setAcctStatusTxt(null);
        //费用单号
        mktBean.setExpenseNo(dfBean.getFydh());
        mktBean.setOrigPrice(null);
        mktBean.setPromPrice(null);
        //售达方代码
        mktBean.setSaleTo(dfBean.getSudf());
        mktBean.setSaleToTxt(null);
        //商联流水号
        mktBean.setSlNo(dfBean.getUuid());
        //网站删除标记DELE
        mktBean.setSlDele(dfBean.getDele());
        mktBean.setSgbz(null);
        mktBean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
        mktBean.setBasePrice(null);
        mktBean.setProductLine(dfBean.getProductLine());
        //源系统标识
        mktBean.setSourceSysId(dfBean.getSourceSysId());
        mktBean.setShsl(null);
        mktBean.setBarCode(null);
        mktBean.setSumAmount(null);
        mktBean.setUploadBy(dfBean.getUploadBy());
        mktBean.setUploadByTxt(dfBean.getUploadByTxt());
        mktBean.setUploadTime(dfBean.getUploadTime());
        mktBean.setOperationType(null);
        mktBean.setOperationTypeTxt(null);
        mktBean.setSysCode(dfBean.getSysCode());
        mktBean.setSysTxt(dfBean.getSysTxt());
        mktBean.setBu(dfBean.getBu());
        mktBean.setBuTxt(dfBean.getBuTxt());
        mktBean.setGrpDesc(dfBean.getGrp());
        mktBean.setContractStartDate(dfBean.getContractStartDate());
        mktBean.setContractEndDate(dfBean.getContractEndDate());

        if (isWriteOff) {
            //由于数量可能发生变化，需要重新转换最小单位数量
            if (0 != originMinUnitNum.compareTo(BigDecimal.ZERO)) {
                BigDecimal amtInBox = NumberUtil.nullToZero(mktBean.getAmtInbox());
                BigDecimal minUnitNum = NumberUtil.div(NumberUtil.mul(amtInBox, originAmtInBox), amtInBox, 0, RoundingMode.HALF_UP);
                mktBean.setMinUnitNum(minUnitNum);
            }
        } else {
            mktBean.setId(null);
            mktBean.setBatchNo(null);
            mktBean.setMtchKey(null);
            mktBean.setDiffMoney(null);
            mktBean.setDiffPrice(null);
            mktBean.setDiffAmt(null);
            mktBean.setBearer(null);
            mktBean.setVirtualNo(null);
            mktBean.setMatchNo(null);
            mktBean.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            mktBean.setIsDelete(null);
            mktBean.setDeleteReason(null);
            mktBean.setDeleteTime(null);
            mktBean.setDeleteBy(null);
            mktBean.setMtchReasonRemark(null);
            mktBean.setMtchReason(null);
            mktBean.setMtchReasonTxt(null);
            mktBean.setOrderMtchReason(null);
            mktBean.setOrderMtchReasonTxt(null);
            mktBean.setMtchMode(null);
            mktBean.setMergeUuid(null);
            mktBean.setIsMerge(null);
        }
        return mktBean;
    }

    /**
     * @MethodName: getPushTime
     * @Description: 获取推送时间，多个推送时间的需要获取最后一个
     * @Author: yangmingrui
     * @Date: 2024/1/12 15:33
     * @param: list
     * @return: java.util.Date
     */
    public static Date getPushTime(List<AcrcFormRuleTime> list) {
        /*
         * 推送时间配置有2种组合：
         * 周X+小时 weeks：1,3,5 times：13,14,15 代表每周一三五的13点14点15点
         * 天+小时 days：27,28,29 times：6,7,8 代表每月27、28、29号的6点7点8点
         * 默认当天
         */
        Date pushTime = DateUtil.date();
        if (CollUtil.isNotEmpty(list)) {
            //从对账规则获取推送时间
            List<AcrcFormRuleTime> pushTimeList = list.stream().filter(bean -> AcrcRuleConstant.ACRC_RULE_PUSH_TIME == bean.getCategory()).toList();
            if (CollUtil.isNotEmpty(pushTimeList)) {
                Map<String, String> weekMap = new HashMap<>();
                List<String> dayList = new ArrayList<>();
                List<String> hourList = new ArrayList<>();
                //处理拼接数据
                pushTimeList.forEach(bean -> {
                    String weeks = bean.getWeeks();
                    String days = bean.getDays();
                    String hours = bean.getTimes();
                    //周几处理
                    if (StringUtils.isNotEmpty(weeks)) {
                        Map<String, String> tmpMap = Arrays.stream(weeks.split(",")).collect(Collectors.toMap(str -> str, str -> str, (oldValue, newValue) -> oldValue));
                        tmpMap.forEach((k, v) -> weekMap.merge(k, v, (v1, v2) -> v2));
                    }
                    //天处理
                    if (StringUtils.isNotEmpty(days)) {
                        String[] tmpArray = days.split(",");
                        //补全2位
                        Arrays.setAll(tmpArray, i -> StrUtil.fillBefore(tmpArray[i], '0', 2));
                        Collections.addAll(dayList, tmpArray);
                    }
                    //小时处理
                    if (StringUtils.isNotEmpty(hours)) {
                        String[] tmpArray = hours.split(",");
                        //补全2位
                        Arrays.setAll(tmpArray, i -> StrUtil.fillBefore(tmpArray[i], '0', 2));
                        Collections.addAll(hourList, tmpArray);
                    }
                });

                //将周几转换为具体日期
                if (MapUtil.isNotEmpty(weekMap)) {
                    dayList.addAll(getDayByWeek(weekMap));
                }

                //获取最晚的天数和最晚的小时数
                String lastDay = dayList.stream().sorted(Comparator.nullsFirst(Comparator.naturalOrder())).reduce((first, second) -> second).orElse(AcrcConstant.EMPTY_STRING);
                String lastHour = hourList.stream().sorted(Comparator.nullsFirst(Comparator.naturalOrder())).reduce((first, second) -> second).orElse(AcrcConstant.EMPTY_STRING);
                if (StringUtils.isNotEmpty(lastDay) && StringUtils.isNotEmpty(lastHour)) {
                    String strMonth = DateUtil.format(DateUtil.date(), AcrcConstant.DATE_FORMAT_PART4);
                    //需要在有效天数和配置的lastDay取最小值，防止出现2月30的情况
                    int dayOfMonth = getDayOfMonth(DateUtil.date());
                    int lastDayNum = NumberUtil.min(dayOfMonth, NumberUtil.parseInt(lastDay));
                    String strDate = strMonth + "-" + lastDayNum + " " + lastHour + ":00:00";
                    pushTime = DateUtil.parse(strDate, AcrcConstant.DATE_FORMAT_ALL1);
                }
            }
        }

        return pushTime;
    }

    /**
     * @MethodName: getDayOfMonth
     * @Description: 获取日期对应月份的有效天数
     * @Author: yangmingrui
     * @Date: 2025/2/26 12:37
     * @param: date
     * @return: int
     */
    public static int getDayOfMonth(DateTime date) {
        if (date == null) {
            date = DateUtil.date();
        }
        int year = date.year();
        //获得月份，从0开始计数,真实月份需要加1
        int month = date.month() + 1;

        // 计算当前月份的最大天数
        YearMonth yearMonth = YearMonth.of(year, month);
        return yearMonth.lengthOfMonth();
    }

    /**
     * @MethodName: getDayByWeek
     * @Description: 将周几转为当月具体的日
     * @Author: yangmingrui
     * @Date: 2024/1/13 19:59
     * @param: weekMap
     * @return: java.util.List<java.lang.String>
     */
    public static List<String> getDayByWeek(Map<String, String> weekMap) {
        List<String> list = new ArrayList<>();
        //将map中的数字转换为DayOfWeek
        Map<DayOfWeek, String> checkMap = new HashMap<>();
        if (CollUtil.isNotEmpty(weekMap)) {
            weekMap.forEach((key, value) -> {
                switch (key) {
                    case "1" -> checkMap.put(DayOfWeek.MONDAY, value);
                    case "2" -> checkMap.put(DayOfWeek.TUESDAY, value);
                    case "3" -> checkMap.put(DayOfWeek.WEDNESDAY, value);
                    case "4" -> checkMap.put(DayOfWeek.THURSDAY, value);
                    case "5" -> checkMap.put(DayOfWeek.FRIDAY, value);
                    case "6" -> checkMap.put(DayOfWeek.SATURDAY, value);
                    case "7" -> checkMap.put(DayOfWeek.SUNDAY, value);
                    default -> checkMap.put(null, null);
                }
            });
        }

        //根据checkMap取当前月的日期，只取天
        LocalDate start = LocalDate.now().withDayOfMonth(1); // 当前月份的第一天
        int daysInCurrentMonth = start.lengthOfMonth(); // 当前月份的天数

        for (int i = 0; i < daysInCurrentMonth; i++) {
            LocalDate date = start.plusDays(i);
            if (checkMap.containsKey(date.getDayOfWeek())) {
                String day = LocalDateTimeUtil.format(date, AcrcConstant.DATE_FORMAT_PART5);
                list.add(day);
            }
        }

        return list;
    }

    /**
     * @MethodName: copyItemProcess
     * @Description: 复制ItemProcess
     * @Author: yangmingrui
     * @Date: 2024/1/16 22:08
     * @param: source
     * @return: cn.wilmar.acrc.api.domain.AcrcFormItemProcess
     */
    public static AcrcFormItemProcess copyItemProcess(AcrcFormItemProcess source) {
        AcrcFormItemProcess target = new AcrcFormItemProcess();
        target.setDataCatg(source.getDataCatg());
        target.setId(source.getId());
        target.setItemId(source.getItemId());
        target.setProcType(source.getProcType());
        target.setBatchNo(source.getBatchNo());
        target.setBusinessId(source.getBusinessId());
        target.setCreateBy(source.getCreateBy());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateBy(source.getUpdateBy());
        target.setUpdateTime(source.getUpdateTime());
        return target;
    }

    /**
     * @MethodName: genAcrcCompareKey
     * @Description: 生成对账批次对比关键字
     * @Author: yangmingrui
     * @Date: 2024/1/21 14:40
     * @param: acctRule 对账规则
     * @param: obj 对账数据
     * @param: dataType 数据类型
     * @param: itemMap 行项目idMap
     * @param: mrtlMap 物料Map
     * @return: java.lang.String
     */
    public static String genAcrcCompareKey(GenAcctKeyParamVO paramVO) throws Exception {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            String acctRule = paramVO.getAcctRule();
            Object obj = paramVO.getObj();
            String dataType = paramVO.getDataType();
            Map<String, String> itemMap = paramVO.getItemMap();
            Map<String, Integer> mrtlMap = paramVO.getMrtlMap();
            boolean onlyByRule = paramVO.isOnlyByRule();
            AcrcFormMarketData mktData;
            AcrcFormSapData sapData;
            if (AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(dataType)) {
                mktData = (AcrcFormMarketData) obj;
                compareKey = concatCustCompareKey(acctRule, mktData, itemMap, mrtlMap, onlyByRule);
            } else if (AcrcConstant.ACCT_DATA_TYPE_SAP.equals(dataType)) {
                sapData = (AcrcFormSapData) obj;
                compareKey = concatSapCompareKey(acctRule, sapData, itemMap, mrtlMap, onlyByRule);
            }
        } catch (Exception e) {
            log.error("生成对账批次对比关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @MethodName: concatCustCompareKey
     * @Description: 拼接卖场数据对账关键字
     * @Author: yangmingrui
     * @Date: 2024/1/21 16:30
     * @param: acctRule 对账规则
     * @param: mktData 客户数据
     * @return: java.lang.String
     */
    public static String concatCustCompareKey(String acctRule, AcrcFormMarketData mktData, Map<String, String> itemMap,
                                              Map<String, Integer> mrtlMap, boolean onlyByRule) throws Exception {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            //
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                //空字段不能匹配上所以需要转换M+ID值
                if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物re料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(mktData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                } else if (BatchConstant.RULE_SEND_PO.equals(attrName)){
                    attrName = BatchConstant.RULE_PO_NO;
                    tmpStr = BeanUtil.getProperty(mktData, attrName);
                    tmpStr = ObjectUtil.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                } else {
                    tmpStr = BeanUtil.getProperty(mktData, attrName);
                    tmpStr = ObjectUtil.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                }

                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            //优先顺序：虚拟单号-子流程单号-对账规则关键字
            String virtualNo = mktData.getVirtualNo();
            String itemKey = AcrcConstant.ACCT_DATA_TYPE_MARKET + AcrcConstant.STR_CONNECTOR + mktData.getId();
            //businessId为子流程单号,只取AR07借贷项流程的，价差、票折、实销实补均为AR07
            String businessId = itemMap.get(itemKey);
            businessId = (StringUtils.isNotEmpty(businessId) && businessId.contains("AR07")) ? businessId : null;
            String generalKey = sbd.toString();
            if (onlyByRule) {
                compareKey = generalKey;
            } else {
                compareKey = StringUtils.isNotEmpty(virtualNo) ? virtualNo : StringUtils.isNotEmpty(businessId) ? businessId : generalKey;
            }

        } catch (Exception e) {
            log.error("拼接卖场数据对账关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @MethodName: concatSapCompareKey
     * @Description: 拼接我司数据对账关键字
     * @Author: yangmingrui
     * @Date: 2024/1/21 16:31
     * @param: acctRule 对账规则
     * @param: sapData 我司数据
     * @return: java.lang.String
     */
    public static String concatSapCompareKey(String acctRule, AcrcFormSapData sapData, Map<String, String> itemMap,
                                             Map<String, Integer> mrtlMap, boolean onlyByRule) throws Exception {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                /*
                 * 空字段不能匹配上所以需要转换M+ID值
                 * 如果字段有多个的，需要逐个取值，如采购订单号、新采购订单号
                 */
                if ("poNo".equals(attrName)) {
                    String newPoNo = BeanUtil.getProperty(sapData, "newPoNo");
                    String poNo = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(newPoNo) ? newPoNo : StringUtils.isNotEmpty(poNo) ? poNo : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(sapData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else {
                    tmpStr = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                }
                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            //优先顺序：虚拟单号-子流程单号-对账规则关键字
            String virtualNo = sapData.getVirtualNo();
            String itemKey = AcrcConstant.ACCT_DATA_TYPE_SAP + AcrcConstant.STR_CONNECTOR + sapData.getId();
            String headText = sapData.getHeadTxt();
            String businessId = getSubBusIdByHeadTxt(headText);
            businessId = StringUtils.isNotEmpty(businessId) ? businessId : itemMap.get(itemKey);
            businessId = (StringUtils.isNotEmpty(businessId) && businessId.contains("AR07")) ? businessId : null;
            String generalKey = sbd.toString();
            if (onlyByRule) {
                compareKey = generalKey;
            } else {
                compareKey = StringUtils.isNotEmpty(virtualNo) ? virtualNo : StringUtils.isNotEmpty(businessId) ? businessId : generalKey;
            }

        } catch (Exception e) {
            log.error("拼接我司数据对账关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @MethodName: getSubBusIdByHeadTxt
     * @Description: 从订单抬头文本获取子流程单号
     * @Author: yangmingrui
     * @Date: 2024/1/23 16:16
     * @param: headTxt 订单抬头文本
     * @return: java.lang.String
     */
    private static String getSubBusIdByHeadTxt(String headTxt) {
        if (StringUtils.isEmpty(headTxt)) {
            return AcrcConstant.EMPTY_STRING;
        }
        //借贷项(价差、票折、实销实补均为AR07)的取抬头文本中的子流程单号作为对账关键字
        return Arrays.stream(headTxt.split("\\/")).filter(str -> str != null && str.contains("AR07")).findFirst().orElse(AcrcConstant.EMPTY_STRING);
    }

    /**
     * @MethodName: getSumSapCompareAmt
     * @Description: 计算我司数据对账比较金额汇总
     * @Author: yangmingrui
     * @Date: 2024/1/23 22:04
     * @param: compareAmtType 对账金额比较类型
     * @param: compareDetailList 对账数据
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumSapCompareAmt(String compareAmtType, List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumSapCompareAmt = BigDecimal.ZERO;
        List<CompareDataDetailDTO> sapList = compareDetailList.stream().filter(bean -> AcrcConstant.ACCT_DATA_TYPE_SAP.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(sapList)) {
            sumSapCompareAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapPriceBefDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                default -> BigDecimal.ZERO;
            };
        }
        return sumSapCompareAmt;
    }

    /**
     * @MethodName: getInvoiceAmt
     * @Description: 获取开票金额
     * @Author: yangmingrui
     * @Date: 2024/5/11 13:20
     * @param: head 对账批次抬头
     * @param: sapList 对账批次我司数据
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getInvoiceAmt(String compareAmtType, List<AcrcFormSapData> sapList) {
        BigDecimal invoiceAmt = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(sapList)) {
            invoiceAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceBefDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                default -> BigDecimal.ZERO;
            };
        }
        return invoiceAmt;
    }

    /**
     * @MethodName: getSumMktCompareAmt
     * @Description: 获取客户数据对账比较金额汇总
     * @Author: yangmingrui
     * @Date: 2024/1/23 22:14
     * @param: compareAmtType 对账金额比较类型
     * @param: compareDetailList 对账数据明细
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumMktCompareAmt(String compareAmtType, List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumMktCompareAmt = BigDecimal.ZERO;
        List<CompareDataDetailDTO> mktList = compareDetailList.stream().filter(bean -> AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(mktList)) {
            sumMktCompareAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktPriceBefDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                default -> BigDecimal.ZERO;
            };
        }
        return sumMktCompareAmt;
    }

    /**
     * @MethodName: getAcctAmt
     * @Description: 获取结算金额
     * @Author: yangmingrui
     * @Date: 2024/5/11 13:24
     * @param: head 对账批次抬头
     * @param: mktList 对账批次结算数据
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getAcctAmt(String compareAmtType, List<AcrcFormMarketData> mktList) {
        BigDecimal acctAmt = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(mktList)) {
            acctAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceBefDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add);
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD ->
                        mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add);
                default -> BigDecimal.ZERO;
            };
        }
        return acctAmt;
    }

    /**
     * @MethodName: getSumSapCompareQuan
     * @Description: 获取我司数据对账比较数量汇总
     * @Author: yangmingrui
     * @Date: 2024/1/23 22:17
     * @param: compareNumType 对账数量比较类型
     * @param: compareDetailList 对账数据信息
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumSapCompareQuan(String compareNumType, List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumSapCompareQuan = BigDecimal.ZERO;
        List<CompareDataDetailDTO> sapList = compareDetailList.stream().filter(bean -> AcrcConstant.ACCT_DATA_TYPE_SAP.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(sapList)) {
//            sumSapCompareQuan = switch (compareNumType) {
//                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX ->
//                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapBoxNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON ->
//                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapTonNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT ->
//                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapMinUnitNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT ->
//                        sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapBolUnitNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//                default -> BigDecimal.ZERO;
//            };
            sumSapCompareQuan = sapList.stream().map(dto -> NumberUtil.nullToZero(dto.getSapAcctNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return sumSapCompareQuan;
    }

    /**
     * @MethodName: getSumMktCompareQuan
     * @Description: 获取客户对账比较数量汇总
     * @Author: yangmingrui
     * @Date: 2024/1/23 22:18
     * @param: compareNumType 对账数量比较类型
     * @param: compareDetailList 对账数据明细
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumMktCompareQuan(String compareNumType, List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumMktCompareQuan = BigDecimal.ZERO;
        List<CompareDataDetailDTO> mktList = compareDetailList.stream().filter(bean -> AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(mktList)) {
//            if (compareNumType.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT)) {
//                sumMktCompareQuan = mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktAcctNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//            } else {
//                sumMktCompareQuan = mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktAcctNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//            }
            sumMktCompareQuan = mktList.stream().map(dto -> NumberUtil.nullToZero(dto.getMktAcctNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return sumMktCompareQuan;
    }

    /**
     * @MethodName: getSumSapSalesQuan
     * @Description: 获取我司数据销售数量汇总
     * @Author: yangmingrui
     * @Date: 2025/8/13 16:37
     * @param: compareDetailList
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumSapSalesQuan(List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumSapSalesQuan = BigDecimal.ZERO;
        List<CompareDataDetailDTO> sapList = compareDetailList.stream().filter(
                bean -> AcrcConstant.ACCT_DATA_TYPE_SAP.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(sapList)) {
            sumSapSalesQuan = sapList.stream().map(
                            dto -> NumberUtil.nullToZero(dto.getSapSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return sumSapSalesQuan;
    }

    /**
     * @MethodName: getSumMktAmtInBoxQuan
     * @Description: 获取客户数据结算数量汇总
     * @Author: yangmingrui
     * @Date: 2025/8/13 16:42
     * @param: compareDetailList
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSumMktAmtInBoxQuan(List<CompareDataDetailDTO> compareDetailList) {
        BigDecimal sumMktAmtInBoxQuan = BigDecimal.ZERO;
        List<CompareDataDetailDTO> mktList = compareDetailList.stream().filter(
                bean -> AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(bean.getDataType())).toList();
        if (CollUtil.isNotEmpty(mktList)) {
            sumMktAmtInBoxQuan = mktList.stream().map(
                            dto -> NumberUtil.nullToZero(dto.getMktQuantityInBox()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return sumMktAmtInBoxQuan;
    }

    /**
     * @MethodName: getTallyState
     * @Description: 判断我司数据理货状态
     * @Author: yangmingrui
     * @Date: 2024/1/25 11:39
     * @param: pgiState pgi状态
     * @param: invoiceState 发票状态
     * @return: String
     */
    public static String getTallyState(AcrcFormSapData sapData) {
        String isTally = TallyConstant.TALLY_STATUS_NO_ZDF;
        //根据提单号查到系统发票的就是已理货
        if (ObjectUtil.isNotNull(sapData) && StrUtil.isNotEmpty(sapData.getSysInvoice())) {
            isTally = TallyConstant.TALLY_STATUS_YES_ZDF;
        }
        return isTally;
    }

    /**
     * @MethodName: assignCommHead
     * @Description: 通过对账批次抬头给公共表头赋值
     * @Author: yangmingrui
     * @Date: 2024/1/26 14:02
     * @param: head 对账批次抬头表
     * @return: cn.wilmar.acrc.api.domain.CommCcpHead
     */
    public static CommCcpHead assignCommHead(AcrcFormBatchHead head) {
        CommCcpHead commHead = new CommCcpHead();
        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        commHead.setId(null);
        commHead.setBusinessId(null);
        commHead.setApplicant(userId);
        commHead.setApplicantTxt(userName);
        commHead.setApplicantLevel(null);
        commHead.setApplicantLevelTxt(null);
        commHead.setCompany(null);
        commHead.setCompanyTxt(null);
        commHead.setDepartment(null);
        commHead.setDepartmentTxt(null);
        commHead.setTelNum(null);
        commHead.setAttachNum(null);
        commHead.setAttachmentId(null);
        commHead.setBatchNo(head.getBatchNo());
        commHead.setParentBusinessId(null);
        commHead.setParentProcessId(null);
        commHead.setSalesOrg(head.getSalesOrg());
        commHead.setSalesOrgTxt(head.getSalesOrgTxt());
        commHead.setBukrs(head.getCpyToSo());
        commHead.setBukrsTxt(head.getCpyTxt());
        commHead.setGrpDesc(head.getGrp());
        commHead.setSysCode(head.getSys());
        commHead.setSysTxt(head.getSysTxt());
        commHead.setBu(head.getBu());
        commHead.setBuTxt(head.getBuTxt());
        commHead.setCustomer(head.getCust());
        commHead.setCustomerTxt(head.getCustTxt());
        commHead.setProcStatus(null);
        commHead.setRemarks(null);
        commHead.setAdvance(head.getPreInvoice());
        commHead.setCreateBy(userId);
        commHead.setCreateByTxt(userName);
        commHead.setSaleEmployees(BatchFormUtils.getSaleEmployees(
                head.getSalesOrg(), head.getCust(), head.getBu()));
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(commHead);
        return commHead;
    }

    /**
     * @MethodName: assignUnTallyItem
     * @Description: 未理货流程行项目赋值
     * @Author: yangmingrui
     * @Date: 2024/1/26 14:33
     * @param: sapData 我司数据
     * @return: cn.wilmar.diff.api.domain.DiffFormTally
     */
    public static DiffFormTally assignUnTallyItem(AcrcFormSapData sapData) {
        DiffFormTally item = new DiffFormTally();
        item.setId(null);
        item.setBusinessId(null);
        item.setBatchId(sapData.getId());//我司数据行项目主键
        item.setBatchNo(sapData.getBatchNo());
        item.setSysInvoice(sapData.getSysInvoice());
        item.setInvoiceItem(sapData.getInvoiceItem());
        item.setBolNo(sapData.getBolNo());
        item.setBolNoItem(sapData.getBolItemNo());
        item.setQuantity(null);//验收数量
        item.setSalesAmt(sapData.getSalesAmt());
        item.setSalesUnit(sapData.getSalesUnit());
        item.setPoNo(sapData.getPoNo());
        item.setNewPoNo(sapData.getNewPoNo());
        item.setMrtl(sapData.getMrtl());
        item.setMrtlTxt(sapData.getMrtlTxt());
        item.setPgiDate(sapData.getPgiDate());
        item.setZdfDate(sapData.getZdfDate());
        item.setShippingPoint(sapData.getShippingPoint());
        item.setShippingPointTxt(sapData.getShippingPointTxt());
        item.setTallyPlant(sapData.getTallyPlant());
        item.setTallyPlantTxt(sapData.getTallyPlantTxt());
        //理货标识：0-未理货，1-理货
        item.setTallyStatus(BatchFormUtils.getTallyState(sapData));
        item.setTallyEmpld(null);
        item.setTallyEmpname(null);
        item.setSapMsg(null);
        item.setHandleMsg(null);
        return item;
    }

    /**
     * @MethodName: assignPriceDiffBySap
     * @Description: 根据我司SAP数据赋值价差流程行项目表
     * @Author: yangmingrui
     * @Date: 2024/3/17 15:31
     * @param: head 对账批次抬头
     * @param: sapData 我司数据
     * @return: cn.wilmar.diff.api.domain.DiffFormSpreadBatch
     */
    public static DiffFormSpreadBatch assignPriceDiffBySap(AcrcFormBatchHead head, AcrcFormSapData sapData) {
        DiffFormSpreadBatch item = new DiffFormSpreadBatch();
        //序号
        item.setId(null);
        //业务单号
        item.setBusinessId(null);
        //对账批次号
        item.setBatchNo(head.getBatchNo());
        //对账批次ID
        item.setBatchId(sapData.getId());
        //数据类型, notes = "0-我方数据，1-卖场数据
        item.setDataType(0);
        //分组编码
        item.setGroupNo(sapData.getGroupNo());
        //分组号
        item.setGroupId(null);
        //系统发票
        item.setSysInvoice(sapData.getSysInvoice());
        //发票行项目
        item.setInvoiceItem(sapData.getInvoiceItem());
        //开票类型
        item.setInvoiceType(sapData.getInvoiceType());
        //商联流水号
        item.setSlNo(null);
        //匹配key
        item.setMtchKey(null);
        //匹配状态：w-未匹配(null);s-已匹配，e-已取消
        item.setMatchState(sapData.getSourceType());
        //差异数量
        item.setDiffAmt(sapData.getDiffAmt());
        //客户代码（售达方）
        item.setCust(sapData.getSaleTo());
        //客户名称
        item.setCustTxt(sapData.getSaleToTxt());
        //送达方
        item.setSendTo(sapData.getSendTo());
        //送达方名称
        item.setSendToTxt(sapData.getSendToTxt());
        //门店
        item.setStore(null);
        //客户采购订单号
        item.setPoNo(sapData.getPoNo());
        //客户新采购订单号
        item.setNewPoNo(sapData.getNewPoNo());
        //销售订单
        item.setSalesOrder(sapData.getSalesOrder());
        item.setSalesOrderItem(sapData.getSalesOrderItem());
        //提单号
        item.setBolNo(sapData.getBolNo());
        //提单行项目号
        item.setBolNoItem(sapData.getBolItemNo());
        //收货号
        item.setMrNo(sapData.getMrNo());
        //单据编号，结算单号
        item.setDocNo(null);
        //物料
        item.setMrtl(sapData.getMrtl());
        //物料描述
        item.setMrtlTxt(sapData.getMrtlTxt());
        //商品编码
        item.setGoods(sapData.getGoods());
        //条码号
        item.setBarCode(sapData.getBarCode());
        //销售单位
        item.setSalesUnit(sapData.getSalesUnit());
        //销售数量
        item.setSalesAmt(sapData.getSalesAmt());
        //规格
        item.setSpec(sapData.getSpec());
        //吨数
        item.setTonAmt(sapData.getTonAmt());
        //重量单位
        item.setUnit(sapData.getUnit());
        //税率
        item.setTax(sapData.getTax());
        //sap扣点比例
        item.setDeductPoint(sapData.getSapDeductPoint());
        //折扣金额
        item.setDiscountAmount(sapData.getKbetr());
        //含税单价
        item.setUnitPrice(sapData.getUnitPrice());
        //pgi日期
        item.setPgiDate(sapData.getPgiDate());
        //zdf日期
        item.setZdfDate(sapData.getZdfDate());
        //收退货日期
        item.setRrDate(null);
        //开票日期
        item.setInvoiceDate(sapData.getInvoiceDate());
        //折前未税金额
        item.setPriceBefDiscExtax(sapData.getPriceBefDiscExtax());
        //折后未税金额
        item.setPriceAftDiscExtax(sapData.getPriceAftDiscExtax());
        //折前含税金额
        item.setPriceBefDisc(sapData.getPriceBefDisc());
        //折后含税金额
        item.setPriceAftDisc(sapData.getPriceAftDisc());
        //厂商编码
        item.setCscode(sapData.getCscode());
        //厂商编码描述
        item.setCstext(sapData.getCstext());
        //是否贸易订单：01-正常厂编；02-非贸易厂编
        item.setMydd(sapData.getMydd());
        //数量
        item.setDocAmt(null);
        //匹配原因
        item.setMtchReason(sapData.getMtchReason());
        //备注
        item.setComments(null);
        //生产线
        item.setProdLine(sapData.getProdLine());
        //生产线描述
        item.setProdLineTxt(sapData.getProdLineTxt());
        //物料中类代码
        item.setMrtlClassCode(sapData.getMrtlClassCode());
        //物料中类
        item.setMrtlClass(sapData.getMrtlClass());
        //装运类型
        item.setShipType(sapData.getShipType());
        //装运条件
        item.setShipCond(sapData.getShipCond());
        //价格组
        item.setPriceGrp(sapData.getPriceGrp());
        //工厂
        item.setPlant(sapData.getPlant());
        //装运点/接收点
        item.setShipPoint(sapData.getShippingPoint());
        //国际贸易条款 (部分1)
        item.setIncoterms1(sapData.getIncoterms1());
        // 数据类型标识 TZ-调整单 TH-退货
        item.setDataTypeFlag(sapData.getDataTypeFlag());
//        //对账比较数量
//        String compareNumType = head.getBalanceCompareNumberType();
//        BigDecimal batchAmt = BigDecimal.ZERO;
//        String batchUnit = AcrcConstant.EMPTY_STRING;
//
//        switch (compareNumType) {
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX,
//                    AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> {
//                batchAmt = sapData.getMinUnitNum();
//                batchUnit = sapData.getAcctUnit();
//            }
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> {
//                batchAmt = sapData.getTonNum();
//                batchUnit = AcrcConstant.COMPARE_UNIT_MT;
//            }
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> {
//                batchAmt = sapData.getBolUnitNum();
//                batchUnit = sapData.getSalesUnit();
//            }
//            default -> {
//                // 如果compareNumType不是上面任何一个，保持默认值
//            }
//        }

        item.setBoxNum(sapData.getBoxNum());
        item.setTonNum(sapData.getTonNum());
        item.setMinUnitNum(sapData.getMinUnitNum());
        item.setBolUnitNum(sapData.getBolUnitNum());
        item.setPackUnitNum(sapData.getPackUnitNum());

        //对账数量
        String compareNumType = head.getBalanceCompareNumberType();
        item.setBatchAmt(MatchUtil.getSapBatchAmt(compareNumType, sapData));
        //对账单位
        item.setBatchUnit(sapData.getAcctUnit());
        //分销渠道
        item.setVtweg(sapData.getSaleChannel());
        item.setVtwegTxt(sapData.getSaleChannelTxt());
        //信贷控制范围
        item.setKkber(sapData.getCreditArea());
        item.setKkberTxt(sapData.getCreditAreaTxt());
        //币种
        item.setCurrency(sapData.getCrcy());
        //在凭证中的条件单位
        item.setKmein(sapData.getKmein());
        return item;
    }

    /**
     * @MethodName: assignPriceDiffByMkt
     * @Description: 根据卖场数据赋值价差流程行项目表
     * @Author: yangmingrui
     * @Date: 2024-3-17 15:45:42
     * @param: head 对账批次抬头
     * @param: mktData 卖场数据
     * @return: cn.wilmar.diff.api.domain.DiffFormSpreadBatch
     */
    public static DiffFormSpreadBatch assignPriceDiffByMkt(AcrcFormBatchHead head, AcrcFormMarketData mktData) {
        DiffFormSpreadBatch item = new DiffFormSpreadBatch();
        //序号
        item.setId(null);
        //业务单号
        item.setBusinessId(null);
        //对账批次号
        item.setBatchNo(head.getBatchNo());
        //对账批次ID
        item.setBatchId(mktData.getId());
        //数据类型, notes = "0-我方数据，1-卖场数据
        item.setDataType(1);
        //分组编码
        item.setGroupNo(mktData.getGroupNo());
        //分组号
        item.setGroupId(null);
        //系统发票
        item.setSysInvoice(null);
        //发票行项目
        item.setInvoiceItem(null);
        //开票类型
        item.setInvoiceType(null);
        //商联流水号
        item.setSlNo(mktData.getSlNo());
        //匹配key
        item.setMtchKey(null);
        //匹配状态：w-未匹配(null);s-已匹配，e-已取消
        item.setMatchState(mktData.getSourceType());
        //差异数量
        item.setDiffAmt(mktData.getDiffAmt());
        //客户代码（售达方）
        item.setCust(mktData.getSaleTo());
        //客户名称
        item.setCustTxt(mktData.getSaleToTxt());
        //送达方
        item.setSendTo(mktData.getSendTo());
        //送达方名称
        item.setSendToTxt(mktData.getSendToTxt());
        //门店
        item.setStore(mktData.getStore());
        //客户采购订单号
        item.setPoNo(mktData.getPoNo());
        //客户新采购订单号
        item.setNewPoNo(null);
        //销售订单
        item.setSalesOrder(mktData.getSalesOrder());
        //提单号
        item.setBolNo(mktData.getBolNo());
        //提单行项目号
        item.setBolNoItem(null);
        //收货号
        item.setMrNo(mktData.getMrNo());
        //单据编号，结算单号
        item.setDocNo(mktData.getDocNo());
        //物料
        item.setMrtl(mktData.getMrtl());
        //物料描述
        item.setMrtlTxt(mktData.getMrtlTxt());
        //商品编码
        item.setGoods(mktData.getGoods());
        //条码号
        item.setBarCode(mktData.getBarCode());
        //销售单位
        item.setSalesUnit(null);
        //销售数量
        item.setSalesAmt(null);
        //规格
        item.setSpec(null);
        //吨数
        item.setTonAmt(null);
        //重量单位
        item.setUnit(null);
        //税率
        item.setTax(NumberUtil.toBigDecimal(mktData.getTax()));
        //sap扣点比例
        item.setDeductPoint(mktData.getSapDeductPoint());
        //折扣金额
        item.setDiscountAmount(null);
        //含税单价
        item.setUnitPrice(null);
        //pgi日期
        item.setPgiDate(null);
        //zdf日期
        item.setZdfDate(null);
        //收退货日期
        item.setRrDate(mktData.getRrDate());
        //开票日期
        item.setInvoiceDate(null);
        //折前未税金额
        item.setPriceBefDiscExtax(mktData.getPriceBefDiscExtax());
        //折后未税金额
        item.setPriceAftDiscExtax(mktData.getPriceAftDiscExtax());
        //折前含税金额
        item.setPriceBefDisc(mktData.getPriceBefDisc());
        //折后含税金额
        item.setPriceAftDisc(mktData.getPriceAftDisc());
        //厂商编码
        item.setCscode(null);
        //厂商编码描述
        item.setCstext(null);
        //是否贸易订单：X对应：02-贸易厂编；空时：01-正常厂编
        item.setMydd(null);
        //数量
        item.setDocAmt(null);
        //匹配原因
        item.setMtchReason(mktData.getMtchReason());
        //备注
        item.setComments(mktData.getComments());
        //生产线
        item.setProdLine(null);
        //生产线描述
        item.setProdLineTxt(null);
        //物料中类代码
        item.setMrtlClassCode(null);
        //物料中类
        item.setMrtlClass(null);
        return item;
    }

    /**
     * @MethodName: assignInvoiceDiscByMkt
     * @Description: 给票折费用数据赋值
     * @Author: yangmingrui
     * @Date: 2024/12/16 15:05
     * @param: head
     * @param: mktData
     * @return: cn.wilmar.acrc.domain.DiffFormBillItem
     */
    public static DiffFormBillItem assignInvoiceDiscByMkt(AcrcFormBatchHead head, AcrcFormMarketData mktData) {
        DiffFormBillItem item = new DiffFormBillItem();
        // 序号
        item.setId(null);
        // 业务单号
        item.setBusinessId(null);
        // 行项目序号
        item.setItemIndex(null);
        // 对账批次号
        item.setBatchNo(head.getBatchNo());
        // 商联流水号
        item.setSlNo(mktData.getSlNo());
        // 费用名称
        item.setExpenseName(mktData.getExpenseName());
        // 转换后费用名称
        item.setConvertCostName(null);
        // 修正费用名称
        item.setUpdateCostName(null);
        // 实扣金额合计（折后含税金额）即扣费金额（含税）
        item.setBuckleAmount(mktData.getPriceAftDisc());
        //扣费金额（不含税）
        item.setBuckleAmountNoTax(mktData.getPriceAftDiscExtax());
        // 实扣金额:对账金额
        item.setBatchAmount(getMktAcctAmt(head.getBalanceCompareAmountType(), mktData));
        // 拆分金额
        item.setSplitAmount(null);
        // 扣款类型,默认非错扣
        item.setDeductionType(DiscountConstant.DEDUCTION_TYPE_PROPER_DEDUCTION);
        // 差异承担方,默认我司承担
        item.setBear(DiscountConstant.AR05_DIFF_BEARER_OUR);
        // 税率
        item.setTax(null);
        // 修正税率
        item.setUpateTax(null);
        // 处理方式
        item.setRefundType(null);
        // 是否扣费差异审批
        item.setDiffApprove(true);
        // 扣费差异审批流程号
        item.setDiffApproveBid(null);
        // act单号
        item.setActNo(null);
        // act&cbpa明细编码
        item.setActDetailNo(null);
        // epm报销单号
        item.setEpmBusinessId(null);
        // epm审批状态
        item.setEpmStatus(null);
        // 修正epm单号
        item.setUpdateEpmBid(null);
        // 原因分类
        item.setReasonType(null);
        // 关联企业借贷项单号
        item.setRelatedEnterpriseBid(null);
        // 售达方代码
        item.setSaleTo(mktData.getSaleTo());
        // 售达方名称
        item.setSaleToTxt(mktData.getSaleToTxt());
        // 单据编号/结算单号
        item.setDocNo(mktData.getDocNo());
        // 费用产线
        item.setCostProdLine(mktData.getProductLine());
        // 物料
        item.setMrtl(mktData.getMrtl());
        // 物料描述
        item.setMrtlTxt(mktData.getMrtlTxt());
        // 费用税率
        item.setCostTax(transferSpecCustTax(mktData.getTax()));
        // 费用单号
        item.setExpenseNo(mktData.getExpenseNo());
        // 备注
        item.setComments(mktData.getComments());
        //合同费用开始日期
        item.setContractStartDate(mktData.getContractStartDate());
        //合同费用截止日期
        item.setContractEndDate(mktData.getContractEndDate());
        //原始费用区间是否为空
        if (null == mktData.getContractStartDate() && null == mktData.getContractEndDate()) {
            item.setPeriodEmptyFlag(1);
        }
        //冲销金额是否正确
        item.setOffsetAmountCorrect(false);
        //是否卖场一次性扣除,默认否
        item.setMarketOnceDeduction(0);
        //数据处理类型：1-待确认；0-已取消
        item.setDataHandleType(null);
        //拆分原始行
        item.setSplitOriginalIndex(null);
        //业务原因
        item.setBusiReason(null);
        //业务原因描述
        item.setBusiReasonTxt(null);
        //sap订单原因
        item.setOrderReason(null);
        //sap订单原因描述
        item.setOrderReasonTxt(null);
        //取消数据状态：0-待更新，1-已更新
        item.setCancelStatus(null);
        // 分组号
        item.setGroupNo(mktData.getGroupNo());
        return item;
    }

    /**
     * @MethodName: assignCompareDetailFromMkt
     * @Description: 将卖场数据转成对比明细数据
     * @Author: yangmingrui
     * @Date: 2024/1/26 15:06
     * @param: bean
     * @return: cn.wilmar.acrc.domain.dto.CompareDataDetailDTO
     */
    public static CompareDataDetailDTO assignCompareDetailFromMkt(AcrcFormMarketData bean) {
        CompareDataDetailDTO compareDataDetailDTO = new CompareDataDetailDTO();
        compareDataDetailDTO.setMktQuantityInBox(NumberUtil.nullToZero(bean.getAmtInbox()));// 计算箱数
        compareDataDetailDTO.setMktMinUnitNum(bean.getMinUnitNum());//最小包装单位数量
        compareDataDetailDTO.setMktPriceAftDisc(NumberUtil.nullToZero(bean.getPriceAftDisc()));// 折后金额（含税）
        compareDataDetailDTO.setMktPriceBefDisc(NumberUtil.nullToZero(bean.getPriceBefDisc()));// 折后金额（未税）
        compareDataDetailDTO.setMktPriceAftDiscExtax(NumberUtil.nullToZero(bean.getPriceAftDiscExtax()));// 折前金额（含税）
        compareDataDetailDTO.setMktPriceBefDiscExtax(NumberUtil.nullToZero(bean.getPriceBefDiscExtax()));// 折前金额（未税）
        compareDataDetailDTO.setMktPo(bean.getPoNo());//卖场采购订单号
        compareDataDetailDTO.setMktTax(bean.getTax());//卖场税率
        compareDataDetailDTO.setId(bean.getId());//行项目id
        compareDataDetailDTO.setDataType(AcrcConstant.ACCT_DATA_TYPE_MARKET);
        compareDataDetailDTO.setMktAcctNum(bean.getAcctNum());
        return compareDataDetailDTO;
    }

    /**
     * @MethodName: assignCompareDetailFromSap
     * @Description: 将我司SAP数据转成对比明细数据
     * @Author: yangmingrui
     * @Date: 2024/1/26 15:07
     * @param: balanceNumType
     * @param: bean
     * @return: cn.wilmar.acrc.domain.dto.CompareDataDetailDTO
     */
    public static CompareDataDetailDTO assignCompareDetailFromSap(String balanceNumType, AcrcFormSapData bean) {
        CompareDataDetailDTO compareDataDetailDTO = new CompareDataDetailDTO();
        compareDataDetailDTO.setSapPriceAftDisc(NumberUtil.nullToZero(bean.getPriceAftDisc()));// 折后金额（含税）
        compareDataDetailDTO.setSapPriceBefDisc(NumberUtil.nullToZero(bean.getPriceBefDisc()));// 折后金额（未税）
        compareDataDetailDTO.setSapPriceAftDiscExtax(NumberUtil.nullToZero(bean.getPriceAftDiscExtax()));// 折前金额（含税）
        compareDataDetailDTO.setSapPriceBefDiscExtax(NumberUtil.nullToZero(bean.getPriceBefDiscExtax()));// 折前金额（未税）
        compareDataDetailDTO.setSapBoxNum(NumberUtil.nullToZero(bean.getBoxNum()));//箱数
        compareDataDetailDTO.setSapTonNum(NumberUtil.nullToZero(bean.getTonNum()));//吨数
        compareDataDetailDTO.setSapMinUnitNum(NumberUtil.nullToZero(bean.getMinUnitNum()));//最小单位数量
        compareDataDetailDTO.setSapBolUnitNum(NumberUtil.nullToZero(bean.getBolUnitNum()));//提单单位数量
        compareDataDetailDTO.setSapPo(bean.getPoNo());//采购订单号
        compareDataDetailDTO.setSapNewPoNo(bean.getNewPoNo());//新采购订单号
        compareDataDetailDTO.setSapTax(NumberUtil.nullToZero(bean.getTax()));//税率
        compareDataDetailDTO.setId(bean.getId());//行项目id
        compareDataDetailDTO.setDataType(AcrcConstant.ACCT_DATA_TYPE_SAP);
        compareDataDetailDTO.setSalesUnit(bean.getSalesUnit());
        compareDataDetailDTO.setSapSalesAmt(NumberUtil.nullToZero(bean.getSalesAmt()));
        compareDataDetailDTO.setSapAcctNum(NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceNumType, bean)));
        /*
         * 判断当前数据是否理货：1和2为未理货
         * 1、PGI状态为A-未PGI
         * 2、PGI状态为C且开票状态为A-未ZDF
         * 3、开票状态为C-已ZDF
         */
        String tallyState = BatchFormUtils.getTallyState(bean);
        compareDataDetailDTO.setTallyState(tallyState);
        return compareDataDetailDTO;
    }

    /**
     * @MethodName: assignQuanDiffHead
     * @Description: 无法匹配流程表头赋值
     * @Author: yangmingrui
     * @Date: 2024/1/26 17:09
     * @param: head
     * @return: cn.wilmar.diff.api.domain.DiffFormBatchHead
     */
    public static DiffFormBatchHead assignQuanDiffHead(AcrcFormBatchHead head) {
        DiffFormBatchHead quanDiffHead = new DiffFormBatchHead();
        quanDiffHead.setId(null);
        quanDiffHead.setBusinessId(null);
        quanDiffHead.setBatchNo(head.getBatchNo());
        quanDiffHead.setSalesOrg(head.getSalesOrg());
        quanDiffHead.setSalesOrgTxt(head.getSalesOrgTxt());
        quanDiffHead.setBu(head.getBu());
        quanDiffHead.setBuTxt(head.getBuTxt());
        quanDiffHead.setCust(head.getCust());
        quanDiffHead.setCustTxt(head.getCustTxt());
        quanDiffHead.setGrp(head.getGrp());
        quanDiffHead.setGrpTxt(head.getGrp());
        quanDiffHead.setSys(head.getSys());
        quanDiffHead.setSysTxt(head.getSysTxt());
        quanDiffHead.setBalanceAccountRule(head.getBalanceAccountRule());
        quanDiffHead.setBalanceAccountRuleTxt(null);
        quanDiffHead.setBalanceAmountType(head.getBalanceCompareAmountType());
        quanDiffHead.setIsCompareAmount(head.getBalanceCompareNumberType());
        quanDiffHead.setKvgr3(null);
        quanDiffHead.setBzirk(null);
        quanDiffHead.setVirtualVkorg(null);//TODO 一个虚拟销售组织发起一个
        quanDiffHead.setAdvance(head.getPreInvoice());
        quanDiffHead.setTotalDiff(null);
        quanDiffHead.setTotalDiffLow(null);
        quanDiffHead.setTotalDiffLowNotail(null);
        quanDiffHead.setTotalDiffSotime(null);
        quanDiffHead.setTotalDiffReturn(null);
        quanDiffHead.setTotalDiffErrOrder(null);
        quanDiffHead.setTotalDiffErrPrice(null);
        quanDiffHead.setTotalDiffLowNotailNks(null);
        quanDiffHead.setTotalAmountKs(null);
        quanDiffHead.setDisplayDiscount(head.getDisplayDiscount());
        return quanDiffHead;
    }

    /**
     * @MethodName: setSapData
     * @Description: 设置SAP我司数据字段
     * @Author: yangmingrui
     * @Date: 2024/3/8 13:23
     * @param: list 我司数据
     * @param: hasInvoice 是有有发票信息
     * @param: sapDataConvertVO
     */
    public static void setSapData(List<AcrcFormSapData> list, boolean hasInvoice, SapDataConvertVO sapDataConvertVO) {
        AcrcFormSapData sapData = new AcrcFormSapData();
        //获取相关信息
        List<MdmSapInvoiceHead> invoiceHeadList = sapDataConvertVO.getInvoiceHeadList();
        MdmSapInvoiceItem invoiceItem = sapDataConvertVO.getInvoiceItem();
        // #4968 我司数据从销售订单取值的变为从系统发票取值
        List<MdmSapInvoiceCond> invoiceCondList = sapDataConvertVO.getInvoiceCondList();
        MdmSapDelvoItem delvoItem = sapDataConvertVO.getDelvoItem();
        List<MdmSapSoHead> soHeadList = sapDataConvertVO.getSoHeadList();
        List<MdmSapSoItemCond> soItemCondList = sapDataConvertVO.getSoItemCondList();
        List<MdmSapSoItem> soItemList = sapDataConvertVO.getSoItemList();
        List<MdmSapDelvoHead> delvoHeadList = sapDataConvertVO.getDelvoHeadList();
        List<MdmSapDelvoHeadTxt> delvoHeadTxtList = sapDataConvertVO.getDelvoHeadTxtList();
        List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList = sapDataConvertVO.getDelvoHeadTxtDetailList();
        List<MdmSapDelvoItemTxt> delvoItemTxtList = sapDataConvertVO.getDelvoItemTxtList();
        List<MdmSapDelvoPart> delvoPartList = sapDataConvertVO.getDelvoPartList();
        Map<String, List<MdmSapDelvoItem>> zdfToItemMap = sapDataConvertVO.getZdfToItemMap();
        Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap = sapDataConvertVO.getZdfInvoiceItemMap();

        if (hasInvoice) {
            //设置我方数据系统发票相关字段
            // #4968 我司数据从销售订单取值的变为从系统发票取值
            setSapDataByInvoice(sapData, invoiceHeadList, invoiceItem, invoiceCondList);
        }
        //设置我方数据销售订单相关字段
        // #4968 我司数据从销售订单取值的变为从系统发票取值
        setSapDataBySO(sapData, delvoItem, soHeadList, soItemList, soItemCondList);
        //设置我方数据提单相关字段
        setSapDataByDelvoHeadInfo(sapData, delvoHeadList, delvoHeadTxtList, delvoHeadTxtDetailList, delvoItem);
        setSapDataByDelvoItemInfo(sapData, delvoItem, delvoItemTxtList, delvoPartList);
        //设置ZDF字段
        setSapDataZdfInfo(sapData, delvoItem, zdfToItemMap, zdfInvoiceItemMap, invoiceHeadList);
        //其他计算字段
        setSapDataCalcField(sapData, sapDataConvertVO);

        list.add(sapData);
    }

    /**
     * @MethodName: setSapDataByInvoice
     * @Description: 通过发票设置SAP数据
     * @Author: yangmingrui
     * @Date: 2024/2/28 11:36
     * @param: sapData 我司数据
     * @param: headList 系统发票抬头信息
     * @param: item 系统发票行项目信息
     */
    public static void setSapDataByInvoice(AcrcFormSapData sapData, List<MdmSapInvoiceHead> headList, MdmSapInvoiceItem item, List<MdmSapInvoiceCond> invoiceCondList) {
        String sysInvoice = item.getInvoice();
        MdmSapInvoiceHead head = headList.stream().filter(o -> StringUtils.equals(sysInvoice, o.getVbeln())).findFirst().orElse(new MdmSapInvoiceHead());
        sapData.setSysInvoice(sysInvoice);
        sapData.setInvoiceItem(item.getPosnr());
        sapData.setCrcy(head.getWaerk());
        sapData.setCrcyTxt(head.getWaerk());
        sapData.setInvoiceDate(head.getFkdat());
        sapData.setInvoiceType(head.getFkart());
        sapData.setInvoicedNum(item.getFkimg());
        sapData.setZdfDate(head.getFkdat());
        // #4968 我司数据从销售订单取值的变为从系统发票取值
        String key = sapData.getSysInvoice() + AcrcConstant.STR_CONNECTOR + sapData.getInvoiceItem();
        //获取定价信息
        Map<String, List<MdmSapInvoiceCond>> map = invoiceCondList.stream().collect(
                Collectors.groupingBy(x -> x.getVbeln() + AcrcConstant.STR_CONNECTOR + x.getKposn()));
        invoiceCondList = CollUtil.isNotEmpty(map.get(key)) ? map.get(key) : new ArrayList<>();
        if (CollUtil.isNotEmpty(invoiceCondList)) {
            //价格取ZSGSD013~KBETR 条件是KSCHL="PRYX"
            BigDecimal zpryx = invoiceCondList.stream().filter(bean -> AcrcConstant.ZPRYX_FILTER.equals(
                    bean.getKschl())).findFirst().map(MdmSapInvoiceCond::getKbetr).orElse(BigDecimal.ZERO);

            //税率根据订单取每行的 ZSGSD013-KSCHL='MWSI' 取 KBETR/10
            BigDecimal tmp = invoiceCondList.stream().filter(
                    bean -> AcrcConstant.TAX_FILTER.equals(bean.getKschl())
            ).findFirst().map(MdmSapInvoiceCond::getKbetr).orElse(BigDecimal.ZERO);
            BigDecimal tax = NumberUtil.div(tmp, new BigDecimal(10), 4, RoundingMode.HALF_UP);
            sapData.setZpryx(zpryx);
            sapData.setTax(tax);
        }
    }

    /**
     * @MethodName: setSapDataBySO
     * @Description: 通过销售订单设置SAP数据
     * @Author: yangmingrui
     * @Date: 2024/2/28 11:27
     * @param: sapData 我司数据
     * @param: delvoItem 提单行项目信息
     * @param: soHeadList 销售订单抬头list
     * @param: itemCondList 销售订单定价信息
     */
    public static void setSapDataBySO(AcrcFormSapData sapData, MdmSapDelvoItem delvoItem,
                                      List<MdmSapSoHead> soHeadList, List<MdmSapSoItem> soItemList,
                                      List<MdmSapSoItemCond> itemCondList) {
        String soNo = delvoItem.getVgbel();
        String soItemNo = delvoItem.getVgpos();
        String key = soNo + AcrcConstant.STR_CONNECTOR + soItemNo;
        //销售订单抬头信息
        MdmSapSoHead head = soHeadList.stream().filter(o -> StringUtils.equals(
                soNo, o.getVbeln())).findFirst().orElse(new MdmSapSoHead());
        //销售订单行项目信息
        MdmSapSoItem soItem = soItemList.stream().filter(o -> StringUtils.equals(
                soNo, o.getVbeln()) && StringUtils.equals(soItemNo, o.getPosnr())).findFirst().orElse(new MdmSapSoItem());
        //获取销售订单定价信息
        Map<String, List<MdmSapSoItemCond>> map = itemCondList.stream().collect(
                Collectors.groupingBy(x -> x.getVbeln() + AcrcConstant.STR_CONNECTOR + x.getKposn()));
        itemCondList = CollUtil.isNotEmpty(map.get(key)) ? map.get(key) : new ArrayList<>();

        sapData.setCscode(head.getCscode());
        sapData.setCstext(head.getCstext());
        sapData.setMydd(head.getMydd());
        sapData.setRecipientPo(head.getPurchNoS());
        //价格取ZSGSD013~KBETR 条件是KSCHL="PRYX"
        // #4968 我司数据从销售订单取值的变为从系统发票取值
        if (sapData.getZpryx() == null) {
            BigDecimal zpryx = itemCondList.stream().filter(bean -> AcrcConstant.ZPRYX_FILTER.equals(
                    bean.getKschl())).findFirst().map(MdmSapSoItemCond::getKbetr).orElse(BigDecimal.ZERO);
            sapData.setZpryx(zpryx);
        }
        sapData.setProdLine(head.getSpart());
        sapData.setProdLineTxt(head.getSpartTxt());
        sapData.setOrderChannel(head.getVtweg());
        sapData.setOrderChannelTxt(head.getVtwegTxt());
        //税率根据订单取每行的 ZSGSD013-KSCHL='MWSI' 取 KBETR/10
        // #4968 我司数据从销售订单取值的变为从系统发票取值
        if (sapData.getTax() == null) {
            BigDecimal tmp = itemCondList.stream().filter(
                    bean -> AcrcConstant.TAX_FILTER.equals(bean.getKschl())
            ).findFirst().map(MdmSapSoItemCond::getKbetr).orElse(BigDecimal.ZERO);
            BigDecimal tax = NumberUtil.div(tmp, new BigDecimal(10), 4, RoundingMode.HALF_UP);
            sapData.setTax(tax);
        }
        sapData.setShipType(head.getVsart());
        sapData.setShipCond(head.getVsbed());
        sapData.setIncoterms1(head.getInco1());
        sapData.setPriceGrp(head.getKonda());
        sapData.setPlant(soItem.getWerks());
        sapData.setSoPrice(null);
        sapData.setGoods(soItem.getEmpst());
        sapData.setOrderType(head.getAuart());
        //参照的系统发票信息
        sapData.setRefSysInvoice(soItem.getVgbel());
        sapData.setRefInvoiceItem(soItem.getVgpos());
    }

    /**
     * @MethodName: setSapDataByDelvoHeadInfo
     * @Description: 通过提单抬头信息设置SAP数据
     * @Author: yangmingrui
     * @Date: 2024/2/27 11:29
     * @param: sapData 我司数据
     * @param: headList 提单抬头信息
     * @param: headTxtList 提单抬头文本信息
     * @param: headTxtDeList 提单抬头文本明细信息
     * @param: item 提单行项目
     */
    public static void setSapDataByDelvoHeadInfo(AcrcFormSapData sapData, List<MdmSapDelvoHead> headList,
                                                 List<MdmSapDelvoHeadTxt> headTxtList, List<MdmSapDelvoHeadTxtDetail> headTxtDeList,
                                                 MdmSapDelvoItem item) {
        String vbeln = item.getVbeln();
        MdmSapDelvoHead head = headList.stream().filter(o -> StringUtils.equals(
                vbeln, o.getVbeln())).findFirst().orElse(new MdmSapDelvoHead());
        sapData.setBolNo(head.getVbeln());
        sapData.setBolItemNo(item.getPosnr());
        sapData.setCreditArea(head.getKkber());
        sapData.setCreditAreaTxt(head.getKkberTxt());
        //headTxtList过滤TDID='YBZH'的，然后取过滤后第一条的vbeln,tdid,tdspras，再用vbeln,tdid,tdspras过滤headTxtDeList，取第一条的TDFORMAT
        String tdid = headTxtList.stream().filter(bean -> vbeln.equals(
                bean.getVbeln()) && AcrcConstant.HEAD_TEXT_FILTER.equals(
                bean.getTdid())).findFirst().map(MdmSapDelvoHeadTxt::getTdid).orElse(AcrcConstant.EMPTY_STRING);
        String tdspras = headTxtList.stream().filter(bean -> vbeln.equals(
                        bean.getVbeln()) && AcrcConstant.HEAD_TEXT_FILTER.equals(bean.getTdid())).findFirst()
                .map(MdmSapDelvoHeadTxt::getTdspras).orElse(AcrcConstant.EMPTY_STRING);
        String tdformat = headTxtDeList.stream().filter(bean -> vbeln.equals(
                        bean.getVbeln()) && tdid.equals(bean.getTdid()) && tdspras.equals(bean.getTdspras())).findFirst()
                .map(MdmSapDelvoHeadTxtDetail::getTdformat).orElse(AcrcConstant.EMPTY_STRING);
        sapData.setHeadTxt(tdformat);
        sapData.setMrtl(item.getMatnr());
        sapData.setMrtlClass(item.getXilei());
        sapData.setMrtlClassCode(item.getXilei());
        sapData.setMrtlTxt(item.getArktx());
        sapData.setPgiDate(head.getWadatIst());
        sapData.setPoNo(item.getBstkd());
        //新采购订单号：据提单号找提单抬头中TDID=Z010的TEXT_HEAD
        String newPoNo = headTxtList.stream().filter(bean -> vbeln.equals(bean.getVbeln())
                        && AcrcConstant.NEW_PO_FILTER.equals(bean.getTdid())).findFirst()
                .map(MdmSapDelvoHeadTxt::getTextHead).orElse(AcrcConstant.EMPTY_STRING);
        sapData.setNewPoNo(newPoNo);
        sapData.setSaleChannel(item.getVtweg());
        sapData.setSaleChannelTxt(item.getVtwegTxt());
        sapData.setSalesAmt(item.getLfimg());
        sapData.setSalesOrder(item.getVgbel());
        sapData.setSalesOrderItem(item.getVgpos());
        sapData.setSalesOrg(head.getVkorg());
        sapData.setSalesUnit(item.getVrkme());
        sapData.setUnit(item.getMeins());
        sapData.setZzsys(head.getZzsys());
        sapData.setPgiState(head.getWbstk());
        sapData.setBlCreateDate(head.getErdat());
        sapData.setShippingPoint(head.getVstel());
        sapData.setShippingPointTxt(head.getVstelTxt());
        sapData.setTallyPlant(item.getWerks());
        sapData.setTallyPlantTxt(item.getWerksTxt());
        sapData.setInvoiceState(head.getGbstk());
        //提单类型
        sapData.setLfart(head.getLfart());

        String headRemark = headTxtList.stream().filter(bean -> vbeln.equals(bean.getVbeln())
                        && AcrcConstant.HEAD_REMARK_FILTER.equals(bean.getTdid())).findFirst()
                .map(MdmSapDelvoHeadTxt::getTextHead).orElse(AcrcConstant.EMPTY_STRING);
        sapData.setDelvoRemark(headRemark);
    }

    /**
     * @MethodName: setSapDataByDelvoItemInfo
     * @Description: 通过提单行信息设置SAP数据
     * @Author: yangmingrui
     * @Date: 2024/2/27 17:16
     * @param: sapData 我司数据
     * @param: item 提单行项目
     * @param: itemTxtList 提单行项目文本信息
     * @param: partList 提单合作伙伴信息
     */
    public static void setSapDataByDelvoItemInfo(AcrcFormSapData sapData, MdmSapDelvoItem item,
                                                 List<MdmSapDelvoItemTxt> itemTxtList, List<MdmSapDelvoPart> partList) {
        //过滤partList PARVW=“AG”的取第一条的PARID
        String vbeln = item.getVbeln();
        String posnr = item.getPosnr();
        String saleTo = partList.stream().filter(
                bean -> StringUtils.equals(vbeln, bean.getVbeln()) && AcrcConstant.SALES_TO_FILTER.equals(
                        bean.getParvw())).findFirst().map(
                MdmSapDelvoPart::getParid).orElse(AcrcConstant.EMPTY_STRING);
        //过滤partList PARVW=“AG”的取第一条的NAME1+NAME2作为saleToTxt
        String saleToTxt = partList.stream().filter(
                        bean -> StringUtils.equals(vbeln, bean.getVbeln()) && AcrcConstant.SALES_TO_FILTER.equals(
                                bean.getParvw())).findFirst().map(
                        part -> part.getName1() + StringUtils.defaultIfEmpty(part.getName2(), AcrcConstant.EMPTY_STRING))
                .orElse(AcrcConstant.EMPTY_STRING);
        sapData.setSaleTo(saleTo);
        sapData.setSaleToTxt(saleToTxt);
        //过滤itemTxtList TDID=“ZACL”的取第一条的TEXT_ITEM
        String mrNo = itemTxtList.stream().filter(
                bean -> StringUtils.equals(vbeln, bean.getVbeln()) && StringUtils.equals(posnr, bean.getPosnr())
                        && AcrcConstant.MR_NO_FILTER.equals(bean.getTdid())).findFirst().map(
                MdmSapDelvoItemTxt::getTextItem).orElse(AcrcConstant.EMPTY_STRING);
        sapData.setMrNo(mrNo);
        String sendTo = partList.stream().filter(
                bean -> StringUtils.equals(vbeln, bean.getVbeln()) && AcrcConstant.SEND_TO_FILTER.equals(
                        bean.getParvw())).findFirst().map(
                MdmSapDelvoPart::getParid).orElse(AcrcConstant.EMPTY_STRING);
        String sendToTxt = partList.stream().filter(
                        bean -> StringUtils.equals(vbeln, bean.getVbeln()) && AcrcConstant.SEND_TO_FILTER.equals(
                                bean.getParvw())).findFirst().map(
                        part -> part.getName1() + StringUtils.defaultIfEmpty(part.getName2(), AcrcConstant.EMPTY_STRING))
                .orElse(AcrcConstant.EMPTY_STRING);
        sapData.setSendTo(sendTo);
        sapData.setSendToTxt(sendToTxt);
        //规格：ZSGSD005-GROES
        sapData.setSpec(item.getGroes());
        sapData.setUecha(item.getUecha());
        sapData.setCharg(item.getCharg());

        //送货地址PARVW=ZW的REGION_TXT+CITY1+CITY2+STR_SUPPL1+STREET
        if (CollUtil.isNotEmpty(partList)) {
            if (partList.stream().anyMatch(bean -> StringUtils.equals(vbeln, bean.getVbeln())
                    && StringUtils.equals(bean.getParvw(), AcrcConstant.SHIPPING_ADDRESS_FILTER))) {
                MdmSapDelvoPart addressInfo = partList.stream().filter(bean -> StringUtils.equals(vbeln, bean.getVbeln())
                        && StringUtils.equals(bean.getParvw(), AcrcConstant.SHIPPING_ADDRESS_FILTER)).toList().getFirst();
                String regionTxt = StringUtils.isNotEmpty(addressInfo.getRegionTxt()) ? addressInfo.getRegionTxt() : AcrcConstant.EMPTY_STRING;
                String city1 = StringUtils.isNotEmpty(addressInfo.getCity1()) ? addressInfo.getCity1() : AcrcConstant.EMPTY_STRING;
                String city2 = StringUtils.isNotEmpty(addressInfo.getCity2()) ? addressInfo.getCity2() : AcrcConstant.EMPTY_STRING;
                String strSuppl1 = StringUtils.isNotEmpty(addressInfo.getStrSuppl1()) ? addressInfo.getStrSuppl1() : AcrcConstant.EMPTY_STRING;
                String street = StringUtils.isNotEmpty(addressInfo.getStreet()) ? addressInfo.getStreet() : AcrcConstant.EMPTY_STRING;
                String shippingAddress = String.join(AcrcConstant.EMPTY_STRING, regionTxt, city1, city2, strSuppl1, street);
                sapData.setShippingAddr(shippingAddress);
            }
        }
    }

    /**
     * @MethodName: setSapDataZdfInfo
     * @Description: 设置SAP数据ZDF字段信息
     * @Author: yangmingrui
     * @Date: 2024/3/8 11:22
     * @param: sapData 我是数据
     * @param: item 提单行项目
     * @param: zdfToItemMap 调整单行项目信息
     * @param: zdfInvoiceItemMap 调整单系统发票信息
     */
    public static void setSapDataZdfInfo(AcrcFormSapData sapData, MdmSapDelvoItem item,
                                         Map<String, List<MdmSapDelvoItem>> zdfToItemMap,
                                         Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap,
                                         List<MdmSapInvoiceHead> headList) {
        //提单的zdf信息需要根据提单行项目中批次=原提单，行号=原行号，找出zdf的提单，然后再找到系统发票，取系统发票的日期，金额，数量
        String vbeln = item.getVbeln();
        String posnr = item.getPosnr();
        String key = vbeln + AcrcConstant.STR_CONNECTOR + posnr;
        List<MdmSapDelvoItem> zdfToItemList = zdfToItemMap.get(key);
        if (CollUtil.isNotEmpty(zdfToItemList)) {
            MdmSapDelvoItem zdfToItem = zdfToItemList.getFirst();
            String zdfVbeln = zdfToItem.getVbeln();
            String zdfPosnr = zdfToItem.getPosnr();
            String zdfKey = zdfVbeln + AcrcConstant.STR_CONNECTOR + zdfPosnr;
            List<MdmSapInvoiceItem> zdfInvoiceItemList = zdfInvoiceItemMap.get(zdfKey);
            if (CollUtil.isNotEmpty(zdfInvoiceItemList)) {
                MdmSapInvoiceItem zdfInvoiceItem = zdfInvoiceItemList.getFirst();
                String sysInvoice = zdfInvoiceItem.getInvoice();
                MdmSapInvoiceHead head = headList.stream().filter(
                        o -> StringUtils.equals(sysInvoice, o.getVbeln())).findFirst().orElse(new MdmSapInvoiceHead());
                sapData.setZdfDate(head.getFkdat());
                sapData.setZdfPrice(zdfInvoiceItem.getKzwi1());
                sapData.setZdfNum(zdfInvoiceItem.getFkimg());
            }
        }
    }

    /**
     * @MethodName: setSapDataCalcField
     * @Description: 设置SAP数据计算字段
     * @Author: yangmingrui
     * @Date: 2024/2/28 11:46
     * @param: sapData 我司数据
     * @param: sapDataConvertVO
     */
    public static void setSapDataCalcField(AcrcFormSapData sapData, SapDataConvertVO sapDataConvertVO) {
        //对账规则
        AcrcRuleForm ruleForm = sapDataConvertVO.getRuleForm();
        sapData.setSalesOrgTxt(ruleForm.getSalesOrgTxt());
        sapData.setBu(ruleForm.getBu());
        sapData.setBuTxt(ruleForm.getBuTxt());
        //SAP扣点比例:订单行项目条件类型是'Y602','K602','Y603','K603' KBETR值/10 后合计,取绝对值
        // #4968 我司数据从销售订单取值的变为从系统发票取值 #5224 如果没有系统发票定价数据，从销售订单的定价数据中取值
        List<MdmSapSoItemCond> soItemCondList = sapDataConvertVO.getSoItemCondList();
        List<MdmSapInvoiceCond> invoiceCondList = sapDataConvertVO.getInvoiceCondList();
        // 系统发票号和发票行项目号
        String sysInvoice = sapData.getSysInvoice();
        String invoiceItem = sapData.getInvoiceItem();
        if (CollUtil.isNotEmpty(invoiceCondList) && invoiceCondList.stream()
                .anyMatch(obj -> StringUtils.equals(sysInvoice, obj.getVbeln()) && StringUtils.equals(invoiceItem, obj.getKposn()))) {
            BigDecimal tmpAmt = invoiceCondList.stream().filter(
                            obj -> StringUtils.equals(sysInvoice, obj.getVbeln())
                                    && StringUtils.equals(invoiceItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y602)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K602)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y603)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K603))
                    )
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sapDeductPoint = NumberUtil.div(tmpAmt, new BigDecimal(10), 4, RoundingMode.HALF_UP);
            sapData.setSapDeductPoint(NumberUtil.nullToZero(sapDeductPoint).abs());

            //在凭证中的条件单位
            String kmein = invoiceCondList.stream()
                    .filter(obj -> StringUtils.equals(sysInvoice, obj.getVbeln())
                            && StringUtils.equals(invoiceItem, obj.getKposn())
                            && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                            || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .findFirst()
                    .map(MdmSapInvoiceCond::getKmein)
                    .orElse(null);

            sapData.setKmein(kmein);

            String salesUnit = sapData.getSalesUnit();
            Map<String, List<MdmSapMaterialUnit>> matUnitMap = sapDataConvertVO.getMatUnitMap();
            List<MdmSapMaterialUnit> matUnitList = ObjectUtil.isNotEmpty(matUnitMap) ? matUnitMap.get(sapData.getMrtl()) : new ArrayList<>();
            BigDecimal convertFactor = BatchFormUtils.getPriceDiffConvertFactor(kmein, salesUnit, matUnitList);

            //折扣金额:订单行项目条件类型是 K605 和 Y605 的金额（kbetr*销售数量）合计的绝对值
            //还需要乘以折扣金额单位对销售单位的转换系数
            BigDecimal tmpAmt2 = invoiceCondList.stream().filter(
                            obj -> StringUtils.equals(sysInvoice, obj.getVbeln())
                                    && StringUtils.equals(invoiceItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal saleAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
            BigDecimal discountAmt = NumberUtil.round(NumberUtil.mul(NumberUtil.nullToZero(tmpAmt2), saleAmt, convertFactor), 4);
            sapData.setDiscountAmount(discountAmt.abs());

            //订单行项目条件类型是 K605 和 Y605 的金额（kbetr）合计的
            BigDecimal kbetr = invoiceCondList.stream().filter(
                            obj -> StringUtils.equals(sysInvoice, obj.getVbeln())
                                    && StringUtils.equals(invoiceItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            sapData.setKbetr(kbetr);
        } else if (CollUtil.isNotEmpty(soItemCondList)) {
            // 销售订单号
            String salesOrder = sapData.getSalesOrder();
            // 销售订单行项目号
            String salesOrderItem = sapData.getSalesOrderItem();
            BigDecimal tmpAmt = soItemCondList.stream().filter(
                            obj -> StringUtils.equals(salesOrder, obj.getVbeln())
                                    && StringUtils.equals(salesOrderItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y602)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K602)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_Y603)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_POINT_FILTER_K603))
                    )
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sapDeductPoint = NumberUtil.div(tmpAmt, new BigDecimal(10), 4, RoundingMode.HALF_UP);
            sapData.setSapDeductPoint(NumberUtil.nullToZero(sapDeductPoint).abs());

            //在凭证中的条件单位
            String kmein = soItemCondList.stream()
                    .filter(obj -> StringUtils.equals(salesOrder, obj.getVbeln())
                            && StringUtils.equals(salesOrderItem, obj.getKposn())
                            && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                            || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .findFirst()
                    .map(MdmSapSoItemCond::getKmein)
                    .orElse(null);

            sapData.setKmein(kmein);

            String salesUnit = sapData.getSalesUnit();
            Map<String, List<MdmSapMaterialUnit>> matUnitMap = sapDataConvertVO.getMatUnitMap();
            List<MdmSapMaterialUnit> matUnitList = ObjectUtil.isNotEmpty(matUnitMap) ? matUnitMap.get(sapData.getMrtl()) : new ArrayList<>();
            BigDecimal convertFactor = BatchFormUtils.getPriceDiffConvertFactor(kmein, salesUnit, matUnitList);

            //折扣金额:订单行项目条件类型是 K605 和 Y605 的金额（kbetr*销售数量）合计的绝对值
            //还需要乘以折扣金额单位对销售单位的转换系数
            BigDecimal tmpAmt2 = soItemCondList.stream().filter(
                            obj -> StringUtils.equals(salesOrder, obj.getVbeln())
                                    && StringUtils.equals(salesOrderItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal saleAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
            BigDecimal discountAmt = NumberUtil.round(NumberUtil.mul(NumberUtil.nullToZero(tmpAmt2), saleAmt, convertFactor), 4);
            sapData.setDiscountAmount(discountAmt.abs());

            //订单行项目条件类型是 K605 和 Y605 的金额（kbetr）合计的
            BigDecimal kbetr = soItemCondList.stream().filter(
                            obj -> StringUtils.equals(salesOrder, obj.getVbeln())
                                    && StringUtils.equals(salesOrderItem, obj.getKposn())
                                    && (StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_Y605_FILTER)
                                    || StringUtils.equals(obj.getKschl(), AcrcConstant.DISC_AMT_K605_FILTER)))
                    .map(dto -> NumberUtil.nullToZero(dto.getKbetr())).reduce(BigDecimal.ZERO, BigDecimal::add);
            sapData.setKbetr(kbetr);
        }

        MdmSapInvoiceItem inovoiceItem = sapDataConvertVO.getInvoiceItem();
        if (ObjectUtil.isNotEmpty(inovoiceItem)) {
            BigDecimal kzwi1 = NumberUtil.nullToZero(inovoiceItem.getKzwi1());
            BigDecimal kzwi2 = NumberUtil.nullToZero(inovoiceItem.getKzwi2());
            //折后金额（含税）公式：ZSDSG021~KZWI1 系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1(在disposeSalesReturn处理)；
            sapData.setPriceAftDisc(kzwi1);
            //折后金额（未税）公式：ZSDSG021~KZWI1 - ZSDSG021~KZWI2
            sapData.setPriceAftDiscExtax(kzwi1.subtract(kzwi2));
        }

        BigDecimal priceAftDisc = NumberUtil.nullToZero(sapData.getPriceAftDisc());
        BigDecimal priceAftDiscExtax = NumberUtil.nullToZero(sapData.getPriceAftDiscExtax());
        //扣点金额
        BigDecimal discountAmount = NumberUtil.nullToZero(sapData.getDiscountAmount());
        BigDecimal sapDeductPoint = NumberUtil.nullToZero(sapData.getSapDeductPoint());
        BigDecimal dividend = priceAftDisc.abs().add(discountAmount.abs());
//        BigDecimal dividend1 = priceAftDiscExtax.add(discountAmount.abs());
        BigDecimal divisor = BigDecimal.ONE.subtract(
                sapDeductPoint.divide(new BigDecimal(100), 10, RoundingMode.HALF_UP).abs());
        BigDecimal priceBefDisc = BigDecimal.ZERO;
        BigDecimal priceBefDiscExtax = BigDecimal.ZERO;
        if (divisor.compareTo(BigDecimal.ZERO) != 0) {
            priceBefDisc = NumberUtil.div(dividend, divisor, 2, RoundingMode.HALF_UP);
//            priceBefDiscExtax = NumberUtil.div(dividend1, divisor, 4, RoundingMode.HALF_UP);
        }
        //折前金额（含税）公式：【折后金额（含税）+ABS（扣点金额】/（1-ABS(扣点比例/100)）
        sapData.setPriceBefDisc(priceBefDisc);
//        //折前金额（未税）公式：【折后金额（未税）+ABS（扣点金额）】/（1-ABS(扣点比例/100)）
//        sapData.setPriceBefDiscExtax(priceBefDiscExtax);
        //折前金额（未税）公式：折前含税/(1+税率)
        BigDecimal taxRate = NumberUtil.nullToZero(sapData.getTax());
        priceBefDiscExtax = NumberUtil.div(priceBefDisc,
                BigDecimal.ONE.add(NumberUtil.div(taxRate, new BigDecimal("100"))), 2, RoundingMode.HALF_UP);
        sapData.setPriceBefDiscExtax(priceBefDiscExtax);

        BigDecimal invoicedNum = NumberUtil.nullToZero(sapData.getInvoicedNum());
        BigDecimal unitPrice = BigDecimal.ZERO;
        if (invoicedNum.compareTo(BigDecimal.ZERO) != 0 && divisor.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal tmpDivisor = invoicedNum.multiply(divisor);
            unitPrice = priceAftDisc.divide(tmpDivisor, 4, RoundingMode.HALF_UP);
        }
        //含税单价：公式： 折后含税总额 / 开票数量 /（1-ABS(扣点比例/100)），其中折扣就是SAP_DEDUCT_POINT
        sapData.setUnitPrice(unitPrice);

        String xkorg = "";
        Map<String, List<MdmSapXkorg>> xkorgMap = sapDataConvertVO.getXkorgMap();
        String key = sapData.getSalesOrg() +
                AcrcConstant.STR_CONNECTOR + sapData.getSaleTo() + AcrcConstant.STR_CONNECTOR + sapData.getSendTo();

        List<MdmSapXkorg> xkorgList = xkorgMap.get(key);
        if (CollUtil.isNotEmpty(xkorgList)) {
            xkorg = xkorgList.getFirst().getXkorg();
        }
        sapData.setVirtualVkorg(xkorg);

        //外包装单位
        Map<String, String> packUnitMap = sapDataConvertVO.getPackUnitMap();
        sapData.setPackUnit(null != packUnitMap ? packUnitMap.get(sapData.getMrtl()) : null);

        //处理退货
        String invoiceType = sapData.getInvoiceType();
        List<MasterData> negFlagList = sapDataConvertVO.getNegFlagList();
        boolean isNegative = isNegativeNum(invoiceType, negFlagList);
        BatchFormUtils.disposeSalesReturn(sapData, isNegative);
    }

    /**
     * @MethodName: disposeSalesReturn
     * @Description: 处理退货
     * @Author: yangmingrui
     * @Date: 2024/5/11 15:43
     * @param: sapData 我司数据
     * @param: isNegative 是否按负数处理
     */
    public static void disposeSalesReturn(AcrcFormSapData sap, boolean isNegative) {
        /*
         * 如果是退货，金额数量全部取反
         * 退货判断逻辑：
         * 1、提单类型:XX30
         * 2、统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，也要取反,即传入的isNegative
         * 公司性质：1-营销公司；0-工厂
         */
        String lfart = sap.getLfart();
        if ((StringUtils.isNotEmpty(lfart) && StringUtils.endsWith(lfart, AcrcConstant.SALES_RETURN_DELVO_SUFFIX))
                || isNegative) {
            //获取调整提单的金额、数量
            BigDecimal salesAmt = NumberUtil.nullToZero(sap.getSalesAmt());
            BigDecimal priceAftDisc = NumberUtil.nullToZero(sap.getPriceAftDisc());
            BigDecimal priceAftDiscExtax = NumberUtil.nullToZero(sap.getPriceAftDiscExtax());
            BigDecimal pricebefDisc = NumberUtil.nullToZero(sap.getPriceBefDisc());
            BigDecimal pricebefDiscExtax = NumberUtil.nullToZero(sap.getPriceBefDiscExtax());
            BigDecimal tonAmt = NumberUtil.nullToZero(sap.getTonAmt());
            BigDecimal zdfNum = NumberUtil.nullToZero(sap.getZdfNum());
            BigDecimal invoicedNum = NumberUtil.nullToZero(sap.getInvoicedNum());
            BigDecimal boxNum = NumberUtil.nullToZero(sap.getBoxNum());
            BigDecimal tonNum = NumberUtil.nullToZero(sap.getTonNum());
            BigDecimal minUnitNum = NumberUtil.nullToZero(sap.getMinUnitNum());
            BigDecimal bolUnitNum = NumberUtil.nullToZero(sap.getBolUnitNum());

            sap.setSalesAmt(salesAmt.negate());
            sap.setPriceAftDisc(priceAftDisc.negate());
            sap.setPriceAftDiscExtax(priceAftDiscExtax.negate());
            sap.setPriceBefDisc(pricebefDisc.negate());
            sap.setPriceBefDiscExtax(pricebefDiscExtax.negate());
            sap.setTonAmt(tonAmt.negate());
            sap.setZdfNum(zdfNum.negate());
            sap.setInvoicedNum(invoicedNum.negate());
            sap.setBoxNum(boxNum.negate());
            sap.setTonNum(tonNum.negate());
            sap.setMinUnitNum(minUnitNum.negate());
            sap.setBolUnitNum(bolUnitNum.negate());
        }
    }

    /**
     * @MethodName: convertInvoiceBody
     * @Description: 根据对账批次号生成提交或撤销金税开票操作接口信息
     * @Author: yangmingrui
     * @Date: 2024/3/4 11:10
     * @param: batchNo 对账批次号
     * @param: operationType 操作类型
     * @return: cn.wilmar.acrc.domain.SapInvoiceOperationBody
     */
    public static SapInvoiceOperationBody convertInvoiceBody(String batchNo, String operationType) {
        SapInvoiceOperationBody body = null;

        IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
        List<AcrcFormSapData> sapList = sapDataService.queryFormSapDataFromMaster(batchNo, null);
        log.info("convertInvoiceBody body {} = {}", batchNo, CollUtil.isNotEmpty(sapList));
        if (CollUtil.isNotEmpty(sapList)) {
            //因为会有相同发票拆分在不同分组的情况，需要需要按系统发票及发票行项目合并数据
            List<AcrcFormSapData> output = BatchFormUtils.mergeSapData(sapList);
            //如果有调整单，需要查调整单真实的系统发票信息及我司数据信息
//            Map<String, AcrcFormSapData> tzMap = getAdjustDelvoSapInfo(batchNo, output);
            //获取结算单信息
            AcrcFormMarketData stmtInfo = getSettlementInfo(batchNo);
            //给请求参数赋值
            body = new SapInvoiceOperationBody();
            body.setActio(operationType);
            List<SapInvoiceOperationDetail> detailList = new ArrayList<>();
            //删除操作，只传批次号即可
            if (AcrcConstant.INVOICE_OPERATION_TYPE_DEL.equals(operationType)) {
                SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                detail.setDzpcid(batchNo);
                detailList.add(detail);
            } else {
                //提交金税开票操作
                for (AcrcFormSapData sapData : output) {
                    SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                    detail.setVbelnfp(sapData.getSysInvoice());
                    detail.setPosnr(sapData.getInvoiceItem());
                    detail.setVbelntd(sapData.getBolNo());
                    detail.setVbelndd(sapData.getSalesOrder());
                    detail.setVkorg(sapData.getSalesOrg());
                    detail.setZppid(sapData.getMatchNo());
                    detail.setKhname(sapData.getSaleTo());
                    detail.setBstkd(StringUtils.substring(sapData.getPoNo(), 0, 35));
                    detail.setBolnr(StringUtils.substring(sapData.getMrNo(), 0, 35));
                    detail.setZcnewpo(StringUtils.substring(sapData.getNewPoNo(), 0, 35));
                    detail.setMatnr(sapData.getMrtl());
                    detail.setMaktx(sapData.getMrtlTxt());
                    detail.setGroes(sapData.getSpec());
                    detail.setFkimg(NumberUtil.round(sapData.getSalesAmt(), 3));
                    detail.setVrkme(sapData.getSalesUnit());
                    detail.setZhwsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDiscExtax(), 2)));
                    detail.setZhhsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDisc(), 2)));
                    detail.setZdffkje(NumberUtil.toStr(NumberUtil.round(sapData.getZdfPrice(), 2)));
                    detail.setUname(UserConstants.SYS_USER);
                    detail.setDatum(DateUtils.getDate());
                    detail.setTimes("");
//                detail.setDzfs(head.getBalanceAccountRule());
                    detail.setDzpcid(sapData.getBatchNo());
                    detail.setJsd(stmtInfo.getDocNo());
                    detail.setCcpmd(stmtInfo.getStore());
                    detail.setZqhsje(NumberUtil.toStr(NumberUtil.round(stmtInfo.getPriceBefDisc(), 2)));
                    //截取前50位
                    detail.setDbh(StringUtils.substring(stmtInfo.getPoNo(), 0, 50));
//                detail.setZarpo("");//3.0不存在共享维护采购订单号
                    if (1 == NumberUtil.nullToZero(sapData.getIsSplit())) {
                        detail.setZcf("X");
                    }
                    detailList.add(detail);

//                    //如果是调整单和原提单合并一行的， 需要多传一条调整单的真实系统发票和我司数据信息
//                    String dataTypeFlag = sapData.getDataTypeFlag();
//                    if(AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)){
//                        //调整单需要真实提单对应的系统发票及我司数据信息
//                        String zdfBolNo = sapData.getZdfBolNo();
//                        String zdfBolItemNo = sapData.getZdfBolItemNo();
//                        String keyStr = zdfBolNo + AcrcConstant.STR_CONNECTOR + zdfBolItemNo;
//                        String refSysInvoice = sapData.getRefSysInvoice();
//                        String refInvoiceItem = sapData.getRefInvoiceItem();
//                        if(tzMap.containsKey(keyStr) && null != tzMap.get(keyStr)
//                                && StringUtils.isNotEmpty(refSysInvoice) && StringUtils.isNotEmpty(refInvoiceItem)){
//                            SapInvoiceOperationDetail newDetail = new SapInvoiceOperationDetail();
//                            AcrcFormSapData newSapData = tzMap.get(keyStr);
//                            newDetail.setVbelnfp(refSysInvoice);
//                            newDetail.setPosnr(refInvoiceItem);
//                            newDetail.setVbelntd(newSapData.getBolNo());
//                            newDetail.setVbelndd(newSapData.getSalesOrder());
//                            newDetail.setVkorg(newSapData.getSalesOrg());
//                            newDetail.setZppid(newSapData.getMatchNo());
//                            newDetail.setKhname(newSapData.getSaleTo());
//                            newDetail.setBstkd(newSapData.getPoNo());
//                            newDetail.setBolnr(newSapData.getMrNo());
//                            newDetail.setZcnewpo(newSapData.getNewPoNo());
//                            newDetail.setMatnr(newSapData.getMrtl());
//                            newDetail.setMaktx(newSapData.getMrtlTxt());
//                            newDetail.setGroes(newSapData.getSpec());
//                            newDetail.setFkimg(NumberUtil.round(newSapData.getSalesAmt(), 3));
//                            newDetail.setVrkme(newSapData.getSalesUnit());
//                            newDetail.setZhwsje(NumberUtil.toStr(NumberUtil.round(newSapData.getPriceAftDiscExtax(), 2)));
//                            newDetail.setZhhsje(NumberUtil.toStr(NumberUtil.round(newSapData.getPriceAftDisc(), 2)));
//                            newDetail.setZdffkje(NumberUtil.toStr(NumberUtil.round(newSapData.getZdfPrice(), 2)));
//                            newDetail.setUname(UserConstants.SYS_USER);
//                            newDetail.setDatum(DateUtils.getDate());
//                            newDetail.setTimes("");
//                            newDetail.setDzpcid(newSapData.getBatchNo());
//                            newDetail.setJsd(stmtInfo.getDocNo());
//                            newDetail.setCcpmd(stmtInfo.getStore());
//                            newDetail.setZqhsje(NumberUtil.toStr(NumberUtil.round(stmtInfo.getPriceBefDisc(), 2)));
//                            //截取前50位
//                            newDetail.setDbh(StringUtils.substring(stmtInfo.getPoNo(), 0, 50));
//                            newDetail.setZcf(null);//调整单不会拆分，不传拆分标记
//                            detailList.add(newDetail);
//                        }
//                    }
                }
            }

            body.setItMain(detailList);
        }
        return body;
    }

    /**
     * @MethodName: convertInvoiceBody
     * @Description: 根据对账批次号生成提交或撤销金税开票操作接口信息
     * @Author: yangmingrui
     * @Date: 2024/3/4 11:10
     * @param: batchNo 对账批次号
     * @param: operationType 操作类型
     * @return: cn.wilmar.acrc.domain.SapInvoiceOperationBody
     */
    public static SapInvoiceOperationBody convertInvoiceBodyForManualInvoice(String businessId, String operationType) {
        SapInvoiceOperationBody body = null;
        IAcrcManualInvoiceHeadService headService = SpringUtils.getBean(IAcrcManualInvoiceHeadService.class);
        AcrcManualInvoiceHead head = headService.lambdaQuery()
                .eq(AcrcManualInvoiceHead::getBusinessId, businessId)
                .one();
        IAcrcManualInvoiceSapDataService acrcManualInvoiceSapDataService = SpringUtils.getBean(IAcrcManualInvoiceSapDataService.class);
        List<AcrcManualInvoiceSapData> sapList = acrcManualInvoiceSapDataService.lambdaQuery()
                .eq(AcrcManualInvoiceSapData::getHeadId, head.getId())
                .list();
        log.info("convertInvoiceBody body {} = {}", businessId, CollUtil.isNotEmpty(sapList));
        if (CollUtil.isNotEmpty(sapList)) {
            //因为会有相同发票拆分在不同分组的情况，需要需要按系统发票及发票行项目合并数据
            List<AcrcManualInvoiceSapData> output = BatchFormUtils.mergeSapDataForManualInvoice(sapList);
            //获取结算单信息
            AcrcFormMarketData stmtInfo = getSettlementInfoForManualInvoice(head.getId());
            //给请求参数赋值
            body = new SapInvoiceOperationBody();
            body.setActio(operationType);
            List<SapInvoiceOperationDetail> detailList = new ArrayList<>();
            //删除操作，只传批次号即可
            if (AcrcConstant.INVOICE_OPERATION_TYPE_DEL.equals(operationType)) {
                SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                detail.setDzpcid(businessId);
                detailList.add(detail);
            } else {
                //提交金税开票操作
                for (AcrcManualInvoiceSapData sapData : output) {
                    SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                    detail.setVbelnfp(sapData.getSysInvoice());
                    detail.setPosnr(sapData.getInvoiceItem());
                    detail.setVbelntd(sapData.getBolNo());
                    detail.setVbelndd(sapData.getSalesOrder());
                    detail.setVkorg(sapData.getSalesOrg());
                    detail.setZppid(sapData.getMatchNo());
                    detail.setKhname(sapData.getSaleTo());
                    detail.setBstkd(StringUtils.substring(sapData.getPoNo(), 0, 35));
                    detail.setBolnr(StringUtils.substring(sapData.getMrNo(), 0, 35));
                    detail.setZcnewpo(StringUtils.substring(sapData.getNewPoNo(), 0, 35));
                    detail.setMatnr(sapData.getMrtl());
                    detail.setMaktx(sapData.getMrtlTxt());
                    detail.setGroes(sapData.getSpec());
                    detail.setFkimg(NumberUtil.round(sapData.getSalesAmt(), 3));
                    detail.setVrkme(sapData.getSalesUnit());
                    detail.setZhwsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDiscExtax(), 2)));
                    detail.setZhhsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDisc(), 2)));
                    detail.setZdffkje(NumberUtil.toStr(NumberUtil.round(sapData.getZdfPrice(), 2)));
                    detail.setUname(UserConstants.SYS_USER);
                    detail.setDatum(DateUtils.getDate());
                    detail.setTimes("");
                    detail.setDzpcid(sapData.getBatchNo());
                    detail.setJsd(stmtInfo.getDocNo());
                    detail.setCcpmd(stmtInfo.getStore());
                    detail.setZqhsje(NumberUtil.toStr(NumberUtil.round(stmtInfo.getPriceBefDisc(), 2)));
                    //截取前50位
                    detail.setDbh(StringUtils.substring(stmtInfo.getPoNo(), 0, 50));
                    if (1 == NumberUtil.nullToZero(sapData.getIsSplit())) {
                        detail.setZcf("X");
                    }
                    detailList.add(detail);
                }
            }
            body.setItMain(detailList);
        }
        return body;
    }

    public static SapInvoiceOperationBody convertInvoiceBodyForBatch(List<String> batchNoList, String operationType, List<AcrcFormSapData> sapList) {
        SapInvoiceOperationBody body = null;
        String batchNo = batchNoList.getFirst();
        log.info("convertInvoiceBodyForBatch body {} = {}", batchNoList, CollUtil.isNotEmpty(sapList));
        if (CollUtil.isNotEmpty(sapList)) {
            //因为会有相同发票拆分在不同分组的情况，需要需要按系统发票及发票行项目合并数据
            List<AcrcFormSapData> output = BatchFormUtils.mergeSapData(sapList);
            //获取结算单信息
            AcrcFormMarketData stmtInfo = getSettlementInfo(batchNo);
            //给请求参数赋值
            body = new SapInvoiceOperationBody();
            body.setActio(operationType);
            List<SapInvoiceOperationDetail> detailList = new ArrayList<>();
            //删除操作，只传批次号即可
            if (AcrcConstant.INVOICE_OPERATION_TYPE_DEL.equals(operationType)) {
                SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                detail.setDzpcid(batchNo);
                detailList.add(detail);
            } else {
                //提交金税开票操作
                for (AcrcFormSapData sapData : output) {
                    SapInvoiceOperationDetail detail = new SapInvoiceOperationDetail();
                    detail.setVbelnfp(sapData.getSysInvoice());
                    detail.setPosnr(sapData.getInvoiceItem());
                    detail.setVbelntd(sapData.getBolNo());
                    detail.setVbelndd(sapData.getSalesOrder());
                    detail.setVkorg(sapData.getSalesOrg());
                    detail.setZppid(sapData.getMatchNo());
                    detail.setKhname(sapData.getSaleTo());
                    detail.setBstkd(StringUtils.substring(sapData.getPoNo(), 0, 35));
                    detail.setBolnr(StringUtils.substring(sapData.getMrNo(), 0, 35));
                    detail.setZcnewpo(StringUtils.substring(sapData.getNewPoNo(), 0, 35));
                    detail.setMatnr(sapData.getMrtl());
                    detail.setMaktx(sapData.getMrtlTxt());
                    detail.setGroes(sapData.getSpec());
                    detail.setFkimg(NumberUtil.round(sapData.getSalesAmt(), 3));
                    detail.setVrkme(sapData.getSalesUnit());
                    detail.setZhwsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDiscExtax(), 2)));
                    detail.setZhhsje(NumberUtil.toStr(NumberUtil.round(sapData.getPriceAftDisc(), 2)));
                    detail.setZdffkje(NumberUtil.toStr(NumberUtil.round(sapData.getZdfPrice(), 2)));
                    detail.setUname(UserConstants.SYS_USER);
                    detail.setDatum(DateUtils.getDate());
                    detail.setTimes("");
                    detail.setDzpcid(sapData.getBatchNo());
                    detail.setJsd(stmtInfo.getDocNo());
                    detail.setCcpmd(stmtInfo.getStore());
                    detail.setZqhsje(NumberUtil.toStr(NumberUtil.round(stmtInfo.getPriceBefDisc(), 2)));
                    //截取前50位
                    detail.setDbh(StringUtils.substring(stmtInfo.getPoNo(), 0, 50));
                    if (1 == NumberUtil.nullToZero(sapData.getIsSplit())) {
                        detail.setZcf("X");
                    }
                    detailList.add(detail);
                }
            }

            body.setItMain(detailList);
        }
        return body;
    }

    /**
     * @MethodName: getSettlementInfo
     * @Description: 获取对账批次结算单信息
     * @Author: yangmingrui
     * @Date: 2024/3/4 11:33
     * @param: batchNo 对账批次号
     * @return: cn.wilmar.acrc.api.domain.AcrcFormMarketData
     */
    public static AcrcFormMarketData getSettlementInfo(String batchNo) {
        AcrcFormMarketData marketData = new AcrcFormMarketData();
        IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
        List<AcrcFormMarketData> mktList = marketDataService.queryFormMarketDataFromMaster(batchNo, null);
        if (CollUtil.isNotEmpty(mktList)) {
            StringJoiner poNoJoiner = new StringJoiner(" ");
            List<String> poNoexits = new ArrayList<>();
            BigDecimal totalPriceBefDisc = BigDecimal.ZERO;
            String firstStore = "";
            String firstDocNo = "";

            for (AcrcFormMarketData mkt : mktList) {
                String docNo = mkt.getDocNo();
                //第一个不为空的结算单号
                if (StringUtils.isEmpty(firstDocNo) && StringUtils.isNotEmpty(docNo)) {
                    firstDocNo = docNo;
                }

                String store = mkt.getStore();
                //第一个不为空的门店
                if (StringUtils.isEmpty(firstStore) && StringUtils.isNotEmpty(store)) {
                    firstStore = store;
                }
                //汇总折前含税金额
                BigDecimal priceBefDisc = NumberUtil.nullToZero(mkt.getPriceBefDisc());
                totalPriceBefDisc = totalPriceBefDisc.add(priceBefDisc);

                String poNo = mkt.getPoNo();
                if (StringUtils.isNotEmpty(poNo)) {
                    // 使用lastIndexOf和substring来确保只截取第一个点号之前的数字
                    int dotIndex = poNo.lastIndexOf('.');
                    if (dotIndex != -1) {
                        poNo = poNo.substring(0, dotIndex);
                    }
                    if (!poNoexits.contains(poNo)) {
                        poNoJoiner.add(poNo);
                        poNoexits.add(poNo);
                    }
                }
            }

            marketData.setDocNo(firstDocNo);//第一个不为空的结算单号
            marketData.setStore(firstStore);//第一个不为空的门店
            marketData.setPriceBefDisc(totalPriceBefDisc);//汇总后的折前含税金额
            marketData.setPoNo(poNoJoiner.toString());//汇总、去重后的客户采购订单号
        }
        return marketData;
    }

    public static AcrcFormMarketData getSettlementInfoForManualInvoice(Long headId) {
        AcrcFormMarketData marketData = new AcrcFormMarketData();
        IAcrcManualInvoiceMarketDataService marketDataService = SpringUtils.getBean(IAcrcManualInvoiceMarketDataService.class);
        List<AcrcManualInvoiceMarketData> mktList = marketDataService.lambdaQuery()
                .eq(AcrcManualInvoiceMarketData::getHeadId, headId)
                .list();
        if (CollUtil.isNotEmpty(mktList)) {
            StringJoiner poNoJoiner = new StringJoiner(" ");
            List<String> poNoexits = new ArrayList<>();
            BigDecimal totalPriceBefDisc = BigDecimal.ZERO;
            String firstStore = "";
            String firstDocNo = "";

            for (AcrcManualInvoiceMarketData mkt : mktList) {
                String docNo = mkt.getDocNo();
                //第一个不为空的结算单号
                if (StringUtils.isEmpty(firstDocNo) && StringUtils.isNotEmpty(docNo)) {
                    firstDocNo = docNo;
                }

                String store = mkt.getStore();
                //第一个不为空的门店
                if (StringUtils.isEmpty(firstStore) && StringUtils.isNotEmpty(store)) {
                    firstStore = store;
                }
                //汇总折前含税金额
                BigDecimal priceBefDisc = NumberUtil.nullToZero(mkt.getPriceBefDisc());
                totalPriceBefDisc = totalPriceBefDisc.add(priceBefDisc);

                String poNo = mkt.getPoNo();
                if (StringUtils.isNotEmpty(poNo)) {
                    // 使用lastIndexOf和substring来确保只截取第一个点号之前的数字
                    int dotIndex = poNo.lastIndexOf('.');
                    if (dotIndex != -1) {
                        poNo = poNo.substring(0, dotIndex);
                    }
                    if (!poNoexits.contains(poNo)) {
                        poNoJoiner.add(poNo);
                        poNoexits.add(poNo);
                    }
                }
            }

            marketData.setDocNo(firstDocNo);//第一个不为空的结算单号
            marketData.setStore(firstStore);//第一个不为空的门店
            marketData.setPriceBefDisc(totalPriceBefDisc);//汇总后的折前含税金额
            marketData.setPoNo(poNoJoiner.toString());//汇总、去重后的客户采购订单号
        }
        return marketData;
    }

    /**
     * @MethodName: saveOperationLog
     * @Description: 保存操作日志
     * @Author: yangmingrui
     * @Date: 2024/3/7 20:23
     * @param: operationLog 操作日志
     * @return: boolean
     */
    public static void saveOperationLog(AcrcFormOperationLog operationLog) {
        try {
            if (ObjectUtil.isNotEmpty(operationLog)) {
                String procType = operationLog.getProcType();
                //防止消息超长，进行截取
                String msg = operationLog.getMessage();
                msg = StringUtils.isNotEmpty(msg) ? StringUtils.substring(msg, 0, 1490) : AcrcConstant.EMPTY_STRING;
                operationLog.setMessage(msg);
                IAcrcFormOperationLogService operationLogService = SpringUtils.getBean(IAcrcFormOperationLogService.class);
                //保存操作日志
                operationLogService.asyncSaveLog(operationLog);
//                //删除半年前日志
//                operationLogService.remove(new LambdaQueryWrapper<AcrcFormOperationLog>()
//                        .eq(StringUtils.isNotEmpty(procType), AcrcFormOperationLog::getProcType, procType)
//                        .lt(AcrcFormOperationLog::getCreateTime, DateUtil.offsetDay(DateUtil.date(), -180)));
            }
        } catch (Exception e) {
            log.error("保存操作日志异常", e);
        }
    }

    /**
     * @MethodName: saveAcctLog
     * @Description: 保存对账日志
     * @Author: yangmingrui
     * @Date: 2024/6/11 22:02
     * @param: head 对账批次抬头信息
     * @param: operationType 操作类型
     * @param: msgType 消息类型
     * @param: msg 消息
     */
    public static void saveAcctLog(AcrcFormBatchHead head, String businessId, String operationType, String msg, String msgType) {
        AcrcFormOperationLog opLog = BatchFormUtils.convertBatchOperLog(head, businessId, operationType, msg, msgType);
        BatchFormUtils.saveOperationLog(opLog);
    }

    public static void saveAcctLog(AcrcManualInvoiceHead head, String businessId, String operationType, String msg, String msgType) {
        AcrcFormOperationLog opLog = BatchFormUtils.convertBatchOperLog(head, businessId, operationType, msg, msgType);
        BatchFormUtils.saveOperationLog(opLog);
    }

    /**
     * @MethodName: saveAcctLog
     * @Description: 保存对账日志
     * @Author: yangmingrui
     * @Date: 2024/6/11 22:31
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bu 事业部
     * @param: opType 操作类型
     * @param: msg 消息
     * @param: msgType 消息类型
     */
    public static void saveAcctLog(String salesOrg, String cust, String bu, String opType, String msg, String msgType) {
        AcrcFormOperationLog opLog = new AcrcFormOperationLog();
        opLog.setProcType(AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        opLog.setProcTypeTxt(AcrcConstant.ACRC_ACCT_FUNC_TYPE_TXT);
        opLog.setSalesOrg(salesOrg);
        opLog.setCustomer(cust);
        opLog.setBu(bu);
        opLog.setOperateType(opType);
        opLog.setMessage(msg);
        opLog.setMsgType(msgType);
        BatchFormUtils.saveOperationLog(opLog);
    }

    /**
     * @MethodName: saveAcctLog
     * @Description: 记录对账日志
     * @Author: yangmingrui
     * @Date: 2024/6/11 22:53
     * @param: batchNo 对账批次号
     * @param: businessId 业务单号
     * @param: opType 操作类型
     * @param: msg 消息
     * @param: msgType 消息类型
     */
    public static void saveAcctLog(String batchNo, String businessId, String opType, String msg, String msgType) {
        AcrcFormOperationLog opLog = new AcrcFormOperationLog();
        opLog.setProcType(AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        opLog.setProcTypeTxt(AcrcConstant.ACRC_ACCT_FUNC_TYPE_TXT);
        opLog.setBatchNo(batchNo);
        opLog.setBusinessId(businessId);
        if (StringUtils.isNotEmpty(businessId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(commHead)) {
                opLog.setProcType(commHead.getProcType());
                opLog.setProcTypeTxt(commHead.getProcTypeTxt());
            }
        }
        opLog.setOperateType(opType);
        opLog.setMessage(msg);
        opLog.setMsgType(msgType);
        BatchFormUtils.saveOperationLog(opLog);
    }

    /**
     * @MethodName: convertBatchOperLog
     * @Description: 转换对账批次操作日志
     * @Author: yangmingrui
     * @Date: 2024/3/7 20:50
     * @param: head 对账批次抬头信息
     * @param: operationType 操作类型
     * @param: msg 消息
     * @param: msgType 消息类型
     * @return: cn.wilmar.acrc.api.domain.AcrcFormOperationLog
     */
    public static AcrcFormOperationLog convertBatchOperLog(AcrcFormBatchHead head, String businessId,
                                                           String operationType, String msg, String msgType) {
        AcrcFormOperationLog operationLog = new AcrcFormOperationLog();
        operationLog.setBatchNo(head.getBatchNo());
        operationLog.setBusinessId(businessId);
        operationLog.setSalesOrg(head.getSalesOrg());
        operationLog.setCustomer(head.getCust());
        operationLog.setBu(head.getBu());
        operationLog.setProcType(AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        operationLog.setProcTypeTxt(AcrcConstant.ACRC_ACCT_FUNC_TYPE_TXT);
        if (StringUtils.isNotEmpty(businessId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(commHead)) {
                operationLog.setProcType(commHead.getProcType());
                operationLog.setProcTypeTxt(commHead.getProcTypeTxt());
            }
        }
        operationLog.setOperateType(operationType);
        operationLog.setMessage(msg);
        operationLog.setStatus(null);
        operationLog.setMsgType(msgType);

        //获取当前用户
        String userName = SecurityUtils.getUsername();
        if (com.ruoyi.common.core.utils.StringUtils.isEmpty(userName)) {
            userName = UserConstants.SYS_USER;
        }
        //获取当前时间
        Date currentDate = new Date();
        operationLog.setCreateBy(userName);
        operationLog.setCreateTime(currentDate);
        operationLog.setUpdateBy(userName);
        operationLog.setUpdateTime(currentDate);
        return operationLog;
    }

    public static AcrcFormOperationLog convertBatchOperLog(AcrcManualInvoiceHead head, String businessId,
                                                           String operationType, String msg, String msgType) {
        AcrcFormOperationLog operationLog = new AcrcFormOperationLog();
        operationLog.setBatchNo(head.getBusinessId());
        operationLog.setBusinessId(businessId);
        operationLog.setSalesOrg(head.getSalesOrg());
        operationLog.setCustomer(head.getCustomer());
        operationLog.setBu(head.getBu());
        operationLog.setProcType(AcrcConstant.ACRC_ACCT_FUNC_TYPE);
        operationLog.setProcTypeTxt(AcrcConstant.ACRC_ACCT_FUNC_TYPE_TXT);
        if (StringUtils.isNotEmpty(businessId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(commHead)) {
                operationLog.setProcType(commHead.getProcType());
                operationLog.setProcTypeTxt(commHead.getProcTypeTxt());
            }
        }
        operationLog.setOperateType(operationType);
        operationLog.setMessage(msg);
        operationLog.setStatus(null);
        operationLog.setMsgType(msgType);

        //获取当前用户
        String userName = SecurityUtils.getUsername();
        if (com.ruoyi.common.core.utils.StringUtils.isEmpty(userName)) {
            userName = UserConstants.SYS_USER;
        }
        //获取当前时间
        Date currentDate = new Date();
        operationLog.setCreateBy(userName);
        operationLog.setCreateTime(currentDate);
        operationLog.setUpdateBy(userName);
        operationLog.setUpdateTime(currentDate);
        return operationLog;
    }

    /**
     * @MethodName: isNegativeNum
     * @Description: 判断开票类型是否以特定标记结尾
     * @Author: yangmingrui
     * @Date: 2024/3/8 16:04
     * @param: invoiceType 系统发票类型
     * @param: negFlagList 需要处理为负数的系统发票类型后两位
     * @return: boolean
     */
    public static boolean isNegativeNum(String invoiceType, List<MasterData> negFlagList) {
        //折后金额（含税）公式：ZSDSG021~KZWI1 系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1
        boolean isNegative = false;
        if (CollUtil.isNotEmpty(negFlagList)) {
            //判断invoiceType是否是以negFlagList中MasterData的value结尾
            isNegative = negFlagList.stream().anyMatch(bean -> StringUtils.endsWith(invoiceType, bean.getValue()));
        }
        return isNegative;
    }

    /**
     * @MethodName: getALLSapXkorg
     * @Description: 获取虚拟销售组织信息
     * @Author: yangmingrui
     * @Date: 2024/3/9 10:17
     * @return: java.util.Map<java.lang.String, java.util.List < com.ruoyi.system.api.domain.MdmSapXkorg>>
     */
    public static Map<String, List<MdmSapXkorg>> getALLSapXkorg() {
        Map<String, List<MdmSapXkorg>> map = new HashMap<>();
        RemoteMdmSapXkorgService remoteMdmSapXkorgService = SpringUtils.getBean(RemoteMdmSapXkorgService.class);
        R<List<MdmSapXkorg>> result = remoteMdmSapXkorgService.getAll(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            map = result.getData().stream().collect(Collectors.groupingBy(
                    x -> x.getVkorg() + AcrcConstant.STR_CONNECTOR + x.getKunnr() + AcrcConstant.STR_CONNECTOR + x.getKunwe()));
        }
        return map;
    }

    /**
     * @MethodName: getTmpTableName
     * @Description: 获取我方数据临时表表名
     * @Author: yangmingrui
     * @Date: 2024/3/11 16:18
     * @return: java.lang.String
     */
    public static String getTmpTableName() {
        String ranStr = DateUtil.format(DateUtil.date(), AcrcConstant.DATE_FORMAT_PART6);
        return AcrcConstant.SAP_TMP_TABLE_PREFIX + ranStr;
    }

    /**
     * @MethodName: createBatchHead
     * @Description: 创建对账批次抬头
     * @Author: yangmingrui
     * @Date: 2024/3/12 13:46
     * @param: batchNo 对账批次号
     * @param: acrcRuleForm 对账规则
     * @param: docNo 结算单号
     * @return: cn.wilmar.acrc.api.domain.AcrcFormBatchHead
     */
    public static AcrcFormBatchHead createBatchHead(String batchNo, AcrcRuleForm acrcRuleForm, String docNo) {
        AcrcFormBatchHead head = new AcrcFormBatchHead();
        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();
        head.setBatchNo(batchNo);
        head.setBatchDate(DateUtil.date());
        head.setSalesOrg(acrcRuleForm.getSalesOrg());
        head.setSalesOrgTxt(acrcRuleForm.getSalesOrgTxt());
        head.setCust(acrcRuleForm.getCustomer());
        head.setCustTxt(acrcRuleForm.getCustomerTxt());
        head.setBu(acrcRuleForm.getBu());
        head.setBuTxt(acrcRuleForm.getBuTxt());
        head.setGrp(acrcRuleForm.getGrpDesc());
        head.setSys(acrcRuleForm.getSysCode());
        head.setSysTxt(acrcRuleForm.getSysTxt());
        head.setAcctPers(userId);
        head.setAcctPersTxt(userName);
        head.setCpyToSo(acrcRuleForm.getBukrs());
        head.setCpyTxt(acrcRuleForm.getBukrsTxt());
        head.setCreateBy(userId);
        head.setCreateTime(DateUtil.date());
        head.setUpdateBy(userName);
        head.setUpdateTime(DateUtil.date());
        head.setBalanceAccountSource(acrcRuleForm.getBalanceAccountSource());
        head.setBalanceAccountType(acrcRuleForm.getBalanceAccountType());
        List<AcrcFormRuleItem> ruleItemList = acrcRuleForm.getRuleItemList();
        String balanceAccountRule = "";
        if (CollUtil.isNotEmpty(ruleItemList)) {
            balanceAccountRule = ruleItemList.getFirst().getBalanceAccountRule();
        }
        head.setBalanceAccountRule(balanceAccountRule);
        head.setBalanceCompareNumberType(acrcRuleForm.getBalanceCompareNumberType());
        head.setBalanceCompareAmountType(acrcRuleForm.getBalanceCompareAmountType());
        head.setPgiDay(acrcRuleForm.getPgiDay());
        head.setTicketToleranceL(acrcRuleForm.getTicketToleranceL());
        head.setTicketToleranceH(acrcRuleForm.getTicketToleranceH());
        head.setTicketToleranceType(acrcRuleForm.getTicketToleranceType());
        head.setTicketToleranceCondition(acrcRuleForm.getTicketToleranceCondition());
        head.setPreInvoice(acrcRuleForm.getPreInvoice());
        head.setPushTime(null);//推送时间
        head.setBillDate(null);//账单时间
        head.setDocNo(docNo);
        head.setDisplayDiscount(acrcRuleForm.getDisplayDiscount());
        List<AcrcFormRuleTime> submitInvoiceList = acrcRuleForm.getSubmitInvoiceTimes();
        boolean onDemond = CollUtil.isNotEmpty(submitInvoiceList) && submitInvoiceList.stream()
                .anyMatch(x -> AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND.equals(x.getTimeType()));
        head.setOnDemondFlag(onDemond ? 1 : 0);
        boolean realTime = CollUtil.isNotEmpty(submitInvoiceList) && submitInvoiceList.stream()
                .anyMatch(x -> AcrcRuleConstant.ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME.equals(x.getTimeType()));
        head.setSubmitRealTime(realTime ? 1 : 0);
        // #7000 客户结算规则增加数量容差字段
        head.setQuantityTolerance(acrcRuleForm.getQuantityTolerance());
        head.setQuantityToleranceL(acrcRuleForm.getQuantityToleranceL());
        head.setQuantityToleranceH(acrcRuleForm.getQuantityToleranceH());
        return head;
    }

    /**
     * @MethodName: getMtchedSapData
     * @Description: 获取与卖场数据匹配的我司数据
     * @Author: yangmingrui
     * @Date: 2024/3/12 16:15
     * @param: head 对账批次抬头信息
     * @param: mktList 卖场数据
     * @param: sapList 我司数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> getMtchedSapData(AcrcFormBatchHead head, List<AcrcFormMarketData> mktList,
                                                         List<AcrcFormSapData> sapList, Map<String, Integer> mrtlGrpNoMap) throws Exception {
        List<AcrcFormSapData> rs = new ArrayList<>();
        try {
            if (ObjectUtil.isNotEmpty(head) && CollUtil.isNotEmpty(mktList) && CollUtil.isNotEmpty(sapList)) {
                String batchNo = head.getBatchNo();
                String salesOrg = head.getSalesOrg();
                String cust = head.getCust();
                String bu = head.getBu();
                // 前台删除的我司数据
                IAcrcFormSapDataDeleService acrcFormSapDataDeleService = SpringUtils.getBean(IAcrcFormSapDataDeleService.class);
                List<AcrcFormSapDataDele> deleSapDataList = acrcFormSapDataDeleService.getDeleSapData(salesOrg, cust, bu, batchNo);
                Map<String, List<AcrcFormSapDataDele>> deleSapMap = new HashMap<>();
                if (CollUtil.isNotEmpty(deleSapDataList)) {
                    deleSapMap = deleSapDataList.stream().collect(
                            Collectors.groupingBy(x ->
                                    String.join(AcrcConstant.STR_CONNECTOR, x.getBolNo(), x.getBolItemNo(), x.getZdfBolNo(), x.getZdfBolItemNo())));
                }
                // 替换对账规则
                boolean mtchByMrtl = head.isMtchByMrtl();
                String compareNumber = head.getBalanceCompareNumberType();
                String acctRule = BatchFormUtils.replaceRuleByMrtl(mtchByMrtl, head.getBalanceAccountRule());
                log.info("是否用物料替换对账规则{}，获取对账规则：{}", mtchByMrtl, acctRule);
                // #5113 按采购订单号、验收单号、提单号对账逻辑优化
                // 对账规则是否含采购订单
                boolean isPo = acctRule.contains(AcrcConstant.RULE_PO_NO);
                // 对账规则是否含验收单
                boolean isMr = acctRule.contains(AcrcConstant.RULE_MR_NO);
                // 对账规则是否提单
                boolean isBol = acctRule.contains(AcrcConstant.RULE_BOL_NO);

                // 采购订单号多值清单
                Map<String, List<AcrcFormSapData>> sapMorePoNoMap = new HashMap<>();
                // 验收单号多值清单
                Map<String, List<AcrcFormSapData>> sapMoreMrNoMap = new HashMap<>();
                sapList.forEach(sapData -> {
                    if (sapData != null) {
                        if (isPo && (StringUtils.isNotEmpty(sapData.getPoNo()) || StringUtils.isNotEmpty(sapData.getNewPoNo()))) {
                            // 规则是否含采购订单，先判断新采购订单号是否有值，如果有值，则用新采购订单号匹配，否则用旧采购订单号匹配
                            if (StringUtils.isEmpty(sapData.getNewPoNo())) {
                                // 多个采购订单号
                                if (sapData.getPoNo().contains("、")) {
                                    // 多个新采购订单号
                                    sapMorePoNoMap.computeIfAbsent(sapData.getPoNo(), k -> new ArrayList<>()).add(sapData);
                                }
                            } else if (sapData.getNewPoNo().contains("、")) {
                                // 多个新采购订单号
                                sapMorePoNoMap.computeIfAbsent(sapData.getNewPoNo(), k -> new ArrayList<>()).add(sapData);
                            }
                        }
                        if (isMr && StringUtils.isNotEmpty(sapData.getMrNo()) && sapData.getMrNo().contains("/")) {
                            // 验收单号多值
                            sapMoreMrNoMap.computeIfAbsent(sapData.getMrNo(), k -> new ArrayList<>()).add(sapData);
                        }
                    }
                });
                //获取物料映射表
                Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(salesOrg, cust, bu);
                //获取卖场数据对账关键字,要根据客户数据关键对账关键字获取能匹配的我司数据
                // #5107 对账批次抓取我司数据添加过滤条件 订单类型=XX10、XX11、XX31、XX21，生成对账批次进行匹配时，只取PGI日期=客户数据收退货日期最晚的日期之前的数据
                Map<String, List<AcrcFormMarketData>> mktKeyMap = new HashMap<>();
                mktList.forEach(mkt -> {
                    String key = AcrcConstant.EMPTY_STRING;
                    Integer grpNo = mkt.getGroupNo();
                    try {
                        Map<String, String> itemMap = Collections.emptyMap();
                        GenAcctKeyParamVO paramVO = new GenAcctKeyParamVO();
                        paramVO.setAcctRule(acctRule);
                        paramVO.setObj(mkt);
                        paramVO.setDataType(AcrcConstant.ACCT_DATA_TYPE_MARKET);
                        paramVO.setItemMap(itemMap);
                        paramVO.setMrtlMap(mrtlMap);
                        paramVO.setOnlyByRule(mtchByMrtl);
                        if (isPo && StringUtils.isNotEmpty(mkt.getPoNo())) {
                            String morePoNo = getMktMorePoNo(sapMorePoNoMap, mkt);
                            if (StringUtils.isNotEmpty(morePoNo)) {
                                key = BatchFormUtils.genMktMorePoNoCompareKey(paramVO, morePoNo);
                            }
                        }
                        if (isMr && StringUtils.isNotEmpty(mkt.getMrNo())) {
                            String moreMrNo = getMktMoreMrNo(sapMoreMrNoMap, mkt);
                            if (StringUtils.isNotEmpty(moreMrNo)) {
                                key = BatchFormUtils.genMktMoreMrNoCompareKey(paramVO, moreMrNo);
                            }
                        }

                        if (StringUtils.isEmpty(key)) {
                            key = BatchFormUtils.genAcrcCompareKey(paramVO);
                        }
                        // 更新卖场新匹配key
                        mkt.setMtchKey(key);
                    } catch (Exception e) {
                        log.error("获取卖场数据对账关键字异常", e);
                        throw new ServiceException("获取卖场数据对账关键字异常" + e);
                    }
                    mktKeyMap.computeIfAbsent(key, k -> new ArrayList<>()).add(mkt);
                    //记录替换后的key对应的分组号
                    if (mtchByMrtl && !mrtlGrpNoMap.containsKey(key)) {
                        mrtlGrpNoMap.put(key, grpNo);
                    }
                });
//                log.info("对账批次客户数据key ={}={}", head.getBatchNo(), mktKeyMap);
                //前台删除的我司数据，自动匹配不能加入批次，只能前台处理
                Map<String, List<AcrcFormSapDataDele>> finalDeleSapMap = deleSapMap;
                sapList.forEach(sap -> {
                    String key = AcrcConstant.EMPTY_STRING;
                    String deleKey = String.join(AcrcConstant.STR_CONNECTOR, sap.getBolNo(), sap.getBolItemNo(), sap.getZdfBolNo(), sap.getZdfBolItemNo());
                    try {
                        //不存在物料映射关系的，没法按对账比较数量转成目标数量的，不加入对账批次
                        if ((!StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, compareNumber)
                                && 1 == NumberUtil.nullToZero(sap.getNoTransRelation()))
                                || finalDeleSapMap.containsKey(deleKey)) {
                            return;
                        }
                        Map<String, String> itemMap = Collections.emptyMap();
                        GenAcctKeyParamVO paramVO = new GenAcctKeyParamVO();
                        paramVO.setAcctRule(acctRule);
                        paramVO.setObj(sap);
                        paramVO.setDataType(AcrcConstant.ACCT_DATA_TYPE_SAP);
                        paramVO.setItemMap(itemMap);
                        paramVO.setMrtlMap(mrtlMap);
                        paramVO.setOnlyByRule(mtchByMrtl);
                        key = BatchFormUtils.genAcrcCompareKey(paramVO);
                        //关键字一致
//                        log.info("对账批次我司数据key ={}=提单号{}=key={}，是否包含{}", head.getBatchNo(), sap.getBolNo(), key, mktKeyMap.containsKey(key));
                        if (mktKeyMap.containsKey(key)) {
                            // #5107 对账批次抓取我司数据添加过滤条件 订单类型=XX10、XX11、XX31、XX21，生成对账批次进行匹配时，只取PGI日期=客户数据收退货日期最晚的日期之前的数据
                            addSapDataToBatchForm(sap, mktKeyMap.get(key), rs);
                        } else if (isBol && StringUtils.isNotEmpty(sap.getZdfBolNo())) {
                            // #5113 按提单号对账的客户，若存在调整单的，先按被覆盖的提单匹配，匹配不上再按调整单匹配
                            key = BatchFormUtils.genSapZdfBolNoCompareKey(paramVO);
                            if (mktKeyMap.containsKey(key)) {
                                // #5107 对账批次抓取我司数据添加过滤条件 订单类型=XX10、XX11、XX31、XX21，生成对账批次进行匹配时，只取PGI日期=客户数据收退货日期最晚的日期之前的数据
                                addSapDataToBatchForm(sap, mktKeyMap.get(key), rs);
                            }
                        }
                    } catch (Exception e) {
                        log.error("获取SAP数据对账关键字异常", e);
                        throw new ServiceException("获取SAP数据对账关键字异常" + e);
                    }
                });
            }
        } catch (Exception e) {
            log.error("获取与卖场数据匹配的我司数据异常", e);
            throw e;
        }
        return rs;
    }

    /**
     * @Description 获取SAP数据ZDF提单的匹配key
     * @param paramVO
     * @return java.lang.String
     * @Description 获取SAP数据ZDF提单的匹配key
     * @Author xinpu
     * @Date 2025-09-25 6:02
     */
    private static String genSapZdfBolNoCompareKey(GenAcctKeyParamVO paramVO) {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            String acctRule = paramVO.getAcctRule();
            Object obj = paramVO.getObj();
            String dataType = paramVO.getDataType();
            Map<String, String> itemMap = paramVO.getItemMap();
            Map<String, Integer> mrtlMap = paramVO.getMrtlMap();
            boolean onlyByRule = paramVO.isOnlyByRule();
            AcrcFormSapData sapData = (AcrcFormSapData) obj;
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                /*
                 * 空字段不能匹配上所以需要转换M+ID值
                 * 如果字段有多个的，需要逐个取值，如采购订单号、新采购订单号
                 */
                if ("poNo".equals(attrName)) {
                    String newPoNo = BeanUtil.getProperty(sapData, "newPoNo");
                    String poNo = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(newPoNo) ? newPoNo : StringUtils.isNotEmpty(poNo) ? poNo : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(sapData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else if (AcrcConstant.RULE_BOL_NO.equals(attrName)) {
                    tmpStr = sapData.getZdfBolNo();
                } else {
                    tmpStr = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                }
                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            //优先顺序：虚拟单号-子流程单号-对账规则关键字
            String virtualNo = sapData.getVirtualNo();
            String itemKey = AcrcConstant.ACCT_DATA_TYPE_SAP + AcrcConstant.STR_CONNECTOR + sapData.getId();
            String headText = sapData.getHeadTxt();
            String businessId = getSubBusIdByHeadTxt(headText);
            businessId = StringUtils.isNotEmpty(businessId) ? businessId : itemMap.get(itemKey);
            businessId = (StringUtils.isNotEmpty(businessId) && businessId.contains("AR07")) ? businessId : null;
            String generalKey = sbd.toString();
            if (onlyByRule) {
                compareKey = generalKey;
            } else {
                compareKey = StringUtils.isNotEmpty(virtualNo) ? virtualNo : StringUtils.isNotEmpty(businessId) ? businessId : generalKey;
            }
        } catch (Exception e) {
            log.error("生成对账批次对比关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @Description 获取卖场多验收单号的卖场匹配key
     * @param paramVO
     * @param moreMrNo
     * @return java.lang.String
     * @Description 获取卖场多验收单号的卖场匹配key
     * @Author xinpu
     * @Date 2025-09-25 5:18
     */
    private static String genMktMoreMrNoCompareKey(GenAcctKeyParamVO paramVO, String moreMrNo) {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            String acctRule = paramVO.getAcctRule();
            Object obj = paramVO.getObj();
            String dataType = paramVO.getDataType();
            Map<String, String> itemMap = paramVO.getItemMap();
            Map<String, Integer> mrtlMap = paramVO.getMrtlMap();
            boolean onlyByRule = paramVO.isOnlyByRule();
            AcrcFormMarketData mktData = (AcrcFormMarketData) obj;
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                //空字段不能匹配上所以需要转换M+ID值
                if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物re料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(mktData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                }
                if (AcrcConstant.RULE_MR_NO.equals(attrName)) {
                    tmpStr = moreMrNo;
                } else {
                    tmpStr = BeanUtil.getProperty(mktData, attrName);
                    tmpStr = ObjectUtil.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                }

                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            //优先顺序：虚拟单号-子流程单号-对账规则关键字
            String virtualNo = mktData.getVirtualNo();
            String itemKey = AcrcConstant.ACCT_DATA_TYPE_MARKET + AcrcConstant.STR_CONNECTOR + mktData.getId();
            //businessId为子流程单号,只取AR07借贷项流程的，价差、票折、实销实补均为AR07
            String businessId = itemMap.get(itemKey);
            businessId = (StringUtils.isNotEmpty(businessId) && businessId.contains("AR07")) ? businessId : null;
            String generalKey = sbd.toString();
            if (onlyByRule) {
                compareKey = generalKey;
            } else {
                compareKey = StringUtils.isNotEmpty(virtualNo) ? virtualNo : StringUtils.isNotEmpty(businessId) ? businessId : generalKey;
            }
            return compareKey;
        } catch (Exception e) {
            log.error("生成对账批次对比关键字异常：{}", e.getMessage());
        }
        return compareKey;
    }

    /**
     * @Description 获取卖场多采购订单号的卖场匹配key
     * @param paramVO
     * @param morePoNo
     * @return java.lang.String
     * @Description 获取卖场多采购订单号的卖场匹配key
     * @Author xinpu
     * @Date 2025-09-25 5:18
     */
    private static String genMktMorePoNoCompareKey(GenAcctKeyParamVO paramVO, String morePoNo) {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            String acctRule = paramVO.getAcctRule();
            Object obj = paramVO.getObj();
            String dataType = paramVO.getDataType();
            Map<String, String> itemMap = paramVO.getItemMap();
            Map<String, Integer> mrtlMap = paramVO.getMrtlMap();
            boolean onlyByRule = paramVO.isOnlyByRule();
            AcrcFormMarketData mktData = (AcrcFormMarketData) obj;
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                //空字段不能匹配上所以需要转换M+ID值
                if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物re料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(mktData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                }
                if (AcrcConstant.RULE_PO_NO.equals(attrName)) {
                    tmpStr = morePoNo;
                } else {
                    tmpStr = BeanUtil.getProperty(mktData, attrName);
                    tmpStr = ObjectUtil.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                }

                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            //优先顺序：虚拟单号-子流程单号-对账规则关键字
            String virtualNo = mktData.getVirtualNo();
            String itemKey = AcrcConstant.ACCT_DATA_TYPE_MARKET + AcrcConstant.STR_CONNECTOR + mktData.getId();
            //businessId为子流程单号,只取AR07借贷项流程的，价差、票折、实销实补均为AR07
            String businessId = itemMap.get(itemKey);
            businessId = (StringUtils.isNotEmpty(businessId) && businessId.contains("AR07")) ? businessId : null;
            String generalKey = sbd.toString();
            if (onlyByRule) {
                compareKey = generalKey;
            } else {
                compareKey = StringUtils.isNotEmpty(virtualNo) ? virtualNo : StringUtils.isNotEmpty(businessId) ? businessId : generalKey;
            }
            return compareKey;
        } catch (Exception e) {
            log.error("生成对账批次对比关键字异常：{}", e.getMessage());
        }
        return compareKey;
    }

    /**
     * @Description 获取符合匹配条件的多验收单号
     * @param sapMoreMrNoMap 验收单号Map
     * @param mkt            卖场数据
     * @return java.lang.String
     * @Description 获取符合匹配条件的多验收单号
     * @Author xinpu
     * @Date 2025-09-25 5:17
     */
    private static String getMktMoreMrNo(Map<String, List<AcrcFormSapData>> sapMoreMrNoMap, AcrcFormMarketData mkt) {
        if (CollUtil.isEmpty(sapMoreMrNoMap) || mkt == null) {
            return AcrcConstant.EMPTY_STRING;
        }
        String mrNo = mkt.getMrNo();
        Date rrDate = mkt.getRrDate();
        // 获取 Map 中 key 拆分后包含指定字段的所有 Entry
        String moreMrNo = sapMoreMrNoMap.entrySet().stream()
                .filter(entry -> isDateConditionSatisfied(entry.getValue(), rrDate))
                .filter(entry -> isKeyValidAndContainsPoNo(entry, mrNo, "/"))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(AcrcConstant.EMPTY_STRING);
        return moreMrNo;
    }

    /**
     * @Description 获取符合匹配条件的多采购订单号
     * @param sapMorePoNoMap 多采购订单号Map
     * @param mkt            卖场数据
     * @return java.lang.String
     * @Description 获取符合匹配条件的多采购订单号
     * @Author xinpu
     * @Date 2025-09-25 5:16
     */
    private static String getMktMorePoNo(Map<String, List<AcrcFormSapData>> sapMorePoNoMap, AcrcFormMarketData mkt) {
        if (CollUtil.isEmpty(sapMorePoNoMap) || mkt == null) {
            return AcrcConstant.EMPTY_STRING;
        }
        String poNo = mkt.getPoNo();
        Date rrDate = mkt.getRrDate();
        // 获取 Map 中 key 拆分后包含指定字段的所有 Entry
        String morePoNo = sapMorePoNoMap.entrySet().stream()
                .filter(entry -> isDateConditionSatisfied(entry.getValue(), rrDate))
                .filter(entry -> isKeyValidAndContainsPoNo(entry, poNo, "、"))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(AcrcConstant.EMPTY_STRING);
        return morePoNo;
    }

    // 拆分：检查 key 是否有效且包含 poNo
    private static boolean isKeyValidAndContainsPoNo(Map.Entry<String, List<AcrcFormSapData>> entry, String poNo, String separator) {
        String key = entry.getKey();
        if (key == null || key.isEmpty()) {
            return false;
        }
        return Arrays.asList(key.split(separator)).contains(poNo);
    }

    // 拆分：检查 PGI 日期条件
    private static boolean isDateConditionSatisfied(List<AcrcFormSapData> sapDataList, Date rrDate) {
        // 如果 rrDate 为 null，跳过日期检查
        if (rrDate == null) {
            return true;
        }

        // 如果列表为空，返回 false 还是 true？根据业务定义
        if (sapDataList == null || sapDataList.isEmpty()) {
            return false;
        }

        for (AcrcFormSapData sap : sapDataList) {
            String orderType = sap.getOrderType();
            // 判断订单类型后两位是否为指定值
            if (StringUtils.isNotEmpty(orderType)
                    && StringUtils.equalsAny(StringUtils.right(orderType, 2), "10", "11", "31", "21")
                    && sap.getPgiDate() != null && sap.getPgiDate().after(rrDate)) {
                // PGI 日期 > rrDate的 默认不自动匹配
                return false;
            }
            // 其他订单类型默认通过
        }
        return true;
    }

    private static void addSapDataToBatchForm(AcrcFormSapData sap, List<AcrcFormMarketData> marketData, List<AcrcFormSapData> rs) {
        if (sap == null || CollUtil.isEmpty(marketData) || rs == null) {
            return;
        }
        String orderType = sap.getOrderType();
        // 首行卖场数据的匹配key和分组号
        String mtchKey = marketData.getFirst().getMtchKey();
        Integer groupNo = marketData.getFirst().getGroupNo();
        if (StringUtils.isNotEmpty(orderType)
                && StringUtils.equalsAny(StringUtils.right(orderType, 2), "10", "11", "31", "21")) {
            // #5107 对账批次抓取我司数据添加过滤条件 订单类型=XX10、XX11、XX31、XX21，生成对账批次进行匹配时，只取PGI日期=客户数据收退货日期最晚的日期之前的数据
            // 取：客户数据收退货日期最晚的日期
            Optional<Date> maxRrDate = marketData.stream()
                    .filter(Objects::nonNull)
                    .map(AcrcFormMarketData::getRrDate)
                    .filter(Objects::nonNull)
                    .max(Date::compareTo);
            if (maxRrDate.isPresent()) {
                if (sap.getPgiDate() != null && !sap.getPgiDate().after(maxRrDate.get())) {
                    sap.setMtchKey(mtchKey);
                    sap.setGroupNo(groupNo);
                    rs.add(sap);
                }
            } else {
                sap.setMtchKey(mtchKey);
                sap.setGroupNo(groupNo);
                rs.add(sap);
            }
        } else {
            sap.setMtchKey(mtchKey);
            sap.setGroupNo(groupNo);
            rs.add(sap);
        }
    }

    /**
     * @MethodName: getMrtlMap
     * @Description: 获取物料映射表
     * @Author: yangmingrui
     * @Date: 2024/3/12 17:19
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bu 事业部
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, Integer> getMrtlMap(String salesOrg, String cust, String bu) {
        Map<String, Integer> map = new HashMap<>();
        IDiffCfgMrtlMapService cfgMrtlMapService = SpringUtils.getBean(cn.wilmar.acrc.service.IDiffCfgMrtlMapService.class);
        List<DiffCfgMrtlMap> list = cfgMrtlMapService.searchMrtlMap(salesOrg, bu, cust);
        if (ObjectUtil.isNotEmpty(list)) {
            map = list.stream().collect(Collectors.toMap(DiffCfgMrtlMap::getMrtl, DiffCfgMrtlMap::getGroupId, (oldValue, newValue) -> oldValue));
        }
        return map;
    }

    /**
     * @MethodName: between
     * @Description: 判断num是否在min和max之间
     * @Author: yangmingrui
     * @Date: 2024/3/12 17:20
     * @param: num 需要判断的数值
     * @param: min 最小值
     * @param: max 最大值
     * @return: boolean
     */
    public static boolean between(BigDecimal num, BigDecimal min, BigDecimal max) {
        num = NumberUtil.nullToZero(num);
        min = NumberUtil.nullToZero(min);
        max = NumberUtil.nullToZero(max);
        return num.compareTo(min) >= 0 && num.compareTo(max) <= 0;
    }

    /**
     * @MethodName: getPgiDate
     * @Description: 获取PGI日期
     * @Author: yangmingrui
     * @Date: 2024/3/14 13:43
     * @param: judgePgiDate 是否判断PGI日期
     * @param: pgiDay pgi日期
     * @param: batchNo 对账批次号
     * @return: java.util.Date
     */
    public static Date getPgiDate(int judgePgiDate, String pgiDay, String batchNo) {
        String pgiDate = AcrcConstant.EMPTY_STRING;
        //以对账批次日期为基准，计算PGI日期
        if (1 == judgePgiDate && StrUtil.isNotEmpty(batchNo) && StrUtil.isNotEmpty(pgiDay)) {
            IAcrcFormBatchHeadService headService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            AcrcFormBatchHead head = headService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isNotEmpty(head)) {
                Date baseDate = head.getBatchDate();
                pgiDate = switch (pgiDay) {
                    //当天
                    case AcrcRuleConstant.ACRC_RULE_PGI_DATE_CURRENT ->
                            DateUtil.format(baseDate, AcrcConstant.DATE_FORMAT_PART2);
                    //上月末
                    case AcrcRuleConstant.ACRC_RULE_PGI_DATE_LDLM ->
                            DateUtil.format(DateUtil.endOfMonth(DateUtil.offset(baseDate, DateField.MONTH, -1)), AcrcConstant.DATE_FORMAT_PART2);
                    default -> AcrcConstant.EMPTY_STRING;
                };
            }
        }
        return DateUtil.parse(pgiDate);
    }

    /**
     * @MethodName: getMktCompareKey
     * @Description: 待对账结算单数据和对账中数据对比key值
     * @Author: yangmingrui
     * @Date: 2024/3/14 14:45
     * @param: compareAmountType 对账金额比较类型
     * @param: data 卖场数据
     * @return: java.lang.String
     */
    public static String getMktCompareKey(String compareAmountType, AcrcFormMarketData data) {
        /*
         * 抓取到结算单数据时，需要和对账中的卖场数据进行对比，对比关键字规则：
         * 1、正常情况下，对比除结算单号以外所有字段（不包括对账平台自定义字段仅限于收退货结算单表中字段）；
         * 2、如果是通威，并且之前对账中数据之后结算错误的，则对比除结算单和金额以外所有字段；
         * 注：金额只根据对账规则对比四个金额中的一个，其他金额字段不做比较
         */
        String key;
        String sourceSysId = data.getSourceSysId();
        String rrDateStr = formatDateStr(data.getRrDate(), AcrcConstant.DATE_FORMAT_PART2);

        // 将数值属性转换为字符串并移除末尾0，同时处理null值
        Map<Integer, String> numberFields = new HashMap<>();
        int i = 0;
        numberFields.put(i++, formatAmount(data.getAmount()));
        numberFields.put(i++, formatAmount(data.getAmtInbox()));
        numberFields.put(i++, formatAmount(data.getSapDeductPoint()));
        numberFields.put(i++, formatAmount(data.getShsl()));
        if (!StringUtils.equals(AcrcConstant.SOURCE_SYS_ID_TWS, sourceSysId)) {
            BigDecimal compareAmt = BigDecimal.ZERO;
            //对账比较金额
            compareAmt = switch (compareAmountType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET -> data.getPriceBefDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD -> data.getPriceBefDisc();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET -> data.getPriceAftDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD -> data.getPriceAftDisc();
                default -> BigDecimal.ZERO; // 或者其他合适的默认值
            };
            numberFields.put(i, formatAmount(compareAmt));
        }

        // 使用连接符连接所有属性值
        key = Stream.concat(Stream.of(data.getSlDataType(), data.getBarCode(), data.getBearer(), data.getComments(), data.getDeductPoint(), data.getDocNo(), data.getExpenseName(), data.getExpenseNo(), data.getFetchNo(), data.getGoods(), data.getGoodsTxt(), data.getMrNo(), data.getMrtl(), data.getOperationType(), data.getPoNo(), data.getSaleTo(), data.getSalesOrg(), data.getBolNo(), data.getSapCust(), data.getSalesOrder(), data.getSendTo(), data.getStore(), data.getTax(), data.getVoucherType(), rrDateStr), numberFields.values().stream()).collect(Collectors.joining(AcrcConstant.STR_CONNECTOR));

        return key;
    }

    /**
     * @MethodName: formatAmount
     * @Description: BigDecimal转String并去除末尾无效0
     * @Author: yangmingrui
     * @Date: 2024/3/14 15:22
     * @param: amount
     * @return: java.lang.String
     */
    public static String formatAmount(BigDecimal amount) {
        return amount == null ? AcrcConstant.EMPTY_STRING : amount.stripTrailingZeros().toPlainString();
    }

    /**
     * @MethodName: formatDateStr
     * @Description: Date转String
     * @Author: yangmingrui
     * @Date: 2024/3/14 15:29
     * @param: date
     * @param: formatter
     * @return: java.lang.String
     */
    private static String formatDateStr(Date date, String formatter) {
        return date == null ? AcrcConstant.EMPTY_STRING : DateUtil.format(date, formatter);
    }

    /**
     * @MethodName: parseEsbReturnMsg
     * @Description: 解析ESB返回消息
     * @Author: yangmingrui
     * @Date: 2024/3/18 21:00
     * @param: esbReturnMsg
     * @return: boolean
     */
    public static boolean parseEsbReturnMsg(EsbReturnMsg esbReturnMsg) {
        boolean rs = false;
        if (ObjectUtil.isNotEmpty(esbReturnMsg)) {
            ResponseResult rspRslt = esbReturnMsg.getRspRslt();
            if (ObjectUtil.isNotEmpty(rspRslt) && AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS.equals(rspRslt.getResponseCode())) {
                rs = true;
            }
        }
        return rs;
    }

    /**
     * @MethodName: parseReturnMsg
     * @Description: 解析ReturnMsg
     * @Author: yangmingrui
     * @Date: 2024/3/18 21:04
     * @param: returnMsg
     * @return: boolean
     */
    public static boolean parseReturnMsg(ReturnMsg returnMsg) {
        return ObjectUtil.isNotEmpty(returnMsg) && StacConstant.COMM_RESULT_S.equals(returnMsg.getEmType());
    }

    /**
     * @MethodName: convertResult2ReturnMsg
     * @Description: 将结果转换为ReturnMsg
     * @Author: yangmingrui
     * @Date: 2024/3/20 16:52
     * @param: rs
     * @param: msg
     * @return: cn.wilmar.acrc.domain.rfc.ReturnMsg
     */
    public static ReturnMsg convertResult2ReturnMsg(boolean rs, String msg) {
        ReturnMsg returnMsg = new ReturnMsg();
        returnMsg.setEmType(rs ? StacConstant.COMM_RESULT_S : StacConstant.COMM_RESULT_E);
        returnMsg.setEmMessage(msg);
        return returnMsg;
    }

    /**
     * @MethodName: convertMatUnit
     * @Description: SAP数据物料单位转换
     * @Author: yangmingrui
     * @Date: 2024/3/26 15:40
     * @param: filter
     * @param: sapList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> convertMatUnit(BaseBatchVO filter, List<AcrcFormSapData> sapList, boolean isSplit) {
        List<String> wlList = sapList.stream().map(AcrcFormSapData::getMrtl).distinct().toList();
        try {
            if (CollUtil.isNotEmpty(wlList)) {
                Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(wlList);
                if (CollUtil.isNotEmpty(matHeadMap)) {
                    //查询对账规则
                    String batchNo = filter.getBatchNo();
                    String vkorg = filter.getSalesOrg();
                    String kunnr = filter.getCust();
                    String bu = filter.getBu();
                    String compareNumberType = "";
                    //有对账批次号的，需要按对账批次号查规则，可能和最新的规则不一致
                    if (StringUtils.isNotEmpty(batchNo)) {
                        IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
                        AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHead(batchNo);
                        if (ObjectUtil.isNotEmpty(batchHead)) {
                            compareNumberType = batchHead.getBalanceCompareNumberType();
                        }
                    } else {
                        IAcrcFormRuleService acrcFormRuleService = SpringUtils.getBean(IAcrcFormRuleService.class);
                        AcrcRuleForm ruleForm = Optional.ofNullable(
                                acrcFormRuleService.queryRuleFormByBusKey(vkorg, bu, kunnr)).orElse(new AcrcRuleForm());
                        compareNumberType = ruleForm.getBalanceCompareNumberType();
                    }

                    //循环转换物料单位
                    Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(wlList);
                    if (StringUtils.isNotEmpty(compareNumberType) && CollUtil.isNotEmpty(matUnitMap)) {
                        //产品组即物料产线
                        Map<String, String> sapDivisionMap = getSapDivisionMap();
                        for (AcrcFormSapData sapData : sapList) {
                            String matnr = StringUtils.trim(sapData.getMrtl());
                            MdmSapMaterialHead matHead = matHeadMap.get(matnr);
                            boolean isFixedQuanPack = false;
                            if (ObjectUtil.isNotEmpty(matHead)) {
                                //是否定量包装
                                String zbzlx = matHead.getZbzlx();
                                sapData.setFixedQuanPack(zbzlx);
                                isFixedQuanPack = StringUtils.equals(CommonConstants.YES_FLAG, zbzlx);
                            }
                            //获取物料的映射关系list
                            List<MdmSapMaterialUnit> convertList = matUnitMap.get(matnr);
                            if (ObjectUtil.isNotEmpty(matHead) && CollUtil.isNotEmpty(convertList)) {
                                String basicUnit = StringUtils.trim(matHead.getMeins());
                                //最小包装单位
                                String minUnit = StringUtils.trim(matHead.getZbunit());
                                //提单单位即销售单位
                                String bolUnit = StringUtils.trim(sapData.getSalesUnit());
                                //外包装单位
                                String packUnit = StringUtils.trim(sapData.getPackUnit());

                                //为后续处理方便，无论对账规则对账数量比较单位是什么，四种数量都需要计算
                                if (!isSplit) {
//                                    BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX, AcrcConstant.COMPARE_UNIT_BOX, convertList);
                                    BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON, AcrcConstant.COMPARE_UNIT_MT, convertList);
                                    //按吨转如果转不出来，再按千克转 2025-7-8 18:32:26
                                    if (0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sapData.getTonNum()))) {
                                        BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON, AcrcConstant.COMPARE_UNIT_KG, convertList);
                                    }
                                    BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT, minUnit, convertList);
                                    BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, bolUnit, convertList);
                                    BatchFormUtils.convertSapMatUnit(sapData, AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT, packUnit, convertList);

                                    //判断是否存在物料映射表关系
                                    BatchFormUtils.judgeSapMatTransfer(sapData, compareNumberType);

                                    //获取条码号：TASK 144699:任意单位行项目中查询字段有值，且以“69”开头，则为条码号，若找到多个，则任取一个 2024-12-20 13:58:57-ymr
                                    List<MdmSapMaterialUnit> unitList = convertList.stream().filter(
                                            unit -> StringUtils.startsWith(unit.getEan11(), AcrcConstant.SAP_BARCODE_PREFIX)).toList();
                                    if (CollUtil.isNotEmpty(unitList)) {
                                        String barcode = unitList.getFirst().getEan11();
                                        sapData.setBarCode(barcode);
                                    }
                                    //吨数:物料主数据ZSGMM018~MEINH BRGEW
                                    sapData.setTonAmt(sapData.getTonNum());
                                    //物料产线
                                    sapData.setMrtlLine(matHead.getSpart());
                                    sapData.setMrtlLineTxt(sapDivisionMap.get(matHead.getSpart()));
                                }

                                //设置对账单位
                                String acctUnit = minUnit;
                                if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON.equals(compareNumberType)) {
                                    acctUnit = AcrcConstant.COMPARE_UNIT_MT;
                                } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT.equals(compareNumberType)) {
                                    acctUnit = minUnit;
                                } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT.equals(compareNumberType)) {
                                    acctUnit = minUnit;
                                } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumberType)) {
                                    //定量包装：对账单位=最小包装单位，双方数量转成最小包装数量
                                    acctUnit = isFixedQuanPack ? minUnit : sapData.getSalesUnit();
                                }
                                sapData.setAcctUnit(acctUnit);
                                //对账数量
                                BigDecimal acctNum = sapData.getMinUnitNum();
                                if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON.equals(compareNumberType)) {
                                    acctNum = sapData.getTonNum();
                                } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumberType)) {
                                    acctNum = isFixedQuanPack ? acctNum : sapData.getSalesAmt();
                                }
                                sapData.setAcctNum(acctNum);
                            } else {
                                //未查询到物料映射表关系，需要标记
                                sapData.setNoTransRelation(1);
                            }
                        }
                    } else {
                        //未查询到物料映射表关系，需要标记
                        sapList.forEach(sap -> sap.setNoTransRelation(1));
                    }
                } else {
                    //未查询到物料映射表关系，需要标记
                    sapList.forEach(sap -> sap.setNoTransRelation(1));
                }
            }
        } catch (BeansException e) {
            log.error("convertMatUnit error", e);
            throw new ServiceException("SAP数据物料单位转换出现异常：" + e.getMessage());
        }
        return sapList;
    }

    /**
     * @MethodName: convertSapMatUnit
     * @Description: 处理物料单位转换
     * @Author: yangmingrui
     * @Date: 2024/3/26 18:08
     * @param: sapData 我司数据
     * @param: compareNumberType 对账比较数量
     * @param: targetUnit 目标单位
     * @param: convertList 物料单位转换关系
     */
    public static void convertSapMatUnit(AcrcFormSapData sapData, String compareNumberType, String targetUnit, List<MdmSapMaterialUnit> convertList) {
        //根据对账规则，转换数量及金额并保存,金额/数量
        BigDecimal sourceNum = NumberUtil.nullToZero(sapData.getSalesAmt());
        BigDecimal sourcePrice = NumberUtil.nullToZero(sapData.getUnitPrice());
        String sourceUnit = sapData.getSalesUnit();
        BigDecimal targetNum = BigDecimal.ZERO;
        BigDecimal targetPrice = BigDecimal.ZERO;
        //判断原单位和目标单位是否一致
        if (StringUtils.equalsIgnoreCase(sourceUnit, targetUnit)) {
            targetNum = sourceNum;
            targetPrice = sourcePrice;
        } else {
            /*
             * 1、找到meinh=当前单位的行，umrez1，umren1
             * 2、找到meinh=目标单位的行，umrez2，umren2
             * 目标单位数量 = 当前单位数量x  umrez1/unren1   x  umren2/umrez2
             */
            List<MdmSapMaterialUnit> sourceConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit)).toList();
            List<MdmSapMaterialUnit> targetConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), targetUnit)).toList();
            if (CollUtil.isNotEmpty(sourceConvertList) && CollUtil.isNotEmpty(targetConvertList)) {
                MdmSapMaterialUnit sourceConvert = sourceConvertList.getFirst();
                BigDecimal umrez1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmrez())));
                BigDecimal umren1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmren())));
                MdmSapMaterialUnit targetConvert = targetConvertList.getFirst();
                BigDecimal umrez2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmrez())));
                BigDecimal umren2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmren())));

                BigDecimal denominator = NumberUtil.mul(umren1, umrez2);
                if (!NumberUtil.equals(denominator, BigDecimal.ZERO)) {
                    targetNum = NumberUtil.div(NumberUtil.mul(sourceNum, umrez1, umren2), denominator, 4, RoundingMode.HALF_UP);
                    targetPrice = NumberUtil.div(NumberUtil.mul(sourcePrice, umrez1, umren2), denominator, 4, RoundingMode.HALF_UP);
                }
            }
        }

        switch (compareNumberType) {
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX -> {
                sapData.setBoxNum(targetNum);
                sapData.setBoxPrice(targetPrice);
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> {
                sapData.setTonNum(targetNum);
                sapData.setTonPrice(targetPrice);
                //如果目标单位是kg，需要用kg转吨
                if (AcrcConstant.COMPARE_UNIT_KG.equals(targetUnit)) {
                    sapData.setTonNum(NumberUtil.div(targetNum, 1000));
                    sapData.setTonPrice(NumberUtil.div(targetPrice, 1000));
                }
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> {
                //最小包装单位四舍五入保留整数位即可
                sapData.setMinUnitNum(NumberUtil.round(targetNum, 0));
                sapData.setMinUnitPrice(targetPrice);
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> {
                sapData.setBolUnitNum(targetNum);
                sapData.setBolUnitPrice(targetPrice);
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT -> {
                sapData.setPackUnitNum(targetNum);
                sapData.setPackUnitPrice(targetPrice);
            }
            default -> {
                // 处理未知类型或不做任何操作
                // 可以选择抛出异常或记录日志
            }
        }
    }

    /**
     * @MethodName: getMatHeadMap
     * @Description: 获取物料主数据Map
     * @Author: yangmingrui
     * @Date: 2024/3/25 21:06
     * @param: wlList
     * @return: java.util.Map<java.lang.String, com.ruoyi.system.api.domain.MdmSapMaterialHead>
     */
    public static Map<String, MdmSapMaterialHead> getMatHeadMap(List<String> wlList) {
        Map<String, MdmSapMaterialHead> map = new HashMap<>();
        RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
        R<List<MdmSapMaterialHead>> result = sysCommonService.getMdmSapMaterialHeadByList(wlList, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            map = result.getData().stream().collect(Collectors.toMap(
                    MdmSapMaterialHead::getMatnr, matHead -> matHead, (oldValue, newValue) -> oldValue));
        }
        return map;
    }

    /**
     * @MethodName: getMatBasicUnitMap
     * @Description: 获取物料基本单位Map
     * @Author: yangmingrui
     * @Date: 2024/3/26 15:17
     * @param: wlList
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getMatBasicUnitMap(List<String> wlList) {
        Map<String, String> map = new HashMap<>();
        RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
        R<List<MdmSapMaterialHead>> result = sysCommonService.getMdmSapMaterialHeadByList(wlList, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            map = result.getData().stream().collect(
                    Collectors.toMap(
                            matHead -> StringUtils.trim(matHead.getMatnr()),
                            matHead -> StringUtils.trim(matHead.getMeins()), (oldValue, newValue) -> oldValue));
        }
        return map;
    }

    /**
     * @MethodName: getMatUnitMap
     * @Description: 获取物料单位Map
     * @Author: yangmingrui
     * @Date: 2024/3/25 21:14
     * @param: wlList
     * @return: java.util.Map<java.lang.String, java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialUnit>>
     */
    public static Map<String, List<MdmSapMaterialUnit>> getMatUnitMap(List<String> wlList) {
        Map<String, List<MdmSapMaterialUnit>> map = new HashMap<>();
        try {
            RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
            R<List<MdmSapMaterialUnit>> result = sysCommonService.getMdmSapMaterialUnitByList(wlList, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
                for (MdmSapMaterialUnit matUnit : result.getData()) {
                    String matnr = matUnit.getMatnr();
                    //处理空格
                    matUnit.setUmrez(StringUtils.trim(matUnit.getUmrez()));
                    matUnit.setUmren(StringUtils.trim(matUnit.getUmren()));
                    List<MdmSapMaterialUnit> valueList = new ArrayList<>();
                    if (map.containsKey(matnr)) {
                        valueList = Optional.ofNullable(map.get(matnr)).orElseGet(ArrayList::new);
                    }
                    valueList.add(matUnit);
                    map.put(matnr, valueList);
                }
            }
        } catch (BeansException e) {
            log.error("获取物料单位Map失败", e);
            throw new ServiceException("获取物料单位Map失败" + e.getMessage());
        }
        return map;
    }

    /**
     * @MethodName: getMaterialAttrMap
     * @Description: 获取物料毛利管理属性Map
     * @Author: yangmingrui
     * @Date: 2025/9/5 17:10
     * @param: matnrList
     * @return: java.util.Map<java.lang.String, cn.wilmar.mdm.api.domain.MdmSapMaterialAttr>
     */
    public static Map<String, MdmSapMaterialAttr> getMaterialAttrMap(List<String> matnrList) {
        Map<String, MdmSapMaterialAttr> map = new HashMap<>();
        RemoteMdmService remoteMdmService = SpringUtil.getBean(RemoteMdmService.class);
        R<List<MdmSapMaterialAttr>> result = remoteMdmService.getMaterialAttrByList(matnrList, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            map = result.getData().stream().collect(Collectors.toMap(
                    MdmSapMaterialAttr::getMaterialCode,
                    matAttr -> matAttr,
                    (oldValue, newValue) -> oldValue));
        }
        return map;
    }

    /**
     * @return java.lang.String
     * @MethodName: convertMktMinUnit
     * @Description: 转换卖场数据最小包装单位数量
     * @Author: yangmingrui
     * @Date: 2024/4/8 15:31
     * @param: acrcRuleForm
     * @param: list
     */
    public static String convertMktUnit(String compareNumberType, List<AcrcFormMarketData> list) {
        StringBuilder sbd = new StringBuilder();
        /*
         * 2、客户数据的数量转换时，优先“客户结算单位”，未维护时，则按对账比较单位
         * 2.1、若维护【按外包装单位】：将“客户结算数量”转换成最小包装单位数量，即客户的“对账数量”为最小包装单位数量，计算数量差异时，按最小包装数量计算
         * 2.2、若维护【按提单单位】，待客户数据匹配上我司数据后
         * 2.2.1、若分组内我司数据的提单单位仅有一种，则所有数据的对账数量取最小包装单位数量，计算数量差异时，按最小包装数量计算
         * 2.2.3、若分组内我司数据的提单单位不止一种，则客户对账数量为空，需先选择客户结算单位后再转换成最小包装单位；未选择就进行勾选匹配，
         * 则报错：我司数据包含一种以上提单单位，请确认客户结算单位
         */
        //按提单单位对账的，需要在匹配上我司数据时处理
        if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumberType)) {
            List<String> wlList = list.stream().filter(
                            item -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(item.getSlDataType()))
                    .map(AcrcFormMarketData::getMrtl).distinct().toList();
            if (CollUtil.isNotEmpty(wlList)) {
                Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(wlList);
                Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(wlList);
                if (CollUtil.isNotEmpty(matHeadMap) && CollUtil.isNotEmpty(matUnitMap)) {
                    //循环转换物料单位
                    for (AcrcFormMarketData mktData : list) {
                        //只针对收退货数据，折让费用可能没有物料
                        if (AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(mktData.getSlDataType())) {
                            String matnr = StringUtils.trim(mktData.getMrtl());
                            MdmSapMaterialHead matHead = matHeadMap.get(matnr);
                            //设置最小包装单位
                            if (ObjectUtil.isNotEmpty(matHead)) {
                                //获取最小包装单位
                                String zbUnit = StringUtils.trim(matHead.getZbunit());
                                mktData.setMinUnit(zbUnit);
                                // 外包装单位
                                mktData.setPackUnit(matHead.getZwunit());
                                //是否定量包装
                                mktData.setFixedQuanPack(matHead.getZbzlx());
                            }
                            //获取物料的映射关系list
                            List<MdmSapMaterialUnit> convertList = matUnitMap.get(matnr);
                            if (ObjectUtil.isNotEmpty(matHead) && CollUtil.isNotEmpty(convertList)) {
                                String sourceUnit = BatchFormUtils.getMktSourceUnit(mktData, compareNumberType, matHead);
                                String targetUnit = BatchFormUtils.getMktTargetUnit(compareNumberType, matHead);
                                if (StringUtils.isNotEmpty(sourceUnit) && StringUtils.isNotEmpty(targetUnit)) {
                                    //根据单位转换
                                    String checkStr = BatchFormUtils.convertMktAcctUnit(
                                            mktData, sourceUnit, targetUnit, convertList);
                                    if (StringUtils.isNotEmpty(checkStr)) {
                                        sbd.append(checkStr);
                                    }
                                } else {
                                    sbd.append(matnr).append(" ");
                                }
                                //转换最小单位
                                if (StringUtils.isNotEmpty(sourceUnit) && StringUtils.isNotEmpty(mktData.getMinUnit())) {
                                    //根据单位转换，不报错
                                    BatchFormUtils.convertMktMinUnitNum(
                                            mktData, sourceUnit, mktData.getMinUnit(), convertList);
                                }
                            } else {
                                sbd.append(matnr).append(" ");
                            }
                        }
                    }
                } else {
                    //没有查询到物料转换关系
                    for (String matnr : wlList) {
                        sbd.append(matnr).append(" ");
                    }
                }
            }
        }
//        else{
//            list.forEach(item -> {
//                item.setAcctNum(item.getAmtInbox());
//            });
//        }
        //返回没有物料单位转换关系的物料
        return sbd.toString();
    }

    /**
     * @MethodName: convertMktAcctUnit
     * @Description: 处理客户物料单位转换
     * @Author: yangmingrui
     * @Date: 2025/5/26 13:30
     * @param: mktData
     * @param: compareNumberType
     * @param: sourceUnit
     * @param: targetUnit
     * @param: convertList
     */
    public static String convertMktAcctUnit(AcrcFormMarketData mktData, String sourceUnit, String targetUnit,
                                            List<MdmSapMaterialUnit> convertList) {
        StringBuilder sbd = new StringBuilder();
        //根据对账规则，转换数量及金额并保存,金额/数量
        String matnr = mktData.getMrtl();
        BigDecimal sourceNum = NumberUtil.nullToZero(mktData.getAmtInbox());
        BigDecimal targetNum = BigDecimal.ZERO;
        //判断原单位和目标单位是否一致
        if (StringUtils.equalsIgnoreCase(sourceUnit, targetUnit)) {
            targetNum = sourceNum;
            targetUnit = sourceUnit;
        } else {
            /*
             * 1、找到meinh=当前单位的行，umrez1，umren1
             * 2、找到meinh=目标单位的行，umrez2，umren2
             * 目标单位数量 = 当前单位数量x  umrez1/unren1   x  umren2/umrez2
             */
            List<MdmSapMaterialUnit> sourceConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit)).toList();
            String finalTargetUnit = targetUnit;
            List<MdmSapMaterialUnit> targetConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), finalTargetUnit)).toList();
            if (CollUtil.isNotEmpty(sourceConvertList) && CollUtil.isNotEmpty(targetConvertList)) {
                MdmSapMaterialUnit sourceConvert = sourceConvertList.getFirst();
                BigDecimal umrez1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmrez())));
                BigDecimal umren1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmren())));
                MdmSapMaterialUnit targetConvert = targetConvertList.getFirst();
                BigDecimal umrez2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmrez())));
                BigDecimal umren2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmren())));

                BigDecimal denominator = NumberUtil.mul(umren1, umrez2);
                if (!NumberUtil.equals(denominator, BigDecimal.ZERO)) {
                    targetNum = NumberUtil.div(NumberUtil.mul(sourceNum, umrez1, umren2), denominator, 4, RoundingMode.HALF_UP);
                } else {
                    //未查询到物料映射表关系，需要标记
                    sbd.append(matnr).append(" ");
                }
            } else {
                //未查询到物料映射表关系，需要标记
                sbd.append(matnr).append(" ");
            }
        }
        //设置对账数量，对账单位
        mktData.setAcctNum(targetNum);
        mktData.setAcctUnit(targetUnit);

        return sbd.toString();
    }

    /**
     * @MethodName: convertMktMinUnitNum
     * @Description: 转换物料最小包装单位数量
     * @Author: yangmingrui
     * @Date: 2025/6/6 12:56
     * @param: mktData
     * @param: sourceUnit
     * @param: targetUnit
     * @param: convertList
     * @return: java.lang.String
     */
    public static String convertMktMinUnitNum(AcrcFormMarketData mktData, String sourceUnit, String targetUnit,
                                              List<MdmSapMaterialUnit> convertList) {
        StringBuilder sbd = new StringBuilder();
        //根据对账规则，转换数量及金额并保存,金额/数量
        String matnr = mktData.getMrtl();
        BigDecimal sourceNum = NumberUtil.nullToZero(mktData.getAmtInbox());
        BigDecimal targetNum = BigDecimal.ZERO;
        //判断原单位和目标单位是否一致
        if (StringUtils.equalsIgnoreCase(sourceUnit, targetUnit)) {
            targetNum = sourceNum;
            targetUnit = sourceUnit;
        } else {
            /*
             * 1、找到meinh=当前单位的行，umrez1，umren1
             * 2、找到meinh=目标单位的行，umrez2，umren2
             * 目标单位数量 = 当前单位数量x  umrez1/unren1   x  umren2/umrez2
             */
            List<MdmSapMaterialUnit> sourceConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit)).toList();
            String finalTargetUnit = targetUnit;
            List<MdmSapMaterialUnit> targetConvertList = convertList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), finalTargetUnit)).toList();
            if (CollUtil.isNotEmpty(sourceConvertList) && CollUtil.isNotEmpty(targetConvertList)) {
                MdmSapMaterialUnit sourceConvert = sourceConvertList.getFirst();
                BigDecimal umrez1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmrez())));
                BigDecimal umren1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmren())));
                MdmSapMaterialUnit targetConvert = targetConvertList.getFirst();
                BigDecimal umrez2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmrez())));
                BigDecimal umren2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmren())));

                BigDecimal denominator = NumberUtil.mul(umren1, umrez2);
                if (!NumberUtil.equals(denominator, BigDecimal.ZERO)) {
                    targetNum = NumberUtil.div(NumberUtil.mul(sourceNum, umrez1, umren2), denominator, 4, RoundingMode.HALF_UP);
                } else {
                    //未查询到物料映射表关系，需要标记
                    sbd.append(matnr).append(" ");
                }
            } else {
                //未查询到物料映射表关系，需要标记
                sbd.append(matnr).append(" ");
            }
        }
        //设置对账数量，对账单位
        mktData.setMinUnitNum(targetNum);

        return sbd.toString();
    }

    /**
     * @MethodName: getMktSourceUnit
     * @Description: 获取客户数据原对账单位
     * @Author: yangmingrui
     * @Date: 2025/5/26 13:25
     * @param: mktData
     * @param: compareNumberType
     * @param: matHead
     * @return: java.lang.String
     */
    private static String getMktSourceUnit(AcrcFormMarketData mktData, String compareNumberType, MdmSapMaterialHead matHead) {
        String sourceUnit = StringUtils.EMPTY;
        String settlementUnit = mktData.getSettlementUnit();
        if (StringUtils.isNotEmpty(settlementUnit)) {
            sourceUnit = settlementUnit;
        } else {
            switch (compareNumberType) {
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX -> {
                    //固定单位-箱
                    sourceUnit = AcrcConstant.COMPARE_UNIT_BOX;
                }
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> {
                    //固定单位-吨
                    sourceUnit = AcrcConstant.COMPARE_UNIT_MT;
                }
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> {
                    //最小包装单位
                    sourceUnit = matHead.getZbunit();
                }
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> {
                    //按提单单位的，需要在匹配上我司数据后再做处理
                }
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT -> {
                    //外包装单位
                    sourceUnit = matHead.getZwunit();
                }
                default -> {
                    // 处理未知类型或不做任何操作
                    // 可以选择抛出异常或记录日志
                }
            }
        }
        return sourceUnit;
    }

    /**
     * @MethodName: getMktTargetUnit
     * @Description: 获取客户数据目标对账单位
     * @Author: yangmingrui
     * @Date: 2025/5/26 13:27
     * @param: compareNumberType
     * @param: matHead
     * @return: java.lang.String
     */
    private static String getMktTargetUnit(String compareNumberType, MdmSapMaterialHead matHead) {
        String targetUnit = StringUtils.EMPTY;
        switch (compareNumberType) {
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX -> {
                //最小包装单位
                targetUnit = matHead.getZbunit();
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> {
                //固定单位-吨
                targetUnit = AcrcConstant.COMPARE_UNIT_MT;
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> {
                //最小包装单位
                targetUnit = matHead.getZbunit();
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> {
                //按提单单位的，需要在匹配上我司数据后再做处理
            }
            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT -> {
                //外包装单位都是按最小包装单位对账
                targetUnit = matHead.getZbunit();
            }
            default -> {
                // 处理未知类型或不做任何操作
                // 可以选择抛出异常或记录日志
            }
        }
        return targetUnit;
    }

    /**
     * @MethodName: judgeSapMatTransfer
     * @Description: 判断我司数据物料转换系数是否存在
     * @Author: yangmingrui
     * @Date: 2024/7/15 21:19
     * @param: sapData 我司数据
     * @param: compareNumberType 对账比较数量
     */
    public static void judgeSapMatTransfer(AcrcFormSapData sapData, String compareNumberType) {
        /*
         * 1、对账单位“箱”，必须转换出箱、最小包装单位的数量;
         * 2、对账单位“最小包装单位”，必须转换出箱、最小包装单位的数量;
         * 3、对账单位“吨”，必须转换出吨的数量;
         * 4、对账单位“提单单位”，不做转换要求;
         */
        BigDecimal salesAmt = NumberUtil.nullToZero(sapData.getSalesAmt());
        BigDecimal boxNum = NumberUtil.nullToZero(sapData.getBoxNum());
        BigDecimal tonNum = NumberUtil.nullToZero(sapData.getTonNum());
        BigDecimal minUnitNum = NumberUtil.nullToZero(sapData.getMinUnitNum());
        BigDecimal packUnitNum = NumberUtil.nullToZero(sapData.getPackUnitNum());
        if (salesAmt.compareTo(BigDecimal.ZERO) != 0) {
            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumberType)) {
                if (boxNum.compareTo(BigDecimal.ZERO) == 0 || minUnitNum.compareTo(BigDecimal.ZERO) == 0) {
                    sapData.setNoTransRelation(1);
                }
            } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON.equals(compareNumberType)) {
                if (tonNum.compareTo(BigDecimal.ZERO) == 0) {
                    sapData.setNoTransRelation(1);
                }
            } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT.equals(compareNumberType)) {
                if (minUnitNum.compareTo(BigDecimal.ZERO) == 0) {
                    sapData.setNoTransRelation(1);
                }
            } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT.equals(compareNumberType)) {
                if (packUnitNum.compareTo(BigDecimal.ZERO) == 0 || minUnitNum.compareTo(BigDecimal.ZERO) == 0) {
                    sapData.setNoTransRelation(1);
                }
            }
        }
    }

    /**
     * @MethodName: getInProcItemMap
     * @Description: 获取存在草稿或审批中子流程的行项目Id
     * @Author: yangmingrui
     * @Date: 2024/4/9 16:16
     * @param: batchNo
     * @return: java.util.Map<java.lang.String, java.lang.Long>
     */
    public static Map<String, Long> getInProcItemMap(String batchNo) {
        Map<String, Long> map = new HashMap<>();
        if (StringUtils.isNotEmpty(batchNo)) {
            IAcrcFormItemProcessService acrcFormItemProcessService = SpringUtils.getBean(IAcrcFormItemProcessService.class);
            AcrcFormItemProcess filter = new AcrcFormItemProcess();
            filter.setBatchNo(batchNo);
            List<AcrcFormItemProcess> itemList = acrcFormItemProcessService.getItemProcess(filter);
            if (CollUtil.isNotEmpty(itemList)) {
                //根据单据号获取流程信息
                List<String> busidList = itemList.stream().map(AcrcFormItemProcess::getBusinessId).distinct().toList();
                if (CollUtil.isNotEmpty(busidList)) {
                    IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
                    List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
                    if (CollUtil.isNotEmpty(procList)) {
                        //获取审批中的流程信息
                        Map<String, String> statusMap = procList.stream().collect(Collectors.toMap(FlowInstance::getBusinessId, FlowInstance::getStatus, (oldValue, newValue) -> oldValue));
                        //逐一判断ItemID对应的子流程是否是草稿或者审批中状态
                        for (AcrcFormItemProcess item : itemList) {
                            String dataCatg = item.getDataCatg();
                            Long itemId = item.getItemId();
                            String key = dataCatg + AcrcConstant.STR_CONNECTOR + itemId;
                            String businessId = item.getBusinessId();
                            boolean inProc = !statusMap.containsKey(businessId) || ProcessConstants.Status.IN_PROCESS.getState().equals(statusMap.get(businessId));
                            if (inProc) {
                                map.put(key, itemId);
                            }
                        }
                    } else {
                        //如果查不到流程信息，但itemProcess有存在数据，说明全部是草稿状态
                        map = itemList.stream().collect(Collectors.toMap(item -> item.getDataCatg() + AcrcConstant.STR_CONNECTOR + item.getItemId(), AcrcFormItemProcess::getItemId, (oldValue, newValue) -> oldValue));
                    }
                }
            }
        }
        return map;
    }

    /**
     * @MethodName: isSubProcFinished
     * @Description: 判断对账批次子流程是否审批完成
     * @Author: yangmingrui
     * @Date: 2024/4/10 10:46
     * @param: batchNo 对账批次号
     * @param: excludeList 不需要判断的业务类型
     * @return: boolean
     */
    public static boolean isBatchSubProcFinished(String batchNo, List<String> excludeList) {
        /*
         * 判断子流程是否结束，可忽略前置流程的
         */
        boolean isFinished = true;
        if (StringUtils.isNotEmpty(batchNo)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            List<CommCcpHead> commHeadList = commCcpHeadService.searchCommByBatchNo(batchNo);
            if (CollUtil.isNotEmpty(commHeadList)) {
                //只校验非前置的单据
                commHeadList = commHeadList.stream().filter(obj -> 0 == NumberUtil.nullToZero(obj.getAdvance())).toList();
            }
            if (CollUtil.isNotEmpty(commHeadList)) {
                //根据单据号获取流程信息
                List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).distinct().toList();
                if (CollUtil.isNotEmpty(busidList)) {
                    IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
                    List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
                    if (CollUtil.isNotEmpty(procList)) {
                        //获取审批中的流程信息
                        Map<String, String> statusMap = procList.stream().collect(Collectors.toMap(FlowInstance::getBusinessId, FlowInstance::getStatus, (oldValue, newValue) -> oldValue));
                        //逐一判断ItemID对应的子流程状态
                        for (CommCcpHead item : commHeadList) {
                            String businessId = item.getBusinessId();
                            String busType = item.getBusinessType();
                            if (!excludeList.contains(busType)) {
                                //作废和审批完成都算审批结束
                                isFinished = statusMap.containsKey(businessId) &&
                                        (ProcessConstants.Status.COMPLETED.getState().equals(statusMap.get(businessId))
                                                || ProcessConstants.Status.CANCELED.getState().equals(statusMap.get(businessId)));
                                if (!isFinished) {
                                    //只要有一个不是审批完成就不用继续判断
                                    break;
                                }
                            }
                        }
                    } else {
                        //在有itemProcess数据的情况下，如果查不到流程信息，说明全部是草稿状态
                        isFinished = false;
                    }
                }
            }
        }
        return isFinished;
    }

    public static boolean isValidForSubmitBatch(String batchNo, List<String> excludeList) {
        /*
         * 判断子流程是否结束，可忽略前置流程的
         */
        boolean isFinished = true;
        if (StringUtils.isNotEmpty(batchNo)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            List<CommCcpHead> commHeadList = commCcpHeadService.searchCommByBatchNo(batchNo);
            if (CollUtil.isNotEmpty(commHeadList)) {
                Map<String, DiffFormBatchHead> diffHeadMap = getDiffHeadMap(batchNo);
                //根据单据号获取流程信息
                List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).distinct().toList();
                if (CollUtil.isNotEmpty(busidList)) {
                    IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
                    List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
                    if (CollUtil.isNotEmpty(procList)) {
                        //获取审批中的流程信息
                        Map<String, String> statusMap = procList.stream().collect(Collectors.toMap(FlowInstance::getBusinessId, FlowInstance::getStatus, (oldValue, newValue) -> oldValue));
                        //逐一判断ItemID对应的子流程状态
                        for (CommCcpHead item : commHeadList) {
                            String businessId = item.getBusinessId();
                            String procType = item.getProcType();
                            String busType = item.getBusinessType();
                            int backBatchFlag = diffHeadMap.containsKey(businessId) ? diffHeadMap.get(businessId).getBackBatchFlag() : 0;
                            if (!excludeList.contains(busType)) {
                                //作废和审批完成都算审批结束
                                if(StringUtils.equalsAny(procType, AcrcProcTypeEnum.AR04.getProcType(),AcrcProcTypeEnum.AR05.getProcType(),
                                        AcrcProcTypeEnum.AR06.getProcType())){
                                    //借贷项回写完成即可
                                    isFinished = (statusMap.containsKey(businessId) &&
                                            (ProcessConstants.Status.COMPLETED.getState().equals(statusMap.get(businessId))
                                                    || ProcessConstants.Status.CANCELED.getState().equals(statusMap.get(businessId))))
                                    || SpreadConstant.BACK_BATCH_FLAG_YES == backBatchFlag;
                                }else{
                                    isFinished = statusMap.containsKey(businessId) &&
                                            (ProcessConstants.Status.COMPLETED.getState().equals(statusMap.get(businessId))
                                                    || ProcessConstants.Status.CANCELED.getState().equals(statusMap.get(businessId)));
                                }
                                if (!isFinished) {
                                    //只要有一个不是审批完成就不用继续判断
                                    break;
                                }
                            }
                        }
                    } else {
                        //在有itemProcess数据的情况下，如果查不到流程信息，说明全部是草稿状态
                        isFinished = false;
                    }
                }
            }
        }
        return isFinished;
    }

    public static Map<String, DiffFormBatchHead> getDiffHeadMap(String batchNo){
        if(StringUtils.isEmpty(batchNo)){
            return Collections.emptyMap();
        }
        IDiffFormBatchHeadService diffFormBatchHeadService = SpringUtils.getBean(IDiffFormBatchHeadService.class);
        List<DiffFormBatchHead> diffHeadList = diffFormBatchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .eq(DiffFormBatchHead::getBatchNo, batchNo));
        if(CollUtil.isEmpty(diffHeadList)){
            return Collections.emptyMap();
        }
        return diffHeadList.stream().collect(Collectors.toMap(DiffFormBatchHead::getBusinessId, diffHead -> diffHead));
    }

    /**
     * @MethodName: convertSapToItemProc
     * @Description: 将sap数据转换为子流程信息
     * @Author: yangmingrui
     * @Date: 2024/4/15 18:00
     * @param: procType
     * @param: sapData
     * @return: cn.wilmar.acrc.api.domain.AcrcFormItemProcess
     */
    public static AcrcFormItemProcess convertSapToItemProc(AcrcFormSapData sapData) {
        AcrcFormItemProcess itemProcess = new AcrcFormItemProcess();
        if (ObjectUtil.isNotNull(sapData)) {
            itemProcess.setItemId(sapData.getId());
            itemProcess.setBatchNo(sapData.getBatchNo());
            itemProcess.setBusinessId(null);
            itemProcess.setDataCatg(AcrcConstant.ACCT_DATA_TYPE_SAP);
        }
        return itemProcess;
    }

    /**
     * @MethodName: convertMktToItemProc
     * @Description: 将客户数据转换为子流程信息
     * @Author: yangmingrui
     * @Date: 2024/4/15 18:01
     * @param: procType
     * @param: mktData
     * @return: cn.wilmar.acrc.api.domain.AcrcFormItemProcess
     */
    public static AcrcFormItemProcess convertMktToItemProc(AcrcFormMarketData mktData) {
        AcrcFormItemProcess itemProcess = new AcrcFormItemProcess();
        if (ObjectUtil.isNotNull(mktData)) {
            itemProcess.setItemId(mktData.getId());
            itemProcess.setBatchNo(mktData.getBatchNo());
            itemProcess.setBusinessId(null);
            itemProcess.setDataCatg(AcrcConstant.ACCT_DATA_TYPE_MARKET);
        }
        return itemProcess;
    }

    /**
     * @MethodName: getGrpNoMap
     * @Description: 获取对账批次下 对账关键字——分组编码对应关系
     * @Author: yangmingrui
     * @Date: 2024/4/17 17:50
     * @param: batchNo
     * @return: java.util.Map<java.lang.String, java.lang.Integer>
     */
    public static Map<String, Integer> getGrpNoMap(String batchNo, boolean fromMaster) {
        Map<String, Integer> map = new HashMap<>();
        if (StringUtils.isNotEmpty(batchNo)) {
            //获取对账批次我司数据
            IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
            List<AcrcFormSapData> sapList = fromMaster ? sapDataService.queryFormSapDataFromMaster(batchNo, null)
                    : sapDataService.queryFormSapData(batchNo, null);
            if (CollUtil.isNotEmpty(sapList)) {
                //获取我司数据中的对账关键字——分组编码对应关系
                map = sapList.stream().collect(
                        Collectors.toMap(AcrcFormSapData::getMtchKey, data -> data.getGroupNo() != null ? data.getGroupNo() : 0, (oldValue, newValue) -> oldValue));
            }

            //获取对账批次卖场数据
            IAcrcFormMarketDataService acrcFormMarketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
            List<AcrcFormMarketData> mktList = fromMaster ? acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null)
                    : acrcFormMarketDataService.queryFormMarketData(batchNo, null);
            if (CollUtil.isNotEmpty(mktList)) {
                //将卖场数据中的对账关键字——分组编码对应关系合并到map中
                Map<String, Integer> tmpMap = mktList.stream().collect(
                        Collectors.toMap(AcrcFormMarketData::getMtchKey, data -> data.getGroupNo() != null ? data.getGroupNo() : 0, (oldValue, newValue) -> oldValue));
                map.putAll(tmpMap);
            }
        }
        return map;
    }

    /**
     * @MethodName: getBatchGrpNo
     * @Description: 获取对账批次分组编号
     * @Author: yangmingrui
     * @Date: 2024/4/17 19:04
     * @param: map
     * @return: java.lang.Integer
     */
    public static Integer getBatchGrpNo(Map<String, Integer> map, String acctKey, boolean genNew) {
        Integer grpNo = 1;
        if (null != map) {
            if (map.containsKey(acctKey) && !genNew) {
                grpNo = map.get(acctKey);
            } else {
                // 使用Stream API找到最大值
                Optional<Integer> maxValueOptional = map.values().stream()
                        .max(Integer::compareTo);

                if (maxValueOptional.isPresent()) {
                    int maxValue = maxValueOptional.get();
                    grpNo = maxValue + 1;
                }

                //重新生成的分组编号放入map
                map.put(acctKey, grpNo);
            }
        } else {
            //如果Map为空，则生成一个，并将数据放入map
            map = new HashMap<>();
            map.put(acctKey, grpNo);
        }
        return grpNo;
    }

    /**
     * @MethodName: getAcctKey
     * @Description: 获取对账关键字
     * @Author: yangmingrui
     * @Date: 2024/4/17 21:16
     * @param: batchHead
     * @param: dataType
     * @param: obj
     * @param: mrtlMap
     * @return: java.lang.String
     */
    public static String getAcctKey(AcrcFormBatchHead batchHead, String dataType, Object obj, Map<String, Integer> mrtlMap, boolean onlyByRule) {
        try {
            //对账规则
            boolean mtchByMrtl = batchHead.isMtchByMrtl();
            String acctRule = BatchFormUtils.replaceRuleByMrtl(mtchByMrtl, batchHead.getBalanceAccountRule());
            //子流程信息表
            Map<String, String> itemMap = new HashMap<>();
            GenAcctKeyParamVO paramVO = new GenAcctKeyParamVO();
            paramVO.setAcctRule(acctRule);
            paramVO.setObj(obj);
            paramVO.setDataType(dataType);
            paramVO.setItemMap(itemMap);
            paramVO.setMrtlMap(mrtlMap);
            paramVO.setOnlyByRule(mtchByMrtl || onlyByRule);
            return BatchFormUtils.genAcrcCompareKey(paramVO);
        } catch (Exception e) {
            throw new ServiceException(e.toString());
        }
    }

    /**
     * @MethodName: disposeZdf
     * @Description: 处理zdf信息，将提单及对应的调整单合并一行显示
     * @Author: yangmingrui
     * @Date: 2024/4/22 21:31
     * @param: bukrs 公司代码
     * @param: list 我司数据list
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> disposeZdf(String bukrs, List<AcrcFormSapData> list) {
        if (CollUtil.isNotEmpty(list)) {
            // 创建可修改的新列表（关键修复）
            List<AcrcFormSapData> modifiableList = new ArrayList<>(list);
            //公司类型
            int gsType = BatchFormUtils.getGsType(bukrs);
            //过滤出调整的提单
            List<AcrcFormSapData> tzList = modifiableList.stream().filter(obj ->
                    isZdfDelvo(obj.getOrderType()) || isOverDelivery(obj.getOrderType())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(tzList)) {
                //查询对账规则关键字，对账关键字，调整单都要替换为原提单的
                IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
                List<MasterData> acctRuleFieldList = acrcMdmService.loadDictData(DictConstant.BALANCE_ACCOUNT_RULE);
                //查询之前批次，相同客户的我司数据
                List<AcrcFormSapData> batchSapList = BatchFormUtils.querySameCustSapData(modifiableList);
                //原提单及对应调整单合并处理
                for (int i = tzList.size() - 1; i >= 0; i--) {
                    AcrcFormSapData sap = tzList.get(i);
                    String bolNo = sap.getBolNo();
                    String bolItemNo = sap.getBolItemNo();
                    String charg = sap.getCharg();
                    String invoiceItem = sap.getInvoiceItem();
                    boolean isZdfDelvo = isZdfDelvo(sap.getOrderType());
                    boolean isOverDelivery = isOverDelivery(sap.getOrderType());
                    //获取调整单对应的原提单信息:调整提单的charg字段等于原提单提单号，调整提单的系统发票行项目号等于原提单的系统发票行项目号
                    AcrcFormSapData originDelvoInfo = modifiableList.stream().filter(bean -> StringUtils.equals(charg, bean.getBolNo()) &&
                            StringUtils.equals(invoiceItem, bean.getInvoiceItem())).findFirst().orElse(null);
                    if (null == originDelvoInfo) {
                        //查询原提单是否已经在之前的批次中
                        originDelvoInfo = batchSapList.stream().filter(bean -> StringUtils.equals(charg, bean.getBolNo()) &&
                                StringUtils.equals(invoiceItem, bean.getInvoiceItem())).findFirst().orElse(null);
                    }
                    if (ObjectUtil.isNotNull(originDelvoInfo)) {
                        /*
                         * task-136609:以上注释代码修改如下：
                         * 退货调整单、销售调整单与原单拆分成2行
                         * 调整单的提单号由原单的提单号替代
                         * 2024-10-17 09:47:10-ymr
                         */
                        String originBolNo = originDelvoInfo.getBolNo();
                        String originBolItemNo = originDelvoInfo.getBolItemNo();
                        Date pgiDate = originDelvoInfo.getPgiDate();
                        sap.setBolNo(originBolNo);
                        sap.setBolItemNo(originBolItemNo);
                        sap.setZdfBolNo(bolNo);
                        sap.setZdfBolItemNo(bolItemNo);
                        sap.setPgiDate(pgiDate);
                        if (isZdfDelvo) {
                            sap.setDataTypeFlag(AcrcConstant.DATA_TYPE_FLAG_TZ);
                        }
                        if (isOverDelivery) {
                            sap.setDataTypeFlag(AcrcConstant.DATA_TYPE_FLAG_OD);
                        }
                        //对账关键字，调整单都要替换为原提单的
                        if (CollUtil.isNotEmpty(acctRuleFieldList)) {
                            for (MasterData mstData : acctRuleFieldList) {
                                String attrName = mstData.getValue();
                                if (StringUtils.isNotEmpty(attrName)) {
                                    BeanUtil.setProperty(sap, attrName, BeanUtil.getProperty(originDelvoInfo, attrName));
                                    if ("poNo".equals(attrName)) {
                                        BeanUtil.setProperty(sap, "newPoNo", BeanUtil.getProperty(originDelvoInfo, "newPoNo"));
                                    }
                                }
                            }
                        }

                    } else {
                        //如果没找到原提单，说明原提单没有推送或者其他异常，调整单的提单号无法更新为原提单的提单号，该数据不能出现在待对账数据中，需要移除
                        modifiableList.remove(sap);
                    }
                }
            }

            /*
             * 处理退货，对订单类型为**30的单据，销售订单IDOC vgbel&vgpos有值的即为参照创建的退货单，
             * vgbel&vgpos的值即为原单的系统发票号+发票行项目，将退货单的订单号、提单号、采购订单号覆盖成与原单一致；
             * vgbel&vgpos无值的，不做处理
             */
//            disposeSalesReturnSo(modifiableList);
            return modifiableList;
        }
        return list;
    }

    /**
     * @MethodName: triggerSubProcess
     * @Description: 触发子流程
     * @Author: yangmingrui
     * @Date: 2024/4/23 19:59
     * @param: batchNo
     * @param: fromMaster
     * @param: msgList
     * @return: boolean
     */
    public static boolean triggerSubProcess(String batchNo, boolean fromMaster, List<String> msgList) throws Exception {
        boolean rs = true;
        if (StringUtils.isNotEmpty(batchNo)) {
            //查询对账批次抬头信息
            IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            AcrcFormBatchHead head = batchHeadService.queryFormBatchHead(batchNo);
            if (ObjectUtil.isNotEmpty(head)) {
                String salesOrg = head.getSalesOrg();
                String compareNumberType = head.getBalanceCompareNumberType();
                //查询我司数据
                IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                List<AcrcFormSapData> sapList = fromMaster ?
                        sapDataService.queryFormSapDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                        : sapDataService.queryFormSapData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                //查询客户数据
                IAcrcFormMarketDataService mktDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
                List<AcrcFormMarketData> mktList = fromMaster ?
                        mktDataService.queryFormMarketDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                        : mktDataService.queryFormMarketData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);

                //判断是否存在未匹配数据
                if (CollUtil.isNotEmpty(sapList) || CollUtil.isNotEmpty(mktList)) {
                    //获取审批中的子流程信息，用以判断已经有审批中子流程的行项目，不能重复发起
                    Map<String, Long> inProcMap = BatchFormUtils.getInProcItemMap(batchNo);
                    //未理货，只针对我方数据发起，触发条件：不存在量差，只是未理货的(即不存在系统发票)
                    //未理货，只针对我方数据发起，触发条件：不存在系统发票-Task 129044 发起未理货流程逻辑调整-xinpu20240805
                    boolean existUnTally = false;
                    //只要是未理货数据都要触发量差，不论提单类型为**02的数据
                    boolean lcExistUnTally = false;
                    if (CollUtil.isNotEmpty(sapList)) {
                        // 触发未理货流程时，只推送提单类型为**02的数据
                        String tallyLfart = getTallyBillType(salesOrg);
                        List<AcrcFormSapData> unTallylist = sapList.stream()
                                .filter(sap -> StringUtils.isEmpty(sap.getSysInvoice()) && StringUtils.equals(tallyLfart, sap.getLfart())).toList();
                        if (CollUtil.isNotEmpty(unTallylist)) {
                            existUnTally = true;
                            //触发未理货流程
                            rs = BatchFormUtils.triggerUnTallyProc(head, inProcMap, unTallylist, msgList);
                        }

                        lcExistUnTally = sapList.stream().anyMatch(sap -> StringUtils.isEmpty(sap.getSysInvoice()));
                    }

                    //判断是否触发量差,有审批中的则不触发量差(没有量差只是未理货的数据也要触发量差)
                    boolean rs1 = hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH);
                    boolean rs2 = BatchFormUtils.hasQuanDiff(compareNumberType, sapList, mktList);
                    log.info("触发量差判断batchNo={}=hasInProcFlow={}=hasQuanDiff={}=lcExistUnTally={}", batchNo, rs1, rs2, lcExistUnTally);
                    if (!hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH) && (BatchFormUtils.hasQuanDiff(compareNumberType, sapList, mktList) || lcExistUnTally)) {
                        rs = BatchFormUtils.triggerUnMtchProc(head, msgList);
                    }

                    /*
                     * 触发价差流程条件：
                     * 1、没有未理货的;
                     * 2、并且没有量差；
                     * 3、（完全没量差或者有量差，但量差流程处理完成或者说没有量差&&(没有量差流程或者量差流程审批完成)）才可以触发
                     * 4、触发过价差的也不能再次触发
                     */
                    boolean q1 = hasUntallyData(sapList);
                    boolean q2 = hasQuanDiff(compareNumberType, sapList, mktList);
                    log.info("触发价差判断batchNo={}=hasUntallyData={}=hasQuanDiff={}-{}-{}", batchNo, q1, q2, CollUtil.isNotEmpty(sapList), CollUtil.isNotEmpty(mktList));
                    log.info("触发价差判断batchNo={}=是否有审批中未理货{}，是否有审批中量差{}", batchNo, hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_UNTALLY), hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH));
                    if (!hasUntallyData(sapList) && !hasQuanDiff(compareNumberType, sapList, mktList)
                            && !hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_UNTALLY)
                            && !hasInProcFlow(batchNo, AcrcConstant.BUSINESS_TYPE_MATCH)
                            && !hasInProcFlowByProcType(batchNo, SpreadConstant.PROC_TYPE)
                            && CollUtil.isNotEmpty(sapList) && CollUtil.isNotEmpty(mktList)) {
                        rs = BatchFormUtils.triggerPriceDiffProc(head, inProcMap, sapList, mktList, msgList);
                    }

                    //触发票折流程 暂时注释
                    if (BatchFormUtils.isBillProcOnline()) {
                        boolean existPz  = CollUtil.isNotEmpty(mktList)
                                && mktList.stream().anyMatch(item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()));
                        boolean existInProcPz = hasInProcFlowByProcType(batchNo, AcrcProcTypeEnum.AR05.getProcType());
                        log.info("触发票折判断batchNo= {} =是否存在票折数据={}=是否有审批中票折流程={}", batchNo, existPz, existInProcPz);
                        List<AcrcFormMarketData> pzList = BatchFormUtils.getBillDiscountData(batchNo);
                        if(CollUtil.isNotEmpty(mktList)
                                && mktList.stream().anyMatch(item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))
//                                && !hasInProcFlowByProcType(batchNo, AcrcProcTypeEnum.AR05.getProcType())
                                && CollUtil.isNotEmpty(pzList)
                        ){
//                            rs = BatchFormUtils.triggerInvoiceDiscProc(head, inProcMap, mktList, msgList);
                            rs = BatchFormUtils.triggerBillDiscountProc(head, pzList, msgList);
                        }
                    }else{
                        log.info("触发票折判断batchNo= {} =票折流程未上线", batchNo);
                    }
                }
            }
        }
        return rs;
    }

    /**
     * @param salesOrg 销售组织
     * @return java.lang.String
     * @Description 根据销售组织获取可理货的提单类型
     * @Author xinpu
     * @Date 2024-09-09 15:41
     */
    public static String getTallyBillType(String salesOrg) {
        return String.join(AcrcConstant.EMPTY_STRING, salesOrg.substring(0, 2), AcrcConstant.UNTALLY_DELVO_SUFFIX);
    }

    /**
     * @MethodName: triggerUnTallyProc
     * @Description: 触发未理货跟进流程
     * @Author: yangmingrui
     * @Date: 2024/4/23 20:49
     * @param: head
     * @param: inProcMap
     * @param: sapList
     * @param: msgList
     * @return: boolean
     */
    private static boolean triggerUnTallyProc(AcrcFormBatchHead head, Map<String, Long> inProcMap,
                                              List<AcrcFormSapData> sapList, List<String> msgList) {
        boolean rs = true;
        String prefix = "生成量差流程-未理货数据跟进";
        try {
            //表单信息赋值
            //行项目信息
            List<DiffFormTally> itemList = new ArrayList<>();
            //行项目子流程信息
            List<AcrcFormItemProcess> itemProcList = new ArrayList<>();
            List<AcrcFormSapData> tmpList = sapList.stream().filter(obj -> !inProcMap.containsKey(
                    AcrcConstant.ACCT_DATA_TYPE_SAP + AcrcConstant.STR_CONNECTOR + obj.getId())).toList();
            if (CollUtil.isNotEmpty(tmpList)) {
                tmpList.forEach(bean -> {
                    DiffFormTally item = BatchFormUtils.assignUnTallyItem(bean);
                    itemList.add(item);
                    AcrcFormItemProcess itemProc = BatchFormUtils.convertSapToItemProc(bean);
                    itemProc.setProcType(AcrcProcTypeEnum.AR03.getProcType());
                    itemProc.setBusinessType(AcrcConstant.BUSINESS_TYPE_UNTALLY);
                    itemProcList.add(itemProc);
                });
            }

            //触发流程
            if (CollUtil.isNotEmpty(itemList)) {
                //若有审批中的未理货流程则直接加入原流程，若无审批中的未理货流程，则另起一个未理货流程
                String inProcBusId = getInProcBusinessId(head.getBatchNo(), AcrcConstant.BUSINESS_TYPE_UNTALLY);
                if (StringUtils.isNotEmpty(inProcBusId)) {
                    IAcrcBatchFormUtilService acrcBatchFormUtilService = SpringUtils.getBean(IAcrcBatchFormUtilService.class);
                    acrcBatchFormUtilService.joinSpecUntallyProc(inProcBusId, itemList, itemProcList);
                } else {
                    IDiffFormTallyService diffFormTallyService = SpringUtils.getBean(IDiffFormTallyService.class);
                    //表单信息赋值
                    TallyVo formVo = new TallyVo();
                    CommCcpHead tallyHead = BatchFormUtils.assignCommHead(head);
                    formVo.setHead(tallyHead);
                    formVo.setItems(itemList);
                    formVo.setItemProcesslist(itemProcList);
                    rs = diffFormTallyService.createForm(formVo);
                    //返回消息处理
                    String businessId = tallyHead.getBusinessId();
                    String busInfo = rs ? "成功，单据号：" + businessId : "失败";
                    String msg = prefix + busInfo;
                    log.info("对账批次{}，触发未理货流程返回信息:{}", head.getBatchNo(), msg);
                    msgList.add(msg);
                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_UNTALLY, msg, msgType);
                }

            }
        } catch (Exception e) {
            rs = false;
            String errorInfo = prefix + "异常";
            msgList.add(String.join(AcrcRuleConstant.DELIMITER_CN, errorInfo, e.getMessage()));
            log.error("触发未理货流程异常", e);
            //保存日志
            BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_UNTALLY, JSONUtil.toJsonStr(msgList), AcrcConstant.MSG_TYPE_ERROR);
        }
        return rs;
    }

    /**
     * @MethodName: triggerUnMtchProc
     * @Description: 触发无法匹配数据跟进流程
     * @Author: yangmingrui
     * @Date: 2024/4/23 21:27
     * @param: head
     * @param: msgList
     * @return: boolean
     */
    public static boolean triggerUnMtchProc(AcrcFormBatchHead head, List<String> msgList) {
        boolean rs = true;
        String prefix = "生成量差流程-无法匹配数据跟进";
        try {
            //触发流程
            MatchVo formVo = new MatchVo();
            CommCcpHead commHead = BatchFormUtils.assignCommHead(head);
            DiffFormBatchHead quanDiffHead = BatchFormUtils.assignQuanDiffHead(head);
            formVo.setFormBatchHead(quanDiffHead);
            formVo.setHead(commHead);
            IHandleMatchService handleMatchService = SpringUtils.getBean(IHandleMatchService.class);
            rs = handleMatchService.createForm(formVo);
            //返回消息处理
            String businessId = quanDiffHead.getBusinessId();
            String busInfo = rs ? "成功，单据号：" + businessId : "失败";
            String msg = prefix + busInfo;
            log.info("对账批次{}，触发量差流程返回信息:{}", head.getBatchNo(), msg);
            msgList.add(msg);
            //保存日志
            String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
            BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_UNMATCH, msg, msgType);
        } catch (Exception e) {
            rs = false;
            String errorInfo = prefix + "异常";
            msgList.add(String.join(AcrcRuleConstant.DELIMITER_CN, errorInfo, e.getMessage()));
            log.error("触发无法匹配流程异常", e);
            //保存日志
            BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_UNMATCH, JSONUtil.toJsonStr(msgList), AcrcConstant.MSG_TYPE_ERROR);
        }
        return rs;
    }

    /**
     * @MethodName: triggerPriceDiffProc
     * @Description: 触发价差流程
     * @Author: yangmingrui
     * @Date: 2024/4/23 21:48
     * @param: head
     * @param: inProcMap
     * @param: sapList
     * @param: mktList
     * @param: msgList
     * @return: boolean
     */
    public static boolean triggerPriceDiffProc(AcrcFormBatchHead head, Map<String, Long> inProcMap,
                                               List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList, List<String> msgList) {
        boolean rs = true;
        String prefix = "生成价差流程-";
        String preType = 1 == NumberUtil.nullToZero(head.getPreInvoice()) ? "前置" : "非前置";
        try {
            //获取价差我司数据
            List<AcrcFormSapData> tmpSapList = sapList.stream().filter(
                    obj -> !inProcMap.containsKey(
                            AcrcConstant.ACCT_DATA_TYPE_SAP + AcrcConstant.STR_CONNECTOR + obj.getId()) &&
                            0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(obj.getDiffMoney()))).toList();
            //获取价差客户数据
            List<AcrcFormMarketData> tmpMktList = mktList.stream().filter(
                    obj -> !inProcMap.containsKey(
                            AcrcConstant.ACCT_DATA_TYPE_MARKET + AcrcConstant.STR_CONNECTOR + obj.getId()) &&
                            //必须是收退货结算单
                            AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(obj.getSlDataType()) &&
                            0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(obj.getDiffMoney()))).toList();
            if (CollUtil.isNotEmpty(tmpSapList) && CollUtil.isNotEmpty(tmpMktList)) {
                String priceGrp = BatchFormUtils.getPricGrp(head.getSalesOrg(), head.getCust(), head.getBu());
                //生成价差流程行项目信息
                List<DiffFormSpreadBatch> itemList = new ArrayList<>();
                //行项目子流程信息
                List<AcrcFormItemProcess> itemProcList = new ArrayList<>();
                if (CollUtil.isNotEmpty(tmpSapList)) {
                    tmpSapList.forEach(bean -> {
                        DiffFormSpreadBatch item = BatchFormUtils.assignPriceDiffBySap(head, bean);
                        if (StringUtils.isEmpty(item.getPriceGrp())) {
                            item.setPriceGrp(priceGrp);
                        }
                        itemList.add(item);
                        AcrcFormItemProcess itemProc = BatchFormUtils.convertSapToItemProc(bean);
                        itemProc.setProcType(AcrcProcTypeEnum.AR03.getProcType());
                        itemProc.setBusinessType(AcrcConstant.BUSINESS_TYPE_MATCH);
                        itemProcList.add(itemProc);
                    });
                    //处理转换系数
                    BatchFormUtils.handlePriceDiffConvertFactor(itemList);
                }

                if (CollUtil.isNotEmpty(tmpMktList)) {
                    tmpMktList.forEach(bean -> {
                        DiffFormSpreadBatch item = BatchFormUtils.assignPriceDiffByMkt(head, bean);
                        itemList.add(item);
                        AcrcFormItemProcess itemProc = BatchFormUtils.convertMktToItemProc(bean);
                        itemProcList.add(itemProc);
                    });
                }

                if (CollUtil.isNotEmpty(itemList)) {
                    SpreadVo formVo = new SpreadVo();
                    CommCcpHead commHead = BatchFormUtils.assignCommHead(head);
                    formVo.setHead(commHead);
                    DiffFormBatchHead priceDiffHead = BatchFormUtils.assignQuanDiffHead(head);
                    formVo.setFormBatchHead(priceDiffHead);
                    formVo.setItems(itemList);
                    formVo.setItemProcesslist(itemProcList);
                    IHandleSpreadService handleSpreadService = SpringUtils.getBean(IHandleSpreadService.class);
                    rs = handleSpreadService.createForm(formVo);
                    //返回消息处理
                    String businessId = priceDiffHead.getBusinessId();
                    String busInfo = rs ? "成功，单据号：" + businessId : "失败";
                    String msg = prefix + preType + busInfo;
                    log.info("对账批次{}，触发价差流程返回信息:{}", head.getBatchNo(), msg);
                    msgList.add(msg);
                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_PRICE_DIFF, msg, msgType);
                }
            } else {
                String msg = prefix + preType + "失败，我司及卖场数据不能为空！";
//                msgList.add(msg);
                //保存日志
                BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_PRICE_DIFF, msg, AcrcConstant.MSG_TYPE_ERROR);
            }
        } catch (Exception e) {
            rs = false;
            String errorInfo = prefix + preType + "异常";
            msgList.add(String.join(AcrcRuleConstant.DELIMITER_CN, errorInfo, e.getMessage()));
            log.error("触发价差流程异常", e);
            //保存日志
            BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_PRICE_DIFF, JSONUtil.toJsonStr(msgList), AcrcConstant.MSG_TYPE_ERROR);
        }
        return rs;
    }

    /**
     * @MethodName: getPricGrp
     * @Description: 获取价格组
     * @Author: yangmingrui
     * @Date: 2025/9/24 14:55
     * @param: vkorg
     * @param: kunnr
     * @param: bu
     * @return: java.lang.String
     */
    public static String getPricGrp(String vkorg, String kunnr, String bu) {
        String orderChannel = StringUtils.EMPTY;
        MdmCustomerSales custSalesData = BatchFormUtils.queryMdmCustSales(
                vkorg, BatchFormUtils.getBukrsByVkorg(vkorg), kunnr, bu);
        if (ObjectUtil.isNotNull(custSalesData)) {
            orderChannel = custSalesData.getKonda();
        }
        return orderChannel;
    }

    /**
     * @MethodName: triggerInvoiceDiscProc
     * @Description: 触发票折流程
     * @Author: yangmingrui
     * @Date: 2024/12/6 13:47
     * @param: head 对账批次抬头
     * @param: inProcMap 审批中行项目信息
     * @param: mktList 客户数据
     * @param: msgList 处理消息
     * @return: boolean
     */
    public static boolean triggerInvoiceDiscProc(AcrcFormBatchHead head, Map<String, Long> inProcMap,
                                                 List<AcrcFormMarketData> mktList, List<String> msgList) {
        boolean rs = true;
        String prefix = "生成票折流程-";
        String preType = 1 == NumberUtil.nullToZero(head.getPreInvoice()) ? "前置" : "非前置";
        try {
            if (CollUtil.isNotEmpty(mktList)) {
                List<AcrcFormMarketData> tmpList = mktList.stream().filter(
                        obj -> !inProcMap.containsKey(
                                AcrcConstant.ACCT_DATA_TYPE_MARKET + AcrcConstant.STR_CONNECTOR + obj.getId()) &&
                                //必须是折让费用
                                AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(obj.getSlDataType())).toList();
                //生成票折流程行项目信息
                List<DiffFormBillItem> itemList = new ArrayList<>();
                //行项目子流程信息
                List<AcrcFormItemProcess> itemProcList = new ArrayList<>();
                String settlementNo = null;
                if (CollUtil.isNotEmpty(tmpList)) {
                    settlementNo = tmpList.get(0).getDocNo();
                    tmpList.forEach(bean -> {
                        DiffFormBillItem item = BatchFormUtils.assignInvoiceDiscByMkt(head, bean);
                        itemList.add(item);
                        AcrcFormItemProcess itemProc = BatchFormUtils.convertMktToItemProc(bean);
                        itemProcList.add(itemProc);
                    });
                }

                if (CollUtil.isNotEmpty(itemList)) {
                    DiffBillVo formVo = new DiffBillVo();
                    CommCcpHead commHead = BatchFormUtils.assignCommHead(head);
                    formVo.setHead(commHead);
                    DiffFormBatchHead invoiceDiscHead = BatchFormUtils.assignQuanDiffHead(head);
                    invoiceDiscHead.setSettlementNo(settlementNo);
                    formVo.setFormBatchHead(invoiceDiscHead);
                    formVo.setItems(itemList);
                    formVo.setItemProcesslist(itemProcList);
                    IHandleBillItemService handleBillService = SpringUtils.getBean(IHandleBillItemService.class);
                    rs = handleBillService.createForm(formVo);
                    //返回消息处理
                    String businessId = invoiceDiscHead.getBusinessId();
                    String busInfo = rs ? "成功，单据号：" + businessId : "失败";
                    String msg = prefix + preType + busInfo;
                    log.info("对账批次{}，触发票折流程返回信息:{}", head.getBatchNo(), msg);
                    msgList.add(msg);
                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, msg, msgType);
                }
            } else {
                String msg = prefix + preType + "失败，卖场数据不能为空！";
                msgList.add(msg);
                //保存日志
                BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, msg, AcrcConstant.MSG_TYPE_ERROR);
            }
        } catch (Exception e) {
            rs = false;
            String errorInfo = prefix + preType + "异常";
            msgList.add(String.join(AcrcRuleConstant.DELIMITER_CN, errorInfo, e.getMessage()));
            log.error("触发票折流程异常", e);
            //保存日志
            BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, JSONUtil.toJsonStr(msgList), AcrcConstant.MSG_TYPE_ERROR);
        }
        return rs;
    }

    /**
     * @MethodName: getBillDiscountData
     * @Description: 获取满足触发票折流程的卖场数据
     * @Author: yangmingrui
     * @Date: 2026/2/9 16:43
     * @param: batchNo
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     *
     */
    public static List<AcrcFormMarketData> getBillDiscountData(String batchNo){
        //获取未触发票折流程的数据：排除已经触发票折在审批中或者审批完成的数据
        if(StringUtils.isEmpty(batchNo)){
            return Collections.emptyList();
        }

        IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
        List<AcrcFormMarketData> mktList = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_DISCOUNT));
        if(CollUtil.isEmpty(mktList)){
            return Collections.emptyList();
        }

        IDiffFormBillItemService billItemService = SpringUtils.getBean(IDiffFormBillItemService.class);
        List<DiffFormBillItem> billItemList = billItemService.list(new LambdaQueryWrapper<DiffFormBillItem>()
                .eq(DiffFormBillItem::getBatchNo, batchNo));
        if(CollUtil.isEmpty(billItemList)){
            return mktList;
        }

        //排除审批中和审批完成的票折数据
        List<String> bizIdList = billItemList.stream().map(DiffFormBillItem::getBusinessId).distinct().toList();
        Map<String, String> statusMap = BatchFormUtils.getProcStatus(bizIdList);

        //查询草稿，审批中，审批完成的数据
        Set<String> aimedSlNoSet = billItemList.stream().filter(item -> StringUtils.isNotEmpty(item.getSlNo())
                && (ProcessConstants.Status.APPL.getState().equals(statusMap.get(item.getBusinessId()))
                        || ProcessConstants.Status.IN_PROCESS.getState().equals(statusMap.get(item.getBusinessId()))
                        || ProcessConstants.Status.COMPLETED.getState().equals(statusMap.get(item.getBusinessId()))))
                .map(DiffFormBillItem::getSlNo).collect(Collectors.toSet());


        List<AcrcFormMarketData> result =  CollUtil.isNotEmpty(aimedSlNoSet) ? mktList.stream().filter(bean ->
                !aimedSlNoSet.contains(bean.getSlNo())).collect(Collectors.toList()) : mktList;

        return result;
    }

    /**
     * @MethodName: triggerBillDiscountProc
     * @Description: 触发票折流程
     * @Author: yangmingrui
     * @Date: 2026/2/9 15:34
     * @param: head
     * @param: mktList
     * @param: msgList
     * @return: boolean
     */
    public static boolean triggerBillDiscountProc(AcrcFormBatchHead head,
                                                 List<AcrcFormMarketData> mktList, List<String> msgList) {
        boolean rs = true;
        String prefix = "生成票折流程-";
        String preType = 1 == NumberUtil.nullToZero(head.getPreInvoice()) ? "前置" : "非前置";
        try {
            if (CollUtil.isNotEmpty(mktList)) {

                //生成票折流程行项目信息
                List<DiffFormBillItem> itemList = new ArrayList<>();
                //行项目子流程信息
                List<AcrcFormItemProcess> itemProcList = new ArrayList<>();
                String settlementNo = mktList.getFirst().getDocNo();
                mktList.forEach(bean -> {
                    DiffFormBillItem item = BatchFormUtils.assignInvoiceDiscByMkt(head, bean);
                    itemList.add(item);
                    AcrcFormItemProcess itemProc = BatchFormUtils.convertMktToItemProc(bean);
                    itemProcList.add(itemProc);
                });

                if (CollUtil.isNotEmpty(itemList)) {
                    DiffBillVo formVo = new DiffBillVo();
                    CommCcpHead commHead = BatchFormUtils.assignCommHead(head);
                    formVo.setHead(commHead);
                    DiffFormBatchHead invoiceDiscHead = BatchFormUtils.assignQuanDiffHead(head);
                    invoiceDiscHead.setSettlementNo(settlementNo);
                    formVo.setFormBatchHead(invoiceDiscHead);
                    formVo.setItems(itemList);
                    formVo.setItemProcesslist(itemProcList);
                    IHandleBillItemService handleBillService = SpringUtils.getBean(IHandleBillItemService.class);
                    rs = handleBillService.createForm(formVo);
                    //返回消息处理
                    String businessId = invoiceDiscHead.getBusinessId();
                    String busInfo = rs ? "成功，单据号：" + businessId : "失败";
                    String msg = prefix + preType + busInfo;
                    log.info("对账批次{}，触发票折流程返回信息:{}", head.getBatchNo(), msg);
                    msgList.add(msg);
                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, msg, msgType);
                }
            } else {
                String msg = prefix + preType + "失败，卖场数据不能为空！";
                msgList.add(msg);
                //保存日志
                BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, msg, AcrcConstant.MSG_TYPE_ERROR);
            }
        } catch (Exception e) {
            rs = false;
            String errorInfo = prefix + preType + "异常";
            msgList.add(String.join(AcrcRuleConstant.DELIMITER_CN, errorInfo, e.getMessage()));
            log.error("触发票折流程异常", e);
            //保存日志
            BatchFormUtils.saveAcctLog(head, null, AcrcConstant.LOG_OP_TYPE_PROC_INVOICE_DISC, JSONUtil.toJsonStr(msgList), AcrcConstant.MSG_TYPE_ERROR);
        }
        return rs;
    }

    /**
     * @MethodName: triggerNoticeInvoiceProc
     * @Description: 触发通知开票流程
     * @Author: yangmingrui
     * @Date: 2024/8/5 21:39
     * @param: batchNo 对账批次号
     * @param: msgList 消息lsit
     * @param: fromMaster 是否从主库查询
     * @return: boolean 返回结果
     */
    public static boolean triggerNoticeInvoiceProc(String batchNo, List<String> msgList, boolean fromMaster) {
        boolean rs = true;
        String prefix = "生成开票流程-通知开票";
        AcrcFormBatchHead head;
        log.info("生成开票流程-通知开票" + batchNo);
        try {
            IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            head = batchHeadService.queryFormBatchHead(batchNo);
            //只要没有触发过通知开票的，都可以再次触发
            if (ObjectUtil.isNotEmpty(head)
                    && !BatchFormUtils.hasTriggerProc(
                    batchNo, AcrcProcTypeEnum.AR08.getProcType(), AcrcProcTypeEnum.AR0801.getProcType())
                    //直挂直对的单独提交开票，job执行 2026-2-2 17:44:14-ymr
                    && (!StringUtils.equals(AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD, head.getBalanceAccountType())
                    || (StringUtils.equals(AcrcRuleConstant.ACRC_ACCOUNT_TYPE_ZGZD, head.getBalanceAccountType())
                    && 1 == NumberUtil.nullToZero(head.getSubmitRealTime())))
            ) {
                //查询我司数据
                IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                List<AcrcFormSapData> sapList = fromMaster ?
                        sapDataService.queryFormSapDataFromMaster(batchNo, null)
                        : sapDataService.queryFormSapData(batchNo, null);
                //查询卖场数据
                IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
                List<AcrcFormMarketData> mktList = fromMaster ?
                        marketDataService.queryFormMarketDataFromMaster(batchNo, null)
                        : marketDataService.queryFormMarketData(batchNo, null);
                //判断是否满足提交条件
                //审批中的子流程是否需要判断
                boolean subProcFinished = BatchFormUtils.isValidForSubmitBatch(batchNo, new ArrayList<>());
                boolean existUnMtchSap = !CollUtil.isNotEmpty(sapList) || sapList.stream().anyMatch(
                        obj -> AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(obj.getSourceType()));
                boolean existUnMtchMkt = false;
                if(CollUtil.isEmpty(mktList)){
                    existUnMtchMkt = false;
                }else{
                    if(mktList.stream().anyMatch(
                            obj -> AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(obj.getSourceType()))){
                        existUnMtchMkt = true;
                    }
                }

                //子流程审批完成并且没有未对账数据才提交金税开票
                if (subProcFinished && !existUnMtchSap && !existUnMtchMkt) {
                    //通知对账流程赋值
                    MasterData backendAccount = BatchFormUtils.getBackendAccount();
                    String userId = backendAccount.getValue();
                    String userName = backendAccount.getLabel();
                    IAcrcFormNotifyInvoiceService acrcFormNotifyInvoiceService = SpringUtils.getBean(IAcrcFormNotifyInvoiceService.class);
                    AcrcFormNotifyInvoice acrcFormNotifyInvoice = new AcrcFormNotifyInvoice();
                    acrcFormNotifyInvoice.setBusinessId(null);
                    acrcFormNotifyInvoice.setProcType(AcrcProcTypeEnum.AR08.getProcType());
                    acrcFormNotifyInvoice.setProcTypeTxt(AcrcProcTypeEnum.AR08.getProcTypeDesc());
                    acrcFormNotifyInvoice.setBusinessType(AcrcProcTypeEnum.AR0801.getProcType());
                    acrcFormNotifyInvoice.setBusinessTypeTxt(AcrcProcTypeEnum.AR0801.getProcTypeDesc());
                    acrcFormNotifyInvoice.setApplicant(userId);
                    acrcFormNotifyInvoice.setApplicantTxt(userName);
                    acrcFormNotifyInvoice.setApplicantLevel(null);
                    acrcFormNotifyInvoice.setApplicantLevelTxt(null);
                    acrcFormNotifyInvoice.setApplicantBukrs(null);
                    acrcFormNotifyInvoice.setApplicantBukrsTxt(null);
                    acrcFormNotifyInvoice.setDepartment(null);
                    acrcFormNotifyInvoice.setDepartmentTxt(null);
                    acrcFormNotifyInvoice.setTelNum(null);
                    acrcFormNotifyInvoice.setAttachNum(0);
                    acrcFormNotifyInvoice.setAttachmentId(null);
                    acrcFormNotifyInvoice.setVkorg(head.getSalesOrg());
                    acrcFormNotifyInvoice.setVkorgTxt(head.getSalesOrgTxt());
                    acrcFormNotifyInvoice.setBukrs(head.getCpyToSo());
                    acrcFormNotifyInvoice.setBukrsTxt(head.getCpyTxt());
                    acrcFormNotifyInvoice.setKonzs(head.getGrp());
                    acrcFormNotifyInvoice.setKdgrp(head.getSys());
                    acrcFormNotifyInvoice.setKdgrpTxt(head.getSysTxt());
                    acrcFormNotifyInvoice.setBu(head.getBu());
                    acrcFormNotifyInvoice.setBuTxt(head.getBuTxt());
                    acrcFormNotifyInvoice.setCustomer(head.getCust());
                    acrcFormNotifyInvoice.setCustomerTxt(head.getCustTxt());
                    acrcFormNotifyInvoice.setBatchNo(head.getBatchNo());
                    acrcFormNotifyInvoice.setInviceAmount(BatchFormUtils.getInvoiceAmt(head.getBalanceCompareAmountType(), sapList));
                    acrcFormNotifyInvoice.setMarketAmount(BatchFormUtils.getAcctAmt(head.getBalanceCompareAmountType(), mktList));
                    acrcFormNotifyInvoice.setInvoiceResult(head.getInvoiceResult());
                    acrcFormNotifyInvoice.setRemarks(null);
                    String rsMsg = acrcFormNotifyInvoiceService.triggerNotifyInvoice(acrcFormNotifyInvoice);
                    rs = StacConstant.COMM_RESULT_S.equals(rsMsg);
                    //返回消息处理
                    String businessId = acrcFormNotifyInvoice.getBusinessId();
                    String busInfo = rs ? "成功，单据编号:" + businessId : "失败,失败原因：" + rsMsg;
                    String msg = prefix + busInfo;
                    log.info("对账批次{}，触发通知开票流程返回信息:{}", head.getBatchNo(), msg);
                    msgList.add(msg);

                    if(rs){
                        sapDataService.update(new LambdaUpdateWrapper<AcrcFormSapData>()
                                .set(AcrcFormSapData::getManualInvoiceNo, businessId)
                                .eq(AcrcFormSapData::getBatchNo, batchNo));
                        marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                                .set(AcrcFormMarketData::getManualInvoiceNo, businessId)
                                .eq(AcrcFormMarketData::getBatchNo, batchNo));
                    }

                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_NOTICE_INVOICE, msg, msgType);
                }
            }
        } catch (Exception e) {
            log.info("对账批次{}，触发通知开票流程异常:{}", batchNo, e.toString());
            //保存日志
            BatchFormUtils.saveAcctLog(batchNo, null, AcrcConstant.LOG_OP_TYPE_PROC_NOTICE_INVOICE,
                    "触发通知开票流程异常", AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException("触发通知开票流程异常:" + e);
        }

        return rs;
    }

    /**
     * @MethodName: triggerNoticeInvoiceByBatch
     * @Description: 多批次触发通知开票流程
     * @Author: yangmingrui
     * @Date: 2026/1/10 20:20
     * @param: batchNoList
     * @return: boolean
     */
    public static String triggerNoticeInvoiceByBatch(List<String> batchNoList, String  invoiceResult) {
        String noticeInvoiceBizId = StringUtils.EMPTY;
        boolean rs = true;
        String prefix = "生成开票流程-通知开票(多批次)"+String.join(",", batchNoList);
        log.info("生成开票流程-通知开票(多批次)" + batchNoList);
        try {
            IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            List<AcrcFormBatchHead> headList = batchHeadService.list(new LambdaQueryWrapper<AcrcFormBatchHead>()
                    .in(AcrcFormBatchHead::getBatchNo, batchNoList));
            //只要没有触发过通知开票的，都可以再次触发
            if (CollUtil.isNotEmpty(headList)
                    && batchNoList.stream().allMatch(batchNo -> !BatchFormUtils.hasTriggerProc(
                    batchNo, AcrcProcTypeEnum.AR08.getProcType(), AcrcProcTypeEnum.AR0801.getProcType()))) {
                //查询我司数据
                IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                List<AcrcFormSapData> sapList = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                        .in(AcrcFormSapData::getBatchNo, batchNoList));
                //查询卖场数据
                IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
                List<AcrcFormMarketData> mktList = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                        .in(AcrcFormMarketData::getBatchNo, batchNoList));
                //判断是否满足提交条件
                //审批中的子流程是否需要判断
                boolean subProcFinished = batchNoList.stream().allMatch(batchNo ->
                        BatchFormUtils.isValidForSubmitBatch(batchNo, new ArrayList<>()));
                boolean existUnMtchSap = !CollUtil.isNotEmpty(sapList) || sapList.stream().anyMatch(
                        obj -> AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(obj.getSourceType()));
                boolean existUnMtchMkt = !CollUtil.isNotEmpty(mktList) || mktList.stream().anyMatch(
                        obj -> AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(obj.getSourceType()));
                //子流程审批完成并且没有未对账数据才提交金税开票
                if (subProcFinished && !existUnMtchSap && !existUnMtchMkt) {
                    AcrcFormBatchHead head = headList.getFirst();
                    //通知对账流程赋值
                    MasterData backendAccount = BatchFormUtils.getBackendAccount();
                    String userId = backendAccount.getValue();
                    String userName = backendAccount.getLabel();
                    IAcrcFormNotifyInvoiceService acrcFormNotifyInvoiceService = SpringUtils.getBean(IAcrcFormNotifyInvoiceService.class);
                    AcrcFormNotifyInvoice acrcFormNotifyInvoice = new AcrcFormNotifyInvoice();
                    acrcFormNotifyInvoice.setBusinessId(null);
                    acrcFormNotifyInvoice.setProcType(AcrcProcTypeEnum.AR08.getProcType());
                    acrcFormNotifyInvoice.setProcTypeTxt(AcrcProcTypeEnum.AR08.getProcTypeDesc());
                    acrcFormNotifyInvoice.setBusinessType(AcrcProcTypeEnum.AR0801.getProcType());
                    acrcFormNotifyInvoice.setBusinessTypeTxt(AcrcProcTypeEnum.AR0801.getProcTypeDesc());
                    acrcFormNotifyInvoice.setApplicant(userId);
                    acrcFormNotifyInvoice.setApplicantTxt(userName);
                    acrcFormNotifyInvoice.setApplicantLevel(null);
                    acrcFormNotifyInvoice.setApplicantLevelTxt(null);
                    acrcFormNotifyInvoice.setApplicantBukrs(null);
                    acrcFormNotifyInvoice.setApplicantBukrsTxt(null);
                    acrcFormNotifyInvoice.setDepartment(null);
                    acrcFormNotifyInvoice.setDepartmentTxt(null);
                    acrcFormNotifyInvoice.setTelNum(null);
                    acrcFormNotifyInvoice.setAttachNum(0);
                    acrcFormNotifyInvoice.setAttachmentId(null);
                    acrcFormNotifyInvoice.setVkorg(head.getSalesOrg());
                    acrcFormNotifyInvoice.setVkorgTxt(head.getSalesOrgTxt());
                    acrcFormNotifyInvoice.setBukrs(head.getCpyToSo());
                    acrcFormNotifyInvoice.setBukrsTxt(head.getCpyTxt());
                    acrcFormNotifyInvoice.setKonzs(head.getGrp());
                    acrcFormNotifyInvoice.setKdgrp(head.getSys());
                    acrcFormNotifyInvoice.setKdgrpTxt(head.getSysTxt());
                    acrcFormNotifyInvoice.setBu(head.getBu());
                    acrcFormNotifyInvoice.setBuTxt(head.getBuTxt());
                    acrcFormNotifyInvoice.setCustomer(head.getCust());
                    acrcFormNotifyInvoice.setCustomerTxt(head.getCustTxt());
                    acrcFormNotifyInvoice.setBatchNo(String.join(",", batchNoList));
                    acrcFormNotifyInvoice.setInviceAmount(BatchFormUtils.getInvoiceAmt(head.getBalanceCompareAmountType(), sapList));
                    acrcFormNotifyInvoice.setMarketAmount(BatchFormUtils.getAcctAmt(head.getBalanceCompareAmountType(), mktList));
                    acrcFormNotifyInvoice.setInvoiceResult(invoiceResult);
                    acrcFormNotifyInvoice.setRemarks(null);
                    acrcFormNotifyInvoice.setMultiBatch(true);
                    String rsMsg = acrcFormNotifyInvoiceService.triggerNotifyInvoice(acrcFormNotifyInvoice);
                    rs = StacConstant.COMM_RESULT_S.equals(rsMsg);
                    //返回消息处理
                    String businessId = acrcFormNotifyInvoice.getBusinessId();
                    if (rs) {
                        noticeInvoiceBizId = businessId;
                    }
                    String busInfo = rs ? "成功，单据编号:" + businessId : "失败,失败原因：" + rsMsg;
                    String msg = prefix + busInfo;
                    log.info("对账批次{}，触发通知开票流程(多批次)返回信息:{}", String.join(",", batchNoList), msg);
                    //保存日志
                    String msgType = rs ? AcrcConstant.MSG_TYPE_INFO : AcrcConstant.MSG_TYPE_ERROR;
                    BatchFormUtils.saveAcctLog(head, businessId, AcrcConstant.LOG_OP_TYPE_PROC_NOTICE_INVOICE, msg, msgType);
                }
            }
        } catch (BeansException e) {
            e.printStackTrace();
            log.info("对账批次{}，触发通知开票流程(多批次)异常:{}", String.join(",", batchNoList), e.toString());
            //保存日志
            BatchFormUtils.saveAcctLog("", null, AcrcConstant.LOG_OP_TYPE_PROC_NOTICE_INVOICE,
                    "触发通知开票流程(多批次)异常", AcrcConstant.MSG_TYPE_ERROR);
            throw new ServiceException("触发通知开票流程(多批次)异常:" + e);
        }

        return noticeInvoiceBizId;
    }

    /**
     * @MethodName: hasInProcFlow
     * @Description: 根据对账批次及业务类型判断是否有审批中的流程
     * @Author: yangmingrui
     * @Date: 2024/4/23 20:59
     * @param: batchNo 对账批次号
     * @param: businessType 业务类型
     * @return: boolean
     */
    public static boolean hasInProcFlow(String batchNo, String businessType) {
        boolean hasInProcFlow = false;
        if (StringUtils.isEmpty(batchNo)) {
            // 如果batchNo为空，则直接返回false
            return hasInProcFlow;
        }
        //根据对账批次号及业务类型查询
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(StringUtils.isNotEmpty(batchNo), CommCcpHead::getBatchNo, batchNo)
                .eq(StringUtils.isNotEmpty(businessType), CommCcpHead::getBusinessType, businessType));
        if (CollUtil.isEmpty(commHeadList)) {
            // 如果列表为空，则直接返回false
            return hasInProcFlow;
        }

        List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).toList();

        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            if (CollUtil.isNotEmpty(procList)) {
                Map<String, String> procMap = procList.stream()
                        .collect(Collectors.toMap(
                                FlowInstance::getBusinessId,  // 键是businessId
                                FlowInstance::getStatus,      // 值是status
                                (oldValue, newValue) -> newValue
                        ));

                for (String busId : busidList) {
                    String status = procMap.get(busId);
                    if (StringUtils.isEmpty(status) || (!ProcessConstants.Status.COMPLETED.getState().equals(status)
                            && !ProcessConstants.Status.CANCELED.getState().equals(status))) {
                        hasInProcFlow = true;
                        break;
                    }
                }
            } else {
                //busidList不为空的情况下procList为空， 说明busidList全部是草稿
                hasInProcFlow = true;
            }
        }

        return hasInProcFlow;
    }

    /**
     * @MethodName: hasCompletedProcFlow
     * @Description: 根据对账批次及业务类型判断是否有已完成的流程
     * @param: batchNo 对账批次号
     * @param: businessType 业务类型
     * @return: boolean
     */
    public static boolean hasCompletedProcFlow(String batchNo, String businessType) {
        boolean hasCompletedProcFlow = false;
        if (StringUtils.isEmpty(batchNo)) {
            // 如果batchNo为空，则直接返回false
            return hasCompletedProcFlow;
        }
        //根据对账批次号及业务类型查询
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(StringUtils.isNotEmpty(batchNo), CommCcpHead::getBatchNo, batchNo)
                .eq(StringUtils.isNotEmpty(businessType), CommCcpHead::getBusinessType, businessType));
        if (CollUtil.isEmpty(commHeadList)) {
            // 如果列表为空，则直接返回false
            return hasCompletedProcFlow;
        }

        List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).toList();

        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            if (CollUtil.isNotEmpty(procList)) {
                Map<String, String> procMap = procList.stream()
                        .collect(Collectors.toMap(
                                FlowInstance::getBusinessId,  // 键是businessId
                                FlowInstance::getStatus,      // 值是status
                                (oldValue, newValue) -> newValue
                        ));

                for (String busId : busidList) {
                    String status = procMap.get(busId);
                    if (StringUtils.isNotEmpty(status) && ProcessConstants.Status.COMPLETED.getState().equals(status)) {
                        hasCompletedProcFlow = true;
                        break;
                    }
                }
            }
        }

        return hasCompletedProcFlow;
    }

    /**
     * @MethodName: hasInProcFlowByProcType
     * @Description: 根据业务类型判断是否有审批中的流程
     * @Author: yangmingrui
     * @Date: 2024/11/19 10:47
     * @param: batchNo
     * @param: procType
     * @return: boolean
     */
    public static boolean hasInProcFlowByProcType(String batchNo, String procType) {
        boolean hasInProcFlow = false;
        if (StringUtils.isEmpty(batchNo)) {
            // 如果batchNo为空，则直接返回false
            return hasInProcFlow;
        }
        //根据对账批次号及流程类型查询
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(StringUtils.isNotEmpty(batchNo), CommCcpHead::getBatchNo, batchNo)
                .eq(StringUtils.isNotEmpty(procType), CommCcpHead::getProcType, procType));
        if (CollUtil.isEmpty(commHeadList)) {
            // 如果列表为空，则直接返回false
            return hasInProcFlow;
        }

        List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).toList();

        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            if (CollUtil.isNotEmpty(procList)) {
                Map<String, String> procMap = procList.stream()
                        .collect(Collectors.toMap(
                                FlowInstance::getBusinessId,  // 键是businessId
                                FlowInstance::getStatus,      // 值是status
                                (oldValue, newValue) -> newValue
                        ));

                for (String busId : busidList) {
                    String status = procMap.get(busId);
                    if (StringUtils.isEmpty(status) || (!ProcessConstants.Status.COMPLETED.getState().equals(status)
                            && !ProcessConstants.Status.CANCELED.getState().equals(status))) {
                        hasInProcFlow = true;
                        break;
                    }
                }
            } else {
                //busidList不为空的情况下procList为空， 说明busidList全部是草稿
                hasInProcFlow = true;
            }
        }

        return hasInProcFlow;
    }

    /**
     * @MethodName: hasUntallyData
     * @Description: 判断是否存在未理货数据
     * @Author: yangmingrui
     * @Date: 2024/4/24 9:11
     * @param: sapList
     * @return: boolean
     */
    public static boolean hasUntallyData(List<AcrcFormSapData> sapList) {
        boolean hasUntallyData = false;
        if (CollUtil.isNotEmpty(sapList)) {
            List<AcrcFormSapData> unTallylist = sapList.stream().filter(
                    sap -> StringUtils.isEmpty(sap.getSysInvoice())).toList();
            if (CollUtil.isNotEmpty(unTallylist)) {
                hasUntallyData = true;
            }
        }
        return hasUntallyData;
    }

    /**
     * @MethodName: getFormId
     * @Description: 根据流程类型及业务类型获取formId
     * @Author: yangmingrui
     * @Date: 2024/6/27 14:27
     * @param: procType 流程类型
     * @param: businessType 业务类型
     * @return: java.lang.Integer
     */
    public static Integer getFormId(String procType, String businessType) {
        return Optional.ofNullable(
                        SpringUtils.getBean(RemoteSysFormService.class).getFormId(procType, businessType, SecurityConstants.INNER))
                .map(R::getData).orElse(null);
    }

    /**
     * @MethodName: saveSplitData
     * @Description: 保存我司数据时，如果存在拆分数据，则需要存入拆分记录表
     * @Author: yangmingrui
     * @Date: 2024/5/6 15:15
     * @param: sapList
     */
    public static void saveSplitData(List<AcrcFormSapData> sapList) {
        if (CollUtil.isNotEmpty(sapList)) {
            List<AcrcFormSapData> splitList = sapList.stream().filter(obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
            if (CollUtil.isNotEmpty(splitList)) {
                List<DiffFormSapdataSplit> saveList = new ArrayList<>();
                IDiffFormSapdataSplitService splitService = SpringUtils.getBean(IDiffFormSapdataSplitService.class);
                //将拆分的我司数据转换为拆分数据
                for (AcrcFormSapData sap : splitList) {
                    DiffFormSapdataSplit splitSapdata = new DiffFormSapdataSplit();
                    BeanUtils.copyProperties(sap, splitSapdata);
                    // 清空ID
                    splitSapdata.setId(null);
                    // 赋值对账批次中的ID
                    splitSapdata.setRefId(sap.getId());
                    // 赋值拆分数量和拆分金额
                    splitSapdata.setSplitSalesAmt(sap.getSalesAmt());
                    splitSapdata.setSplitBoxNum(sap.getBoxNum());
                    splitSapdata.setSplitTonNum(sap.getTonNum());
                    splitSapdata.setSplitMinUnitNum(sap.getMinUnitNum());
                    splitSapdata.setSplitBolUnitNum(sap.getBolUnitNum());
                    splitSapdata.setSplitPriceAftDisc(sap.getPriceAftDisc());
                    splitSapdata.setSplitPriceBefDisc(sap.getPriceBefDisc());
                    splitSapdata.setSplitPriceAftDiscExtax(sap.getPriceAftDiscExtax());
                    splitSapdata.setSplitPriceBefDiscExtax(sap.getPriceBefDiscExtax());
                    saveList.add(splitSapdata);
                }
                if (CollUtil.isNotEmpty(saveList)) {
                    splitService.saveOrUpdateBatch(saveList);
                }
            }
        }
    }

    /**
     * @MethodName: getInProcBusinessId
     * @Description: 根据业务类型获取审批中的单据号
     * @Author: yangmingrui
     * @Date: 2024/5/9 9:36
     * @param: batchNo
     * @param: businessType
     * @return: java.lang.String
     */
    public static String getInProcBusinessId(String batchNo, String businessType) {
        String businessId = "";
        if (StringUtils.isEmpty(batchNo)) {
            // 如果batchNo为空
            return businessId;
        }

        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.searchCommByBatchNo(batchNo);

        if (CollUtil.isEmpty(commHeadList)) {
            // 如果列表为空，则直接返回false
            return businessId;
        }

        List<String> busidList = commHeadList.stream()
                .filter(commHead -> businessType.equals(commHead.getBusinessType()))
                .map(CommCcpHead::getBusinessId).toList();

        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            if (CollUtil.isNotEmpty(procList)) {
                Map<String, String> procMap = procList.stream()
                        .collect(Collectors.toMap(
                                FlowInstance::getBusinessId,  // 键是businessId
                                FlowInstance::getStatus,      // 值是status
                                (oldValue, newValue) -> newValue
                        ));

                for (String busId : busidList) {
                    String status = procMap.get(busId);
                    if (StringUtils.isEmpty(status) || (!ProcessConstants.Status.COMPLETED.getState().equals(status)
                            && !ProcessConstants.Status.CANCELED.getState().equals(status))) {
                        businessId = busId;
                        break;
                    }
                }
            } else {
                //busidList不为空的情况下procList为空， 说明busidList全部是草稿
                businessId = busidList.getFirst();
            }
        }
        return businessId;
    }

    /**
     * @MethodName: isZdfDelvo
     * @Description: 判断提单是否是调整单
     * @Author: yangmingrui
     * @Date: 2024/5/9 12:03
     * @param: bukrs
     * @param: lfart
     * @return: boolean
     */
    public static boolean isZdfDelvo(String orderType) {
        //判断提单是否是调整单：根据提单类型判断：工厂**32  分公司**33
        boolean isZdfDelvo = false;
//        if (StringUtils.isNotEmpty(lfart)) {
//            //获取公司性质
//            if ((AcrcConstant.COMPANY_TYPE_PLANT == gsType && StringUtils.endsWith(lfart, AcrcConstant.ZDF_DELVO_SUFFIX_PLANT))
//                    || (AcrcConstant.COMPANY_TYPE_COMPANY == gsType && StringUtils.endsWith(lfart, AcrcConstant.ZDF_DELVO_SUFFIX_COMPANY))) {
//                isZdfDelvo = true;
//            }
//        }
        //#3347 确认是否调整单：订单类型=**31 2025-7-2 09:04:13-ymr
        if (StringUtils.isNotEmpty(orderType) && StringUtils.endsWith(orderType, AcrcConstant.ZDF_DELVO_SO_TYPE_SUFFIX)) {
            isZdfDelvo = true;
        }
        return isZdfDelvo;
    }

    /**
     * @MethodName: isOverDelivery
     * @Description: 判断是否超量发货
     * @Author: yangmingrui
     * @Date: 2025/7/17 21:33
     * @param: orderType
     * @return: boolean
     */
    public static boolean isOverDelivery(String orderType) {
        //判断是否超量发货：订单类型=**21
        return StringUtils.isNotEmpty(orderType) && StringUtils.endsWith(orderType, AcrcConstant.OVER_DELIVERY_SO_TYPE_SUFFIX);
    }

    /**
     * @MethodName: getGsType
     * @Description: 获取公司性质：1-营销公司；0-工厂
     * @Author: yangmingrui
     * @Date: 2024/3/25 10:47
     * @param: bukrs
     * @return: int
     */
    public static int getGsType(String bukrs) {
        int gsType = 0;
        if (com.ruoyi.common.core.utils.StringUtils.isNotEmpty(bukrs)) {
            RemoteMdmDataService mdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
            R<MdmSapBukrs> result = mdmDataService.getByBukrs(bukrs);
            if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
                gsType = result.getData().getGstype();
            }

        }
        return gsType;
    }

    /**
     * @MethodName: getGsTypeByVkorg
     * @Description: 根据销售组织获取公司性质：1-营销公司；0-工厂
     * @Author: yangmingrui
     * @Date: 2024/5/11 15:35
     * @param: vkorg
     * @return: int
     */
    public static int getGsTypeByVkorg(String vkorg) {
        IAcrcMdmService mdmService = SpringUtils.getBean(IAcrcMdmService.class);
        MdmSapBukrs mdmSapBukrs = mdmService.queryBukrsByVkorg(vkorg);
        return ObjectUtil.isNotEmpty(mdmSapBukrs) ? mdmSapBukrs.getGstype() : 0;
    }

    /**
     * @MethodName: mergeSapData
     * @Description: 提交金税数据时，合并我司数据，有拆分的情况
     * @Author: yangmingrui
     * @Date: 2024/5/14 21:04
     * @param: sapList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> mergeSapData(List<AcrcFormSapData> sapList) {
        List<AcrcFormSapData> output = new ArrayList<>();
        Map<String, List<AcrcFormSapData>> map = sapList.stream().collect(
                Collectors.groupingBy(item -> item.getSysInvoice() + AcrcConstant.STR_CONNECTOR + item.getInvoiceItem()));
        if (ObjectUtil.isNotEmpty(map)) {
            map.forEach(
                    (key, value) -> {
                        AcrcFormSapData sap = value.getFirst();
                        if (ObjectUtil.isNotEmpty(sap)) {
                            if (value.size() > 1) {
                                //对金额数量汇总
                                sap.setSalesAmt(value.stream().map(obj -> NumberUtil.nullToZero(obj.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceAftDisc(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceAftDiscExtax(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setZdfPrice(value.stream().map(obj -> NumberUtil.nullToZero(obj.getZdfPrice())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceBefDisc(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add));
                            }
                            output.add(sap);
                        }
                    }
            );
        }
        return output;
    }

    public static List<AcrcManualInvoiceSapData> mergeSapDataForManualInvoice(List<AcrcManualInvoiceSapData> sapList) {
        List<AcrcManualInvoiceSapData> output = new ArrayList<>();
        Map<String, List<AcrcManualInvoiceSapData>> map = sapList.stream().collect(
                Collectors.groupingBy(item ->
                        String.join(AcrcConstant.STR_CONNECTOR, item.getBatchNo(), item.getSysInvoice(), item.getInvoiceItem())
                ));
        if (ObjectUtil.isNotEmpty(map)) {
            map.forEach(
                    (key, value) -> {
                        AcrcManualInvoiceSapData sap = value.getFirst();
                        if (ObjectUtil.isNotEmpty(sap)) {
                            if (value.size() > 1) {
                                //对金额数量汇总
                                sap.setSalesAmt(value.stream().map(obj -> NumberUtil.nullToZero(obj.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceAftDisc(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceAftDisc())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceAftDiscExtax(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceAftDiscExtax())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setZdfPrice(value.stream().map(obj -> NumberUtil.nullToZero(obj.getZdfPrice())).reduce(BigDecimal.ZERO, BigDecimal::add));
                                sap.setPriceBefDisc(value.stream().map(obj -> NumberUtil.nullToZero(obj.getPriceBefDisc())).reduce(BigDecimal.ZERO, BigDecimal::add));
                            }
                            output.add(sap);
                        }
                    }
            );
        }
        return output;
    }

    /**
     * @MethodName: disposeBatchSplitData
     * @Description: 处理对账批次中的已拆分数据
     * @Author: yangmingrui
     * @Date: 2024/5/16 14:47
     * @param: batchNo
     * @param: fromMaster
     */
    public static void disposeBatchSplitData(AcrcFormBatchHead head, String batchNo, boolean fromMaster) {
        /*
         * 如果需要抓取我司数据，需要先把对账批次中未匹配的，匹配方式不是手工匹配的拆分数据删除
         * 比如批次中已经有一个8了，剩余的2下次刷新又匹配进来了，那就是8和2两条数据，不利于后续处理，
         * 所以需要将8删除，再查询待对账数据，则会查询到一条数量为10的数据
         * 当前方法用于删除对账批次中满足条件的拆分数据
         */
        IAcrcFormSapDataService acrcFormSapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
        List<AcrcFormSapData> sapList = fromMaster ?
                acrcFormSapDataService.queryFormSapDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                : acrcFormSapDataService.queryFormSapData(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        if (CollUtil.isNotEmpty(sapList)) {
            List<AcrcFormSapData> splitList = sapList.stream().filter(
                    obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())
                            && 1 != NumberUtil.nullToZero(obj.getMtchMode())).toList();
            if (CollUtil.isNotEmpty(splitList)) {
                acrcFormSapDataService.removeBatchByIds(splitList);
                //同步处理对账记录
                BatchFormUtils batchformUtil = new BatchFormUtils();
                batchformUtil.disposeAcctAndSplitRecord(false, head, splitList, splitList);
            }
        }
    }

    /**
     * @MethodName: isDraft
     * @Description: 判断是否是草稿
     * @Author: yangmingrui
     * @Date: 2024/5/16 21:41
     * @param: businessId
     * @return: boolean
     */
    public static boolean isDraft(String businessId) {
        List<String> busIdList = new ArrayList<>();
        busIdList.add(businessId);
        Map<String, String> statusMap = BatchFormUtils.getProcStatus(busIdList);
        if (ObjectUtil.isNotEmpty(statusMap)) {
            return ProcessConstants.Status.APPL.getState().equals(statusMap.get(businessId));
        } else {
            return true;
        }

    }

    /**
     * @MethodName: getInventoryDelvo
     * @Description: 获取盘盈亏提单号信息
     * @Author: yangmingrui
     * @Date: 2024/5/20 15:49
     * @param: batchNo
     * @return: java.util.List<java.lang.String>
     */
    public static List<DiffFormInventoryItem> getInventoryDelvo(String batchNo) {
        List<DiffFormInventoryItem> delvoList = new ArrayList<>();
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        //查询盘盈亏流程信息
        List<CommCcpHead> inventoryHead = commCcpHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .eq(CommCcpHead::getBatchNo, batchNo)
                        .eq(CommCcpHead::getBusinessType, AcrcConstant.BUSINESS_TYPE_INVENTORY)
                        .eq(CommCcpHead::getAttr1, MatchConstant.INVENTORY_TYPE_SYS)
        );
        if (CollUtil.isNotEmpty(inventoryHead)) {
            //根据盘盈亏单据号查询行项目明细
            List<String> businessIdList = inventoryHead.stream().map(CommCcpHead::getBusinessId).toList();
            IDiffFormInventoryItemService inventoryItemService = SpringUtils.getBean(IDiffFormInventoryItemService.class);
            List<DiffFormInventoryItem> rsList = inventoryItemService.searchByBusIdList(businessIdList);
            //需要取sap返回状态是S的，代表提单、订单、系统发票已经全部返回CCP
            if (CollUtil.isNotEmpty(rsList)) {
                delvoList = rsList.stream().filter(obj -> StacConstant.COMM_RESULT_S.equals(obj.getSapStatus())).toList();
            }
        }
        return delvoList;
    }

    /**
     * @MethodName: getProcStatus
     * @Description: 获取单据流程状态
     * @Author: yangmingrui
     * @Date: 2024/5/22 18:26
     * @param: busIdList
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getProcStatus(List<String> busIdList) {
        Map<String, String> statusMap = new HashMap<>();
        if(CollUtil.isEmpty(busIdList)){
            return statusMap;
        }
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<FlowInstance> statusList = acrcMdmService.queryProcStatusMap(busIdList);
        if (CollUtil.isNotEmpty(statusList)) {
            statusMap = statusList.stream().collect(
                    Collectors.toMap(
                            FlowInstance::getBusinessId,
                            FlowInstance::getStatus,
                            (oldValue, newValue) -> oldValue));
        }
        return statusMap;
    }

    /**
     * @MethodName: hasPriceDiffProc
     * @Description: 判断批次下是否有价差流程
     * @Author: yangmingrui
     * @Date: 2024/5/24 9:22
     * @param: batchNo
     * @return: boolean
     */
    public static boolean hasPriceDiffProc(String batchNo) {
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        //查询价差流程信息
        List<CommCcpHead> priceDiffList = commCcpHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .eq(CommCcpHead::getBatchNo, batchNo)
                        .eq(CommCcpHead::getProcType, SpreadConstant.PROC_TYPE)
        );
        return CollUtil.isNotEmpty(priceDiffList);
    }

    /**
     * @MethodName: hasTriggerProc
     * @Description: 判断对账批次是否触发过指定流程类型的流程
     * @Author: yangmingrui
     * @Date: 2024/8/5 21:55
     * @param: batchNo 对账批次号
     * @param: procType 流程类型
     * @param: busiType 业务类型
     * @return: boolean
     */
    public static boolean hasTriggerProc(String batchNo, String procType, String busiType) {
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        //查询流程信息
        List<CommCcpHead> list = commCcpHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .eq(CommCcpHead::getBatchNo, batchNo)
                        .eq(StringUtils.isNotEmpty(procType), CommCcpHead::getProcType, procType)
                        .eq(StringUtils.isNotEmpty(busiType), CommCcpHead::getBusinessType, busiType)
        );

        //作废的也不算发起过
        if(CollUtil.isEmpty(list)){
            return false;
        }
        List<String> bizIdList = list.stream().map(CommCcpHead::getBusinessId).distinct().toList();
        if(CollUtil.isEmpty(bizIdList)){
            return false;
        }

        Map<String, String> statusMap = BatchFormUtils.getProcStatus(bizIdList);
        return !bizIdList.stream().allMatch(obj -> ProcessConstants.Status.CANCELED.getState().equals(statusMap.get(obj)));
    }

    /**
     * @MethodName: getLastMonthInventory
     * @Description: 获取最近一个月的批量触发的盘盈亏信息
     * @Author: yangmingrui
     * @Date: 2024/5/24 11:33
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getLastMonthInventory() {
        //获取最近一个月批量触发的盘盈亏数据
        Map<String, String> map = new HashMap<>();
        DateTime oneMonthAago = DateUtil.offset(DateUtil.date(), DateField.MONTH, -1);
        ICommCcpHeadService commHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> headList = commHeadService.list(
                new LambdaQueryWrapper<CommCcpHead>()
                        .eq(CommCcpHead::getAttr1, MatchConstant.INVENTORY_TYPE_BATCH)
                        .gt(CommCcpHead::getCreateTime, oneMonthAago)
        );
        if (CollUtil.isNotEmpty(headList)) {
            List<String> businessIdList = headList.stream().map(CommCcpHead::getBusinessId).toList();
            IDiffFormInventoryItemService inventoryItemService = SpringUtils.getBean(IDiffFormInventoryItemService.class);
            List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusIdList(businessIdList);
            if (CollUtil.isNotEmpty(itemList)) {
                map = itemList.stream()
                        .collect(Collectors.toMap(
                                obj -> obj.getSapDelvNo() + AcrcConstant.STR_CONNECTOR + obj.getDelvNoItem(),
                                DiffFormInventoryItem::getBusinessId,
                                (oldValue, newValue) -> newValue
                        ));
            }
        }
        return map;
    }

    /**
     * @MethodName: generateMatchNo
     * @Description: 生成匹配单号
     * @Author: yangmingrui
     * @Date: 2024/5/27 10:14
     * @param: groupNo
     * @return: java.lang.String
     */
    public static String generateMatchNo(Integer groupNo) {
        if (null != groupNo) {
            return String.format(AcrcConstant.REGEX_MATCH_NO, groupNo);
        } else {
            return AcrcConstant.EMPTY_STRING;
        }
    }

    /**
     * @MethodName: existQuanDiff
     * @Description: 匹配过程中判断是否有量差
     * @Author: yangmingrui
     * @Date: 2024/5/27 11:08
     * @param: compareNumType 对账数量比较类型
     * @param: compareData 对比数据
     * @return: boolean
     */
    public static boolean existQuanDiff(String compareNumType, CompareDataDTO compareData) {
        BigDecimal diffTotalQuan = NumberUtil.nullToZero(compareData.getDiffQuantity());
        BigDecimal diffTotalQuanMinUnit = NumberUtil.nullToZero(compareData.getDiffQuanMinUnit());
        return (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                && 0 != BigDecimal.ZERO.compareTo(diffTotalQuanMinUnit))
                || (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                && 0 != BigDecimal.ZERO.compareTo(diffTotalQuan))
                || compareData.getList().stream().anyMatch(
                item -> AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(item.getDataType())
                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getMktQuantityInBox()))
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getMktAcctNum())))
                || compareData.getList().stream().anyMatch(
                item -> AcrcConstant.ACCT_DATA_TYPE_SAP.equals(item.getDataType())
                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getSapSalesAmt()))
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(item.getSapAcctNum())));
    }

    /**
     * @MethodName: existWholeBatchQuanDiff
     * @Description: 根据对账批次整体判断是否存在量差
     * @Author: yangmingrui
     * @Date: 2025/8/12 17:24
     * @param: compareNumType
     * @param: batchNo
     * @return: boolean
     */
    public static boolean existWholeBatchQuanDiff(String compareNumType, String batchNo) {
        //查询我司数据
        IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
        List<AcrcFormSapData> sapList = sapDataService.queryFormSapDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        //查询客户数据
        IAcrcFormMarketDataService mktDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
        List<AcrcFormMarketData> mktList = mktDataService.queryFormMarketDataFromMaster(batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
        if (CollUtil.isNotEmpty(sapList) || CollUtil.isNotEmpty(mktList)) {
            return BatchFormUtils.hasQuanDiff(compareNumType, sapList, mktList);
        } else {
            return true;
        }
    }

    /**
     * @MethodName: hasQuanDiff
     * @Description: 判断是否存在量差
     * @Author: yangmingrui
     * @Date: 2024/4/23 21:33
     * @param: sapList
     * @param: mktList
     * @return: boolean
     */
    public static boolean hasQuanDiff(String compareNumType, List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList) {
        boolean hasQuanDiff = false;
        if (CollUtil.isNotEmpty(sapList)) {
            //判断是否有量差，需要根据对账数量比较单位来判断
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
            /*AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                    && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sap.getDiffMinAmt())))
                            || (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                    && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sap.getDiffAmt()))*/
            List<AcrcFormSapData> tmpList = sapList.stream().filter(sap -> sap.getMatchedQuantityFlag() == 0).toList();
            if (CollUtil.isNotEmpty(tmpList)) {
                hasQuanDiff = true;
            }
//            //对账数量未转换的情况，判断是否有未转换的量差
//            if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)
//                    && sapList.stream().anyMatch(sap -> 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sap.getSalesAmt()))
//                    && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(compareNumType, sap))))) {
//                hasQuanDiff = true;
//            }
        }

        if (CollUtil.isNotEmpty(mktList)) {
            //判断是否有量差，需要根据对账数量比较单位来判断
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断，卖场数据只需要判断：收退货结算单
            /*AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                    && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getDiffMinAmt())))
                            || (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumType)
                    && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getDiffAmt()))*/
            List<AcrcFormMarketData> tmpList = mktList.stream().filter(mkt -> 
                    AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(mkt.getSlDataType()) && mkt.getMatchedQuantityFlag() == 0).toList();
            if (CollUtil.isNotEmpty(tmpList)) {
                hasQuanDiff = true;
            }
            //对账数量未转换的情况，判断是否有未转换的量差
            if (mktList.stream().anyMatch(mkt -> 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getAmtInbox()))
                    && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getAcctNum())))) {
                hasQuanDiff = true;
            }
        }

        return hasQuanDiff;
    }

    /**
     * @MethodName: handleMktGrpNo
     * @Description: 处理卖场数据分组号
     * @Author: yangmingrui
     * @Date: 2024/5/28 19:35
     * @param: batchHead 对账批次抬头信息
     * @param: batchNo 对账批次号
     * @param: fromMaster 是否从主库查询
     * @param: mktList 客户对账数据
     */
    public static void handleMktGrpNo(AcrcFormBatchHead batchHead, boolean fromMaster, List<AcrcFormMarketData> mktList) {
        /*
         * 针对以下情况需要处理：
         * 1、一个已匹配数据中有5行卖场数据，在取消匹配时，当前匹配最大分组号为30，在拆分后这5行的卖场数据会分别为：31，32，33，34，35，并清空虚拟单号
         * 2、点击刷新匹配时，没有虚拟单号，会按对账规则进行匹配，比如31，32，34行按对账规则可以匹配在一起，这匹配后，这3行的分组号要改成一个
         */

        if (CollUtil.isNotEmpty(mktList)) {
            //查询物料扩展映射表
            String batchNo = batchHead.getBatchNo();
            String saleOrg = batchHead.getSalesOrg();
            String cust = batchHead.getCust();
            String bu = batchHead.getBu();
            Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
            //查询已有的mtchKey对应grpNo关系
            Map<String, Integer> grpNoMap = BatchFormUtils.getGrpNoMap(batchNo, fromMaster);
//            log.info("handleMktGrpNo batchNo:{} grpNoMap:{}", batchNo, grpNoMap);
            for (AcrcFormMarketData bean : mktList) {
                // #5113 按采购订单号、验收单号、提单号对账逻辑优化
                // 如果匹配key为空，重新获取
                String acctKey = bean.getMtchKey();
                if (StringUtils.isEmpty(acctKey)) {
                    acctKey = BatchFormUtils.getAcctKey(batchHead, AcrcConstant.ACCT_DATA_TYPE_MARKET, bean, mrtlMap, false);
                    bean.setMtchKey(acctKey);
                }
                Integer grpNo = BatchFormUtils.getBatchGrpNo(grpNoMap, acctKey, false);
                bean.setGroupNo(grpNo);
            }
        }
    }

    /**
     * @MethodName: dealTolerance
     * @Description: 处理容差
     * @Author: yangmingrui
     * @Date: 2024/5/31 16:49
     * @param: rcL 容差起始值
     * @param: rcH 容差终止值
     * @param: existsPriceLoan 是否存在价差借贷项
     * @return: java.math.BigDecimal[]
     */
    public static BigDecimal[] dealTolerance(BigDecimal rcL, BigDecimal rcH, boolean existsPriceLoan) {
        /*
         * 对账平台运行逻辑时，若存在价差借贷项，
         * 则比较客户结算规则中收票容差和正负一元容差的大小(系统配置)，
         * 取交集为新容差，并比较此时差异金额在新容差范围内，再推送开票
         */
        BigDecimal newRcL = rcL;
        BigDecimal newRcH = rcH;
        if (existsPriceLoan) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            String strLoanRc = acrcMdmService.getSystemParam(AcrcConstant.PRICE_LOAN_TOLERANCE);
            BigDecimal loanRc = StringUtils.isNotEmpty(strLoanRc) ? BatchFormUtils.strToBigDecimal(strLoanRc) : BigDecimal.ZERO;
            newRcL = loanRc.negate();
            newRcH = loanRc;
        }
        return new BigDecimal[]{newRcL, newRcH};
    }

    /**
     * @MethodName: strToBigDecimal
     * @Description: 将字符串转成BigDecimal
     * @Author: yangmingrui
     * @Date: 2024/5/31 17:13
     * @param: str
     * @return: java.math.BigDecimal
     */
    public static BigDecimal strToBigDecimal(String str) {
        try {
            // 尝试将字符串转换为BigDecimal，这里不需要显式调用trim()，因为BigDecimal可以处理前后的空格
            return new BigDecimal(str);
        } catch (NumberFormatException e) {
            // 如果字符串不是数字格式，返回BigDecimal.ZERO
            return BigDecimal.ZERO;
        }
    }

    /**
     * @MethodName: copySapExcludeKeyAttr
     * @Description: 复制sap数据，不包含关键字
     * @Author: yangmingrui
     * @Date: 2024/6/14 17:21
     * @param: source
     * @param: target
     */
    public static void copySapExcludeKeyAttr(AcrcFormSapData source, AcrcFormSapData target) {
//        target.setId(source.getId());
//        target.setAcctStatus(source.getAcctStatus());
//        target.setBatchNo(source.getBatchNo());
        target.setSysInvoice(source.getSysInvoice());
        target.setProdLine(source.getProdLine());
        target.setInvoiceDate(source.getInvoiceDate());
        target.setPgiDate(source.getPgiDate());
        target.setSaleTo(source.getSaleTo());
        target.setSaleToTxt(source.getSaleToTxt());
        target.setSendTo(source.getSendTo());
        target.setSendToTxt(source.getSendToTxt());
        target.setMrNo(source.getMrNo());
        target.setNewPoNo(source.getNewPoNo());
        target.setMrtl(source.getMrtl());
        target.setMrtlTxt(source.getMrtlTxt());
        target.setSpec(source.getSpec());
        target.setSalesAmt(source.getSalesAmt());
        target.setSalesUnit(source.getSalesUnit());
        target.setUnitPrice(source.getUnitPrice());
        target.setPriceBefDiscExtax(source.getPriceBefDiscExtax());
        target.setPriceAftDiscExtax(source.getPriceAftDiscExtax());
        target.setPriceBefDisc(source.getPriceBefDisc());
        target.setPriceAftDisc(source.getPriceAftDisc());
        target.setTax(source.getTax());
        target.setZdfPrice(source.getZdfPrice());
        target.setVoucher(source.getVoucher());
        target.setSapDeductPoint(source.getSapDeductPoint());
        target.setDiffMoney(source.getDiffMoney());
        target.setDiffPrice(source.getDiffPrice());
        target.setDiffAmt(source.getDiffAmt());
        target.setDiffMinAmt(source.getDiffMinAmt());
        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
        target.setMatchedQuantityFlag(source.getMatchedQuantityFlag());
        target.setBearer(source.getBearer());
//        target.setVirtualNo(source.getVirtualNo());
        target.setHeadTxt(source.getHeadTxt());
        target.setMrtlClass(source.getMrtlClass());
        target.setMatchNo(source.getMatchNo());
        target.setZdfDate(source.getZdfDate());
//        target.setSourceType(source.getSourceType());
        target.setSalesOrg(source.getSalesOrg());
        target.setAcctStatusTxt(source.getAcctStatusTxt());
        target.setInvoiceItem(source.getInvoiceItem());
        target.setBu(source.getBu());
        target.setBuTxt(source.getBuTxt());
        target.setIsClear(source.getIsClear());
        target.setCrcy(source.getCrcy());
        target.setCrcyTxt(source.getCrcyTxt());
        target.setProdLineTxt(source.getProdLineTxt());
        target.setIsDelete(source.getIsDelete());
        target.setSaleChannel(source.getSaleChannel());
        target.setSaleChannelTxt(source.getSaleChannelTxt());
        target.setCreditArea(source.getCreditArea());
        target.setCreditAreaTxt(source.getCreditAreaTxt());
        target.setSalesOrgTxt(source.getSalesOrgTxt());
        target.setDeleteReason(source.getDeleteReason());
        target.setDeleteTime(source.getDeleteTime());
        target.setDeleteBy(source.getDeleteBy());
        target.setSgbz(source.getSgbz());
        target.setTonAmt(source.getTonAmt());
        target.setUnit(source.getUnit());
        target.setInvoiceType(source.getInvoiceType());
        target.setGoods(source.getGoods());
        target.setCscode(source.getCscode());
        target.setCstext(source.getCstext());
        target.setMydd(source.getMydd());
        target.setMrtlClassCode(source.getMrtlClassCode());
        target.setMrtlLine(source.getMrtlLine());
        target.setMrtlLineTxt(source.getMrtlLineTxt());
        target.setZzsys(source.getZzsys());
        target.setZpryx(source.getZpryx());
//        target.setMtchReason(source.getMtchReason());
//        target.setMtchReasonTxt(source.getMtchReasonTxt());
//        target.setOrderMtchReason(source.getOrderMtchReason());
//        target.setOrderMtchReasonTxt(source.getOrderMtchReasonTxt());
//        target.setRefId(source.getRefId());
//        target.setIsSplit(source.getIsSplit());
//        target.setSplitCount(source.getSplitCount());
//        target.setSeqId(source.getSeqId());
        target.setBarCode(source.getBarCode());
        target.setVirtualVkorg(source.getVirtualVkorg());
        target.setDiscountAmount(source.getDiscountAmount());
//        target.setMtchKey(source.getMtchKey());
//        target.setMtchReasonRemark(source.getMtchReasonRemark());
        target.setOrderChannel(source.getOrderChannel());
        target.setOrderChannelTxt(source.getOrderChannelTxt());
        target.setPgiState(source.getPgiState());
        target.setInvoiceState(source.getInvoiceState());
        target.setBlCreateDate(source.getBlCreateDate());
//        target.setMtchMode(source.getMtchMode());
        target.setShippingPoint(source.getShippingPoint());
        target.setShippingPointTxt(source.getShippingPointTxt());
        target.setTallyPlant(source.getTallyPlant());
        target.setTallyPlantTxt(source.getTallyPlantTxt());
        target.setZdfNum(source.getZdfNum());
        target.setSoPrice(source.getSoPrice());
        target.setBoxNum(source.getBoxNum());
        target.setTonNum(source.getTonNum());
        target.setMinUnitNum(source.getMinUnitNum());
        target.setBolUnitNum(source.getBolUnitNum());
        target.setBoxPrice(source.getBoxPrice());
        target.setTonPrice(source.getTonPrice());
        target.setMinUnitPrice(source.getMinUnitPrice());
        target.setBolUnitPrice(source.getBolUnitPrice());
        target.setInvoicedNum(source.getInvoicedNum());
//        target.setGroupNo(source.getGroupNo());
        target.setShipType(source.getShipType());
        target.setShipCond(source.getShipCond());
        target.setIncoterms1(source.getIncoterms1());
        target.setPriceGrp(source.getPriceGrp());
        target.setPlant(source.getPlant());
        target.setAcctUnit(source.getAcctUnit());
//        target.setZdfBolNo(source.getZdfBolNo());
//        target.setZdfBolItemNo(source.getZdfBolItemNo());
        target.setLfart(source.getLfart());
        target.setKbetr(source.getKbetr());
        target.setOrderType(source.getOrderType());
//        target.setDataTypeFlag(source.getDataTypeFlag());
        if (!AcrcConstant.DATA_TYPE_FLAG_TH.equals(target.getDataTypeFlag())) {
            target.setBolNo(source.getBolNo());
            target.setBolItemNo(source.getBolItemNo());
            target.setSalesOrder(source.getSalesOrder());
            target.setSalesOrderItem(source.getSalesOrderItem());
            target.setPoNo(source.getPoNo());
        }
    }

    /**
     * @MethodName: setMktDeleInfo
     * @Description: 设置客户数据标记删除相关字段
     * @Author: yangmingrui
     * @Date: 2024/6/17 14:03
     * @param: mktData
     * @param: deleReason
     */
    public static void setMktDeleInfo(AcrcFormMarketData mktData, String deleReason) {
        //设置相关字段
        mktData.setIsDelete(1);
        mktData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
        mktData.setDeleteReason(deleReason);
        mktData.setDeleteTime(DateUtils.getTime());
        mktData.setDeleteBy(UserConstants.SYS_USER);
    }

    /**
     * @MethodName: isLoan
     * @Description: 根据开票类型判断是否是借贷项
     * @Author: yangmingrui
     * @Date: 2024/6/19 15:39
     * @param: invoiceType 开票类型
     * @return: boolean
     */
    public static boolean isLoan(String invoiceType) {
        return StringUtils.isNotEmpty(invoiceType)
                && (invoiceType.endsWith(AcrcConstant.INVOICE_TYPE_SUFFIX_CREDIT)
                || invoiceType.endsWith(AcrcConstant.INVOICE_TYPE_SUFFIX_DEBIT));
    }

    /**
     * @MethodName: getBukrsByVkorg
     * @Description: 根据销售组织查询公司代码
     * @Author: yangmingrui
     * @Date: 2024/6/24 16:28
     * @param: vkorg
     * @return: java.lang.String
     */
    public static String getBukrsByVkorg(String vkorg) {
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        MdmSapBukrs sapBukrs = acrcMdmService.queryBukrsByVkorg(vkorg);
        return ObjectUtil.isNotEmpty(sapBukrs) ? sapBukrs.getBukrs() : AcrcConstant.EMPTY_STRING;
    }

    /**
     * @MethodName: getBackgroundAccount
     * @Description: 获取后台账号
     * @Author: yangmingrui
     * @Date: 2024/6/27 14:41
     * @return: cn.wilmar.acrc.domain.MasterData
     */
    public static MasterData getBackendAccount() {
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<MasterData> dictList = acrcMdmService.loadDictData(UserConstants.DICT_TYPE_SYS_USER);

        return dictList.stream()
                .filter(md -> StringUtils.equalsIgnoreCase(UserConstants.CCP_SYS_USER_START_PROC, md.getValue()))
                .findFirst()
                .orElse(new MasterData());
    }

    /**
     * @MethodName: queryMdmCustSales
     * @Description: 获取客户销售信息
     * @Author: yangmingrui
     * @Date: 2024/7/2 14:10
     * @param: vkorg 销售组织
     * @param: bukrs 公司
     * @param: kunnr 客户
     * @param: bu 事业部
     * @return: com.ruoyi.system.api.domain.MdmCustomerSales
     */
    public static MdmCustomerSales queryMdmCustSales(String vkorg, String bukrs, String kunnr, String bu) {
        RemoteMdmDataService remoteMdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
        R<List<MdmCustomerSales>> custSalesR = remoteMdmDataService.getCustSales(bukrs, vkorg, bu, kunnr);
        if (custSalesR.getCode() == Constants.SUCCESS && CollUtil.isNotEmpty(custSalesR.getData())) {
            return custSalesR.getData().getFirst();
        } else {
            return null;
        }
    }

    public static void handleHkInfo(StacPayDataForm payDataForm) {
        if (ObjectUtil.isNotEmpty(payDataForm)) {
            payDataForm.setCreateTime(null);
            List<StacFormAcctDiscount> zkList = payDataForm.getZkList();
            if (CollUtil.isNotEmpty(zkList)) {
                zkList.forEach(obj -> obj.setCreatetime(null));
            }
            List<StacFormHkInvoice> fpList = payDataForm.getFpList();
            if (CollUtil.isNotEmpty(fpList)) {
                fpList.forEach(obj -> obj.setCreatetime(null));
            }
        }
    }

    /**
     * @MethodName: getBusIdByInstId
     * @Description: 根据流程实例号获取单据号
     * @Author: yangmingrui
     * @Date: 2024/7/17 21:22
     * @param: flowInstanceId 流程实例号
     * @return: java.lang.String
     */
    public static String getBusIdByInstId(String flowInstanceId) {
        if (StringUtils.isNotEmpty(flowInstanceId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                    .eq(CommCcpHead::getFlowInstanceId, flowInstanceId));
            if (CollUtil.isNotEmpty(commHeadList)) {
                return commHeadList.getFirst().getBusinessId();
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    /**
     * @MethodName: handleSapDelvoSplit
     * @Description: 处理提单拆分的情况
     * @Author: yangmingrui
     * @Date: 2024/7/25 17:42
     * @param: list 待处理的数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> handleSapDelvoSplit(List<AcrcFormSapData> list) {
        /**
         * 提单会存在拆分的情况，需要删除原始提单
         * 具体逻辑，同一提单号中，用所有的提单行项目号和uecha比较，如果提单行项目在uecha中，则该提单删除不取
         * vbeln		 posnr   uecha
         * 5647394968	900001	000010
         * 5647394968	900002	000010
         * 5647394968	900003	000010
         * 5647394968	000010	000000
         * 如上述示例，第四行 000010在uecha中，则该提单删除
         */
        if (CollUtil.isNotEmpty(list)) {
            List<AcrcRecordDelvo> recordsList = new ArrayList<>();
            for (int i = list.size() - 1; i >= 0; i--) {
                AcrcFormSapData sapData = list.get(i);
                String bolNo = sapData.getBolNo();
                String bolItem = sapData.getBolItemNo();
                if (StringUtils.isNotEmpty(bolNo) && StringUtils.isNotEmpty(bolItem)
                        && list.stream().anyMatch(item -> bolNo.equals(item.getBolNo()) && bolItem.equals(item.getUecha()))) {
                    //过滤掉的数据也需要记录对账记录，否则会再次查询出来，重复对账
                    AcrcRecordDelvo record = new AcrcRecordDelvo();
                    record.setVbeln(bolNo);
                    record.setPosnr(bolItem);
                    record.setBatchNo(null);
                    recordsList.add(record);
                    list.remove(sapData);
                }
            }

            //处理对账记录
            if (CollUtil.isNotEmpty(recordsList)) {
                RemoteMdmSapDelvoService remoteMdmSapDelvoService = SpringUtils.getBean(RemoteMdmSapDelvoService.class);
                remoteMdmSapDelvoService.saveRecord(recordsList, SecurityConstants.INNER);
            }

        }

        return list;
    }

    /**
     * @MethodName: getBatchRule
     * @Description: 获取对账批次对账规则，以对账批次为准
     * @Author: yangmingrui
     * @Date: 2024/8/5 11:42
     * @param: batchNo
     * @param: batchHead
     * @return: cn.wilmar.acrc.api.domain.AcrcRuleForm
     */
    public static AcrcRuleForm getBatchRule(String batchNo, AcrcFormBatchHead batchHead) {
        AcrcRuleForm ruleForm = new AcrcRuleForm();
        if (!ObjectUtil.isNotEmpty(batchHead)) {
            IAcrcFormBatchHeadService headService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            batchHead = headService.queryFormBatchHead(batchNo);
        }

        if (ObjectUtil.isNotEmpty(batchHead)) {
            ruleForm.setSalesOrg(batchHead.getSalesOrg());
            ruleForm.setSalesOrgTxt(batchHead.getSalesOrgTxt());
            ruleForm.setCustomer(batchHead.getCust());
            ruleForm.setCustomerTxt(batchHead.getCustTxt());
            ruleForm.setBu(batchHead.getBu());
            ruleForm.setBuTxt(batchHead.getBuTxt());
            ruleForm.setGrpDesc(batchHead.getGrp());
            ruleForm.setSysCode(batchHead.getSys());
            ruleForm.setSysTxt(batchHead.getSysTxt());
            ruleForm.setBukrs(batchHead.getCpyToSo());
            ruleForm.setBukrsTxt(batchHead.getCpyTxt());
            ruleForm.setBalanceAccountSource(batchHead.getBalanceAccountSource());
            ruleForm.setBalanceAccountType(batchHead.getBalanceAccountType());
            ruleForm.setBalanceCompareNumberType(batchHead.getBalanceCompareNumberType());
            ruleForm.setBalanceCompareAmountType(batchHead.getBalanceCompareAmountType());
            ruleForm.setPgiDay(batchHead.getPgiDay());
            ruleForm.setTicketToleranceL(batchHead.getTicketToleranceL());
            ruleForm.setTicketToleranceH(batchHead.getTicketToleranceH());
            ruleForm.setTicketToleranceType(batchHead.getTicketToleranceType());
            ruleForm.setTicketToleranceCondition(batchHead.getTicketToleranceCondition());
            ruleForm.setPreInvoice(batchHead.getPreInvoice());
            // #7000 客户结算规则增加数量容差字段
            ruleForm.setQuantityTolerance(batchHead.getQuantityTolerance());
            ruleForm.setQuantityToleranceL(batchHead.getQuantityToleranceL());
            ruleForm.setQuantityToleranceH(batchHead.getQuantityToleranceH());
            
        }
        return ruleForm;
    }

    /**
     * @MethodName: getBatchNo
     * @Description: 获取对账批次号
     * @Author: yangmingrui
     * @Date: 2024/8/19 9:32
     * @param: acrcBatchForm
     * @return: java.lang.String
     */
    public static String getBatchNo(AcrcBatchForm acrcBatchForm) {
        String batchNo = AcrcConstant.EMPTY_STRING;
        if (ObjectUtil.isNotEmpty(acrcBatchForm)) {
            batchNo = acrcBatchForm.getBatchNo();
            if (StringUtils.isEmpty(batchNo)) {
                //对账批次-抬头信息
                AcrcFormBatchHead head = acrcBatchForm.getHead();
                if (ObjectUtil.isNotEmpty(head)) {
                    batchNo = head.getBatchNo();
                }

                if (StringUtils.isEmpty(batchNo)) {
                    //对账批次-我司数据
                    List<AcrcFormSapData> sapList = acrcBatchForm.getSapList();
                    if (CollUtil.isNotEmpty(sapList)) {
                        batchNo = sapList.getFirst().getBatchNo();
                    }
                }

                if (StringUtils.isEmpty(batchNo)) {
                    //对账批次-客户数据
                    List<AcrcFormMarketData> mktList = acrcBatchForm.getMktList();
                    if (CollUtil.isNotEmpty(mktList)) {
                        batchNo = mktList.getFirst().getBatchNo();
                    }
                }
            }
        }
        return batchNo;
    }

    /**
     * @MethodName: getBatchNoByBizId
     * @Description: 根据业务ID获取对账批次号
     * @Author: yangmingrui
     * @Date: 2025/9/5 10:21
     * @param: bizId
     * @return: java.lang.String
     */
    public static String getBatchNoByBizId(String bizId) {
        if (StringUtils.isEmpty(bizId)) {
            return StringUtils.EMPTY;
        }
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(bizId);
        return ObjectUtil.isNotEmpty(head) ? head.getBatchNo() : StringUtils.EMPTY;
    }

    /**
     * @MethodName: fillXforceReportBackList
     * @Description: 创建云砺财务数据回告接口request
     * @Author: yangmingrui
     * @Date: 2024/8/29 21:53
     * @param: dataType 数据类型
     * @param: reportBackList 云砺财务数据回告接口request list
     * @param: xforceFinancialDataVO 云砺财务数据
     * @param: isSuccess 是否处理成功
     * @param: errMsg 错误信息
     */
    public static void fillXforceReportBackList(String dataType, List<XforceReportBackRequest> reportBackList,
                                                XforceFinancialDataVO xforceFinancialDataVO, boolean isSuccess, String errMsg) {
        //1、收货单
        if (AcrcConstant.XFORCE_FI_DOC_TYPE_GR.equals(dataType)) {
            List<XforceGoodsReceiptVO> grList = xforceFinancialDataVO.getGoodsReceiptData();
            if (CollUtil.isNotEmpty(grList)) {
                for (XforceGoodsReceiptVO bean : grList) {
                    String systemId = bean.getPBusinessId() + AcrcConstant.XFORCE_STR_CONNECTOR + bean.getVersionNo();
                    BatchFormUtils.setXforceReportBack(dataType, reportBackList, systemId, isSuccess, errMsg);
                }
            }
        }
        //2、退货单
        if (AcrcConstant.XFORCE_FI_DOC_TYPE_RO.equals(dataType)) {
            List<XforceReturnOrderVO> roList = xforceFinancialDataVO.getReturnOrderData();
            if (CollUtil.isNotEmpty(roList)) {
                for (XforceReturnOrderVO bean : roList) {
                    String systemId = bean.getPBusinessId() + AcrcConstant.XFORCE_STR_CONNECTOR + bean.getVersionNo();
                    BatchFormUtils.setXforceReportBack(dataType, reportBackList, systemId, isSuccess, errMsg);
                }
            }
        }
        //3、结算单
        if (AcrcConstant.XFORCE_FI_DOC_TYPE_ST.equals(dataType)) {
            List<XforceSettlementVO> stList = xforceFinancialDataVO.getSettlementData();
            if (CollUtil.isNotEmpty(stList)) {
                for (XforceSettlementVO bean : stList) {
                    String systemId = bean.getPBusinessId() + AcrcConstant.XFORCE_STR_CONNECTOR + bean.getVersionNo();
                    BatchFormUtils.setXforceReportBack(dataType, reportBackList, systemId, isSuccess, errMsg);
                }
            }
        }
        //4、付款单
        if (AcrcConstant.XFORCE_FI_DOC_TYPE_PO.equals(dataType)) {
            List<XforcePaymentVO> poList = xforceFinancialDataVO.getPaymentData();
            if (CollUtil.isNotEmpty(poList)) {
                for (XforcePaymentVO bean : poList) {
                    String systemId = bean.getPBusinessId() + AcrcConstant.XFORCE_STR_CONNECTOR + bean.getVersionNo();
                    BatchFormUtils.setXforceReportBack(dataType, reportBackList, systemId, isSuccess, errMsg);
                }
            }
        }
        //5、费用单
        if (AcrcConstant.XFORCE_FI_DOC_TYPE_EP.equals(dataType)) {
            List<XforceExpenseVO> epList = xforceFinancialDataVO.getExpenseData();
            if (CollUtil.isNotEmpty(epList)) {
                for (XforceExpenseVO bean : epList) {
                    String systemId = bean.getPBusinessLineId() + AcrcConstant.XFORCE_STR_CONNECTOR + bean.getVersionNo();
                    BatchFormUtils.setXforceReportBack(dataType, reportBackList, systemId, isSuccess, errMsg);
                }
            }
        }
    }

    /**
     * @MethodName: setXforceReportBack
     * @Description: 云砺回告接口字段赋值
     * @Author: yangmingrui
     * @Date: 2024/8/29 22:03
     * @param: dataType 单据类型
     * @param: reportBackList 回告信息list
     * @param: systemId
     * @param: isSuccess 是否接收成功
     * @param: errMsg 出错消息
     */
    public static void setXforceReportBack(String dataType, List<XforceReportBackRequest> reportBackList,
                                           String systemId, boolean isSuccess, String errMsg) {
        XforceReportBackRequest reportBackRequest = new XforceReportBackRequest();
        reportBackRequest.setSystemId(systemId);
        reportBackRequest.setBussType(dataType);
        reportBackRequest.setSussFlag(isSuccess ? StacConstant.COMM_RESULT_S : StacConstant.COMM_RESULT_E);
        reportBackRequest.setErrMsg(errMsg);
        reportBackList.add(reportBackRequest);
    }

    /**
     * @MethodName: getSaleEmployees
     * @Description: 获取业务员域账号
     * @Author: yangmingrui
     * @Date: 2024/9/14 9:44
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: bu 事业部
     * @return: java.lang.String
     */
    public static String getSaleEmployees(String vkorg, String kunnr, String bu) {
        String saleEmployees = AcrcConstant.EMPTY_STRING;
        IAcrcFormRuleService ruleService = SpringUtil.getBean(IAcrcFormRuleService.class);
        List<AcrcFormRuleContactsDTO> contactsList = ruleService.querySalesMan(vkorg, bu, kunnr);
        if (CollUtil.isNotEmpty(contactsList)) {
            saleEmployees = contactsList.getFirst().getContactsEmpId();
        }
        return saleEmployees;
    }

    /**
     * @param deleBy 删除人
     * @MethodName: changeToMarkDele
     * @Description: 将卖场数据转换为标记删除数据
     * @Author: yangmingrui
     * @Date: 2024/9/23 8:58
     * @param: list 卖场数据
     * @param: deleReason 删除原因
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    public static List<AcrcFormMarketDataDele> changeToMarkDele(List<AcrcFormMarketData> list, String deleReason, String deleBy) {
        List<AcrcFormMarketDataDele> markDeleList = new ArrayList<>();
        for (AcrcFormMarketData bean : list) {
            AcrcFormMarketDataDele markDele = new AcrcFormMarketDataDele();
            BeanUtils.copyProperties(bean, markDele);
            markDele.setDeleteReason(deleReason);
            markDele.setDeleteTime(DateUtils.getTime());
            markDele.setDeleteBy(deleBy);
            markDeleList.add(markDele);
        }
        return markDeleList;
    }

    /**
     * @MethodName: changeToMarketData
     * @Description: 将标记删除数据转为卖场数据
     * @Author: yangmingrui
     * @Date: 2024/10/8 15:40
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> changeToMarketData(List<AcrcFormMarketDataDele> list) {
        List<AcrcFormMarketData> markDeleList = new ArrayList<>();
        for (AcrcFormMarketDataDele bean : list) {
            AcrcFormMarketData marketData = new AcrcFormMarketData();
            BeanUtils.copyProperties(bean, marketData);
            markDeleList.add(marketData);
        }
        return markDeleList;
    }

    /**
     * @MethodName: isSalesReturnSo
     * @Description: 根据销售订单类型判断是否是退货
     * @Author: yangmingrui
     * @Date: 2024/9/23 17:21
     * @param: orderType 订单类型
     * @return: boolean
     */
    public static boolean isSalesReturnSo(String orderType) {
        return StringUtils.isNotEmpty(orderType) && StringUtils.endsWith(orderType, AcrcConstant.SALES_RETURN_SO_SUFFIX);
    }

    /**
     * @MethodName: disposeSalesReturnSo
     * @Description: 处理退货参照信息
     * @Author: yangmingrui
     * @Date: 2024/9/23 17:43
     * @param: list 待处理我司数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> disposeSalesReturnSo(List<AcrcFormSapData> list) {
        /*
         * 处理退货，对订单类型为**30的单据，销售订单IDOC vgbel&vgpos有值的即为参照创建的退货单，
         * vgbel&vgpos的值即为原单的系统发票号+发票行项目，将退货单的订单号、提单号、采购订单号覆盖成与原单一致；
         * vgbel&vgpos无值的，不做处理
         */
        if (CollUtil.isNotEmpty(list)) {
            //过滤出退货数据
            List<AcrcFormSapData> srList = list.stream().filter(
                    obj -> isSalesReturnSo(obj.getOrderType()) && StringUtils.isNotEmpty(obj.getRefSysInvoice())).toList();
//            log.info("disposeSalesReturnSo退货参照数据：{}", srList);
            if (CollUtil.isNotEmpty(srList)) {
                //查询系统发票行项目信息
                List<String> vbelnList = srList.stream().map(AcrcFormSapData::getRefSysInvoice).toList();
                RemoteMdmSapInvoiceService remoteMdmSapInvoiceService = SpringUtil.getBean(RemoteMdmSapInvoiceService.class);
                R<List<MdmSapInvoiceItem>> result = remoteMdmSapInvoiceService.getSapInvoiceItemListByVbelnList(
                        vbelnList, SecurityConstants.INNER);
                if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
                    Map<String, List<MdmSapInvoiceItem>> invoiceMap = result.getData().stream()
                            .collect(Collectors.groupingBy(
                                    obj -> obj.getInvoice() + AcrcConstant.STR_CONNECTOR + obj.getPosnr()));
                    for (AcrcFormSapData bean : srList) {
                        String originBolNo = bean.getBolNo();
                        String originBolItemNo = bean.getBolItemNo();
                        String keyStr = bean.getRefSysInvoice() + AcrcConstant.STR_CONNECTOR + bean.getRefInvoiceItem();
                        if (invoiceMap.containsKey(keyStr)) {
                            MdmSapInvoiceItem invoiceItem = invoiceMap.get(keyStr).getFirst();
                            bean.setBolNo(invoiceItem.getVgbel());
                            bean.setBolItemNo(invoiceItem.getVgpos());
                            bean.setSalesOrder(invoiceItem.getAubel());
                            bean.setSalesOrderItem(invoiceItem.getAupos());
                            bean.setPoNo(invoiceItem.getBstkd());
                            //将之前的提单号存在zdf信息中，系统会自动记录对账记录，下次不会再查出
                            bean.setZdfBolNo(originBolNo);
                            bean.setZdfBolItemNo(originBolItemNo);
                            //标记数据是有参照的退货单
                            bean.setDataTypeFlag(AcrcConstant.DATA_TYPE_FLAG_TH);
                        }
                    }
                }
            }
        }
        return list;
    }

    /**
     * @MethodName: getInProcUnMatchBusId
     * @Description: 根据对账批次及业务类型获取审批中的单据号
     * @Author: yangmingrui
     * @Date: 2024/9/26 23:01
     * @param: batchNo 对账批次号
     * @return: cn.wilmar.acrc.api.domain.CommCcpHead
     */
    public static CommCcpHead getInProcUnMatchBusId(String batchNo) {
        // 检查batchNo是否为空
        if (StringUtils.isEmpty(batchNo)) {
            return null;
        }

        // 获取服务层对象
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);

        // 根据对账批次号和业务类型查询
        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBatchNo, batchNo)
                .eq(CommCcpHead::getBusinessType, AcrcConstant.BUSINESS_TYPE_MATCH));

        if (CollUtil.isEmpty(commHeadList)) {
            return null;
        }

        // 提取businessId列表
        List<String> busidList = commHeadList.stream().map(CommCcpHead::getBusinessId).toList();

        // 查询单据状态
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
        if (CollUtil.isEmpty(procList)) {
            return null;
        }

        // 构建businessId到status的映射
        Map<String, String> procMap = procList.stream()
                .collect(Collectors.toMap(
                        FlowInstance::getBusinessId,
                        FlowInstance::getStatus,
                        (oldValue, newValue) -> newValue
                ));

        // 查找处于审批中的记录
        for (CommCcpHead head : commHeadList) {
            String busId = head.getBusinessId();
            String status = procMap.get(busId);
            if (ProcessConstants.Status.IN_PROCESS.getState().equals(status)) {
                return head; // 找到第一个处于审批中的记录，直接返回
            }
        }

        // 如果没有找到处于审批中的记录，返回null
        return null;
    }

    /**
     * @MethodName: getAdjustDelvoSapInfo
     * @Description: 获取调整提单的的sap信息
     * @Author: yangmingrui
     * @Date: 2024/10/12 16:08
     * @param: batchNo 对账批次号
     * @param: sapList sap数据列表
     * @return: java.util.Map<java.lang.String, cn.wilmar.acrc.domain.AcrcFormSapData>
     */
    public static Map<String, AcrcFormSapData> getAdjustDelvoSapInfo(String batchNo, List<AcrcFormSapData> sapList) {
        //获取调整提单的的sap信息,提交金税开票时需要传调整单自身的信息
        Map<String, AcrcFormSapData> map = new HashMap<>();
        List<AcrcFormSapData> tzList = sapList.stream().filter(
                obj -> AcrcConstant.DATA_TYPE_FLAG_TZ.equals(obj.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(obj.getDataTypeFlag())).toList();
        IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
        AcrcFormBatchHead head = batchHeadService.queryFormBatchHead(batchNo);
        if (ObjectUtil.isNotEmpty(head) && CollUtil.isNotEmpty(tzList)) {
            IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
            List<AcrcFormSapData> list = sapDataService.querySapBasisDataByBatch(head, tzList);
            if (CollUtil.isNotEmpty(list)) {
                map = list.stream()
                        .collect(Collectors.toMap(obj -> obj.getBolNo() + AcrcConstant.STR_CONNECTOR + obj.getBolItemNo(),
                                Function.identity(),
                                (existing, replacement) -> replacement
                        ));
            }
        }
        return map;
    }

    /**
     * @MethodName: isNumAmtAllZero
     * @Description: 判断客户数据中的数量和金额是否全为0
     * @Author: yangmingrui
     * @Date: 2024/10/15 9:38
     * @param: mktData
     * @return: boolean
     */
    public static boolean isNumAmtAllZero(AcrcFormMarketData mktData) {
        return
                //0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mktData.getAmtInbox())) &&
                0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mktData.getPriceAftDisc()))
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mktData.getPriceBefDisc()))
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mktData.getPriceAftDiscExtax()))
                        && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mktData.getPriceBefDiscExtax()));
    }

    /**
     * @MethodName: handleSapSingleData
     * @Description: 匹配时只存在我司单边数据异常处理
     * @Author: yangmingrui
     * @Date: 2024/10/16 17:43
     * @param: batchNo 对账批次号
     * @param: mktList 客户数据
     * @param: sapList 我司数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> handleSapSingleData(String batchNo, List<AcrcFormMarketData> mktList,
                                                               List<AcrcFormSapData> sapList) {
        if (CollUtil.isEmpty(mktList) && CollUtil.isNotEmpty(sapList)) {
            //如果匹配的时候，未匹配数据仅存在我司单边，则需要查出所有的客户数据，找到和单边我司数据相同分组的，恢复未匹配，重新匹配
            Map<Integer, Integer> sapMap = sapList.stream()
                    .collect(Collectors.toMap(
                            AcrcFormSapData::getGroupNo, // keyMapper，提取 groupNo 作为键
                            AcrcFormSapData::getGroupNo,               // valueMapper，提取 groupNo 作为值
                            (existing, replacement) -> existing // mergeFunction，处理键冲突（这里选择保留已有的）
                    ));

            IAcrcFormMarketDataService acrcFormMarketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
            List<AcrcFormMarketData> list = acrcFormMarketDataService.queryFormMarketDataFromMaster(batchNo, null);
            if (CollUtil.isNotEmpty(list)) {
                List<AcrcFormMarketData> tmpList = list.stream().filter(obj -> sapMap.containsKey(obj.getGroupNo())).toList();
                if (CollUtil.isNotEmpty(tmpList)) {
                    tmpList.forEach(mkt -> {
                        mkt.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
                        mkt.setMatchNo(null);
                        mkt.setVirtualNo(null);
                        mkt.setMtchKey(null);
                        mkt.setMtchReason(null);
                        mkt.setMtchReasonTxt(null);
                        mkt.setMtchReasonRemark(null);
                    });
                    acrcFormMarketDataService.updateBatchById(tmpList);
                    mktList = tmpList;
                }
            }
        }
        return mktList;
    }

    /**
     * @MethodName: querySameCustSapData
     * @Description: 查询相同客户的对账批次我司数据
     * @Author: yangmingrui
     * @Date: 2024/10/17 15:09
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    public static List<AcrcFormSapData> querySameCustSapData(List<AcrcFormSapData> list) {
        List<AcrcFormSapData> rsList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            AcrcFormSapData filter = list.getFirst();
            String salesOrg = filter.getSalesOrg();
            String cust = filter.getSaleTo();
            if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust)) {
                IAcrcFormSapDataService acrcFormSapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                rsList = acrcFormSapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                        .eq(AcrcFormSapData::getSalesOrg, salesOrg)
                        .eq(AcrcFormSapData::getSaleTo, cust));
            }
        }
        return rsList;
    }

    public static boolean isJobLocked(String batchNo) {
        IAcrcWebLockService webLockService = SpringUtils.getBean(IAcrcWebLockService.class);
        Map<String, String> batchWebLock = webLockService.getBatchWebLock(batchNo);
        if (CollUtil.isNotEmpty(batchWebLock)) {
            String lockUserName = batchWebLock.get(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_USERNAME);
            // 判断是否job锁
            String userId = BatchFormUtils.getBackendAccount().getValue();
            return StringUtils.equals(lockUserName, userId);
        }
        return false;
    }

    /**
     * @MethodName: sseSendMsg
     * @Description: SSE往前端推送消息
     * @Author: yangmingrui
     * @Date: 2024/12/6 16:18
     * @param: uid
     * @param: data
     * @param: msg
     * @param: isError
     */
    public static <T> void sseSendMsg(String uid, T data, String msg, boolean isError) {
        SseClient sseClient = SpringUtil.getBean(SseClient.class);
        if (isError) {
            sseClient.sendMessage(uid, UUID.randomUUID().toString(), R.fail(data, msg));
        } else {
            sseClient.sendMessage(uid, UUID.randomUUID().toString(), R.ok(data, msg));
        }
        log.info("BatchFormUtil.sseSendMsg uid:{},data:{},msg:{},isError:{}", uid, data, msg, isError);
    }

    /**
     * @MethodName: getSapAcctAmt
     * @Description: 获取我司数据对账金额
     * @Author: yangmingrui
     * @Date: 2024/12/19 16:04
     * @param: compareAmtType
     * @param: sapData
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getSapAcctAmt(String compareAmtType, AcrcFormSapData sapData) {
        BigDecimal acctAmt = BigDecimal.ZERO;
        if (ObjectUtil.isNotEmpty(sapData)) {
            acctAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET -> sapData.getPriceBefDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD -> sapData.getPriceBefDisc();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET -> sapData.getPriceAftDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD -> sapData.getPriceAftDisc();
                default -> BigDecimal.ZERO;
            };
        }
        return NumberUtil.nullToZero(acctAmt);
    }

    /**
     * @MethodName: getMktAcctAmt
     * @Description: 获取我司数据对账金额
     * @Author: yangmingrui
     * @Date: 2024/12/19 16:04
     * @param: compareAmtType
     * @param: mktData
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getMktAcctAmt(String compareAmtType, AcrcFormMarketData mktData) {
        BigDecimal acctAmt = BigDecimal.ZERO;
        if (ObjectUtil.isNotEmpty(mktData)) {
            acctAmt = switch (compareAmtType) {
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBDET -> mktData.getPriceBefDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PBD -> mktData.getPriceBefDisc();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PADET -> mktData.getPriceAftDiscExtax();
                case AcrcRuleConstant.BALANCE_COMPARE_AMOUNT_TYPE_PAD -> mktData.getPriceAftDisc();
                default -> BigDecimal.ZERO;
            };
        }
        return NumberUtil.nullToZero(acctAmt);
    }

    /**
     * @MethodName: fillOutInvoiceMethod
     * @Description: 补全CommHead开票方式字段
     * @Author: yangmingrui
     * @Date: 2024/12/24 15:41
     * @param: head
     */
    public static void fillOutInvoiceMethod(CommCcpHead head) {
        if (ObjectUtil.isNotEmpty(head)) {
            String vkorg = head.getSalesOrg();
            String kunnr = head.getCustomer();
            String bu = head.getBu();
            if (StringUtils.isNotEmpty(vkorg) && StringUtils.isNotEmpty(kunnr) && StringUtils.isNotEmpty(bu)) {
                IAcrcFormRuleService ruleService = SpringUtils.getBean(IAcrcFormRuleService.class);
                AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(vkorg, bu, kunnr);
                if (ObjectUtil.isNotEmpty(acrcRuleForm)) {
                    //开票方式
                    IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
                    Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
                    String invoiceMethod = acrcRuleForm.getInvoiceMethod();
                    head.setInvoiceMethod(invoiceMethod);
                    head.setInvoiceMethodTxt(invoiceMethodMap.get(invoiceMethod));
                }
            }
        }
    }

    /**
     * @MethodName: transferSpecCustTax
     * @Description: 卖场数率转换
     * @Author: yangmingrui
     * @Date: 2025/2/27 13:57
     * @param: taxStr
     * @return: java.math.BigDecimal
     */
    public static BigDecimal transferSpecCustTax(String taxStr) {
        BigDecimal tax = null;
        if (StringUtils.isNotEmpty(taxStr)) {
            tax = NumberUtil.toBigDecimal(taxStr);
            //如果有小于1的，说明原来传的是0.09,0.13格式的，需要X100
            if (tax.compareTo(BigDecimal.ONE) < 0) {
                tax = tax.multiply(new BigDecimal("100"));
            }
        }
        return tax;
    }

    /**
     * @MethodName: getSapDivisionMap
     * @Description: 获取产品组Map
     * @Author: yangmingrui
     * @Date: 2025/2/28 13:43
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getSapDivisionMap() {
        Map<String, String> sapDivisionMap = new HashMap<>();
        RemoteSapDivisionService sapDivisionService = SpringUtils.getBean(RemoteSapDivisionService.class);
        R<List<MdmSapDivision>> result = sapDivisionService.getAll(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            List<MdmSapDivision> list = result.getData();
            for (MdmSapDivision bean : list) {
                sapDivisionMap.put(bean.getSpart(), bean.getVtext());
            }
        }
        return sapDivisionMap;
    }

    /**
     * @MethodName: getInProcessProc
     * @Description: 获取对账批次审批中的子流程
     * @Author: yangmingrui
     * @Date: 2025/3/10 22:20
     * @param: batchNo 对账批次号
     * @return: java.util.List<cn.wilmar.acrc.api.domain.CommCcpHead>
     */
    public static List<CommCcpHead> getInProcessProc(String batchNo) {
        if (StringUtils.isEmpty(batchNo)) {
            return Collections.emptyList();
        }
        //查询公共表头
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.searchCommByBatchNo(batchNo);
        if (CollUtil.isEmpty(commHeadList)) {
            return Collections.emptyList();
        }

        List<String> businessIds = commHeadList.stream()
                .map(CommCcpHead::getBusinessId)
                .collect(Collectors.toList());
        //获取流程状态
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(businessIds);
        // businessIds不为空但flowInstances为空，说明commHeadList全部是草稿
        if (CollUtil.isEmpty(flowInstances)) {
            commHeadList.forEach(item -> item.setProcStatus(NumberUtil.parseInt(ProcessConstants.Status.APPL.getState())));
            return commHeadList;
        }

        Map<String, String> statusMap = flowInstances.stream()
                .collect(Collectors.toMap(
                        FlowInstance::getBusinessId,
                        FlowInstance::getStatus,
                        (existing, replacement) -> replacement));

        final String completed = ProcessConstants.Status.COMPLETED.getState();
        final String canceled = ProcessConstants.Status.CANCELED.getState();
        //获取需要的数据
        return commHeadList.stream()
                .filter(head -> {
                    String status = statusMap.get(head.getBusinessId());
                    //只要草稿和非完成，非作废的
                    return status == null || (!completed.equals(status) && !canceled.equals(status));
                })
                .peek(head -> {
                    String status = statusMap.get(head.getBusinessId());
                    head.setProcStatus(status != null ? NumberUtil.parseInt(status) : null);
                })
                .toList();
    }

    /**
     * @MethodName: isComplete
     * @Description: 判断单据是否审批完成
     * @Author: yangmingrui
     * @Date: 2025/3/11 14:47
     * @param: businessId 单据号
     * @return: boolean
     */
    public static boolean isComplete(String businessId) {
        if (StringUtils.isNotEmpty(businessId)) {
            List<String> idList = new ArrayList<>();
            idList.add(businessId);
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(idList);
            if (CollUtil.isNotEmpty(procList)) {
                String status = procList.getFirst().getStatus();
                return ProcessConstants.Status.COMPLETED.getState().equals(status)
                        || ProcessConstants.Status.CANCELED.getState().equals(status);
            }
        }
        return false;
    }

    /**
     * @MethodName: currentStepFinished
     * @Description: 判断当前节点是否处理完成
     * @Author: yangmingrui
     * @Date: 2025/3/15 20:56
     * @param: businessId 业务单号
     * @param: nodeId 要判断的节点id
     * @return: boolean
     */
    public static boolean currentStepFinished(String businessId, String nodeId) {
        if (StringUtils.isNotEmpty(businessId) && StringUtils.isNotEmpty(nodeId)) {
            RemoteFlowInstanceService remoteFlowInstanceService = SpringUtils.getBean(RemoteFlowInstanceService.class);
            R<FlowInstance> result = remoteFlowInstanceService.getProcInstInfo(businessId, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
                return Optional.ofNullable(result.getData().getCurrentNode())
                        .map(currentNode -> !nodeId.equals(currentNode.getNodeId()))
                        .orElse(false);
            }
        }
        return false;
    }

    /**
     * @MethodName: triggerNotifyAcctProc
     * @Description: 触发通知对账流程
     * @Author: yangmingrui
     * @Date: 2025/4/1 21:53
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bu 事业部
     */
    public static void triggerNotifyAcctProc(String salesOrg, String cust, String bu) {
        IAcrcFormRuleService acrcFormRuleService = SpringUtils.getBean(IAcrcFormRuleService.class);
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(salesOrg, bu, cust);
        if (ObjectUtil.isNotEmpty(ruleForm)
                && ruleForm.getBalanceAccountSource() != null
                && (ruleForm.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_WEBSITE)
                || ruleForm.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_EMAIL)
                || ruleForm.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_OTHER))) {
            IAcrcFormNotifyAcctService acrcFormNotifyAcctService = SpringUtils.getBean(IAcrcFormNotifyAcctService.class);
            acrcFormNotifyAcctService.sendNotifyAcctToMQ(ruleForm);
        }
    }

    /**
     * @MethodName: mergeBillDiscountData
     * @Description: 处理票折数据合并
     * @Author: yangmingrui
     * @Date: 2025/4/3 16:47
     * @param: vkorg 销售组织
     * @param: kunnr 客户
     * @param: bu 事业部
     * @param: mktList 卖场数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.BillMergeDataDTO>
     */
    public static List<BillMergeDataDTO> mergeBillDiscountData(String vkorg, String kunnr, String bu,
                                                               List<AcrcFormMarketData> mktList) {
        /*
         * 处理逻辑：
         * mktList待对账的客户数据，包含收退货数据及折让费用数据；过滤出折让费用数据单独处理；
         * 1、将折让费用先从mktList删除，等待合并后的折让费用数据重新加入mktList；
         * 2、对折让费用数据进行合并处理，合并后的slNo就以合并规则为准，
         * 3、BillMergeDataDTO中存储每一个合并的key以及对应的明细，最终得到result；
         * 4、等客户数据mktList加入对账批次成功，再将result更新对账批次
         */
        List<BillMergeDataDTO> result = new ArrayList<>();
        // 过滤出折扣类型数据并检查存在性
        List<AcrcFormMarketData> zrList = mktList.stream()
                .filter(item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))
                .toList();
        if (CollUtil.isEmpty(zrList)) {
            return result;
        }

        // 获取合并规则
        IFssc2Service fssc2Service = SpringUtils.getBean(IFssc2Service.class);
        List<BillDiscountMergeRuleDTO> mergeRuleList = fssc2Service.queryBillDiscountMergeRule(
                vkorg, bu, kunnr, AcrcConstant.MERGE_RULE_FORM_TYPE_DISCOUNT);
        if (CollUtil.isEmpty(mergeRuleList)) {
            return result;
        }

        String mergeRule = mergeRuleList.getFirst().getSumRule();
        if (!AcrcConstant.BILL_DISCOUNT_MERGE_RULE_01.equals(mergeRule)) {
            return result;
        }

        // 移除原折扣数据准备合并
        mktList.removeIf(item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()));
        //合并后的数据map
        Map<String, AcrcFormMarketData> mergeMap = new HashMap<>();

        // 按关键字段分组
        Map<String, List<AcrcFormMarketData>> groupMap = mktList.stream()
                .collect(Collectors.groupingBy(data ->
                        String.join(AcrcConstant.STR_CONNECTOR,
                                data.getDocNo(),
                                data.getExpenseName(),
                                String.valueOf(data.getTax()),
                                data.getSaleTo()
                        )
                ));

        // 遍历每个分组进行合并
        for (Map.Entry<String, List<AcrcFormMarketData>> entry : groupMap.entrySet()) {
            String mergeKey = entry.getKey();
            List<AcrcFormMarketData> details = entry.getValue();
            int size = details.size();
            if (1 == size) {
                //合并key只有一条的，不需要合并
                mktList.addAll(details);
            } else if (size > 1) {
                //合并key包含多条的，才需要合并
                // 初始化累加器
                BigDecimal totalBeforeTax = BigDecimal.ZERO;
                BigDecimal totalBeforeTaxEx = BigDecimal.ZERO;
                BigDecimal totalAfterTax = BigDecimal.ZERO;
                BigDecimal totalAfterTaxEx = BigDecimal.ZERO;
                BigDecimal totalAmtInBox = BigDecimal.ZERO;

                // 单次遍历计算总和
                for (AcrcFormMarketData detail : details) {
                    totalBeforeTax = totalBeforeTax.add(NumberUtil.nullToZero(detail.getPriceBefDisc()));
                    totalBeforeTaxEx = totalBeforeTaxEx.add(NumberUtil.nullToZero(detail.getPriceBefDiscExtax()));
                    totalAfterTax = totalAfterTax.add(NumberUtil.nullToZero(detail.getPriceAftDisc()));
                    totalAfterTaxEx = totalAfterTaxEx.add(NumberUtil.nullToZero(detail.getPriceAftDiscExtax()));
                    totalAmtInBox = totalAmtInBox.add(NumberUtil.nullToZero(detail.getAmtInbox()));
                }

                // 使用首条数据构建合并对象
                AcrcFormMarketData firstDetail = details.getFirst();
                AcrcFormMarketData merged = new AcrcFormMarketData();
                merged.setBatchNo(firstDetail.getBatchNo());
                merged.setSalesOrg(firstDetail.getSalesOrg());
                merged.setDocNo(firstDetail.getDocNo());
                merged.setSlDataType(firstDetail.getSlDataType());
                merged.setVoucherType(firstDetail.getVoucherType());
                merged.setVoucherTypeTxt(firstDetail.getVoucherTypeTxt());
                merged.setExpenseName(firstDetail.getExpenseName());
                merged.setTax(firstDetail.getTax());
                merged.setPriceBefDisc(totalBeforeTax);
                merged.setPriceBefDiscExtax(totalBeforeTaxEx);
                merged.setPriceAftDisc(totalAfterTax);
                merged.setPriceAftDiscExtax(totalAfterTaxEx);
                merged.setAmtInbox(totalAmtInBox);
                merged.setSumAmount(firstDetail.getSumAmount());
                merged.setMergeUuid(null);
                merged.setSlNo(mergeKey);
                merged.setIsMerge(1);
                merged.setSaleTo(firstDetail.getSaleTo());

                mergeMap.put(mergeKey, merged);
                result.add(new BillMergeDataDTO(mergeKey, details, CommonConstants.NO_FLAG));
            }
        }

        // 批量添加合并后的数据
        mktList.addAll(mergeMap.values());
        return result;
    }

    /**
     * @MethodName: getMergeDetail
     * @Description: 获取票折合并明细数据
     * @Author: yangmingrui
     * @Date: 2025/4/12 10:25
     * @param: mergeList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> getMergeDetail(List<BillMergeDataDTO> mergeList) {
        if (CollUtil.isEmpty(mergeList)) {
            return Collections.emptyList();
        }

        return mergeList.stream().flatMap(mergeData -> mergeData.getList().stream()).toList();
    }

    /**
     * @MethodName: getMergeDetailByBatchNo
     * @Description: 根据对账批次号获取票折合并明细数据
     * @Author: yangmingrui
     * @Date: 2025/4/12 11:47
     * @param: batchNo 对账批次号
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> getMergeDetailByBatchNo(String batchNo) {
        IDiffFormBillMergeDetailService billMergeDetailService = SpringUtils.getBean(IDiffFormBillMergeDetailService.class);
        List<DiffFormBillMergeDetail> mergeDataList = billMergeDetailService.searchByBatchNoFromMaster(batchNo);
        if (CollUtil.isNotEmpty(mergeDataList)) {
            return mergeDataList.stream()
                    .map(mergeData -> {
                        AcrcFormMarketData bean = new AcrcFormMarketData();
                        bean.setSlNo(mergeData.getUuid());
                        bean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
                        return bean;
                    })
                    .toList();
        }
        return Collections.emptyList();
    }

    /**
     * @MethodName: convertMergeDataToCust
     * @Description: 将合并数据转换为客户数据
     * @Author: yangmingrui
     * @Date: 2025/4/12 14:19
     * @param: mergeDataList 票折合并数据
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> convertMergeDataToCust(List<DiffFormBillMergeDetail> mergeDataList) {
        if (CollUtil.isNotEmpty(mergeDataList)) {
            return mergeDataList.stream()
                    .map(mergeData -> {
                        AcrcFormMarketData bean = new AcrcFormMarketData();
                        bean.setSlNo(mergeData.getUuid());
                        //合并数据均为票折数据
                        bean.setSlDataType(AcrcConstant.CUST_DATA_TYPE_DISCOUNT);
                        return bean;
                    })
                    .toList();
        }
        return Collections.emptyList();
    }

    /**
     * @MethodName: judgeMergeDelete
     * @Description: 判断合并的票折数据明细是否全部删除
     * @Author: yangmingrui
     * @Date: 2025/4/12 16:51
     * @param: billMergeData 票折合并数据
     * @param: zrList 云砺折让费用数据
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> judgeMergeDelete(List<DiffFormBillMergeDetail> billMergeData, List<AcrcFormDiscountFee> zrList) {
        Map<String, String> resultMap = new HashMap<>();

        // 处理空数据场景
        if (CollUtil.isEmpty(billMergeData) || CollUtil.isEmpty(zrList)) {
            return resultMap;
        }

        // 预处理：提取 zrList 的 UUID 状态
        Set<String> zrUuids = zrList.stream()
                .map(AcrcFormDiscountFee::getUuid)
                .collect(Collectors.toSet());
        Set<String> deletedUuids = zrList.stream()
                .filter(item -> CommonConstants.YES_FLAG.equalsIgnoreCase(item.getDele()))
                .map(AcrcFormDiscountFee::getUuid)
                .collect(Collectors.toSet());

        // 按 slNo 分组处理
        billMergeData.stream()
                .collect(Collectors.groupingBy(DiffFormBillMergeDetail::getSlNo))
                .forEach((slNo, details) -> {
                    boolean allDeleted = true;

                    for (DiffFormBillMergeDetail detail : details) {
                        String uuid = detail.getUuid();
                        // 合并判断逻辑：满足删除条件或不存在于 zrList
                        boolean deleFlag = deletedUuids.contains(uuid) || !zrUuids.contains(uuid);

                        // 实时更新全量删除状态
                        if (!deleFlag) {
                            allDeleted = false;
                            break;
                        }
                    }

                    resultMap.put(slNo, allDeleted ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
                });

        return resultMap;
    }

    /**
     * @MethodName: getMergedMarketData
     * @Description: 获取合并后的卖场数据
     * @Author: yangmingrui
     * @Date: 2025/4/12 21:35
     * @param: batchHead
     * @param: mktList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    public static List<AcrcFormMarketData> getMergedMarketData(AcrcFormBatchHead batchHead,
                                                               List<AcrcFormMarketData> mktList) {
        if (ObjectUtil.isEmpty(batchHead) || CollUtil.isEmpty(mktList)) {
            return Collections.emptyList();
        }

        String vkorg = batchHead.getSalesOrg();
        String kunnr = batchHead.getCust();
        String bu = batchHead.getBu();

        // 获取合并规则
        IFssc2Service fssc2Service = SpringUtils.getBean(IFssc2Service.class);
        List<BillDiscountMergeRuleDTO> mergeRuleList = fssc2Service.queryBillDiscountMergeRule(
                vkorg, bu, kunnr, AcrcConstant.MERGE_RULE_FORM_TYPE_DISCOUNT);
        if (CollUtil.isEmpty(mergeRuleList)) {
            return Collections.emptyList();
        }

        String mergeRule = mergeRuleList.getFirst().getSumRule();
        if (!AcrcConstant.BILL_DISCOUNT_MERGE_RULE_01.equals(mergeRule)) {
            return Collections.emptyList();
        }

        List<AcrcFormMarketData> result = new ArrayList<>();

        // 按关键字段分组
        Map<String, List<AcrcFormMarketData>> groupMap = mktList.stream()
                .collect(Collectors.groupingBy(data ->
                        String.join(AcrcConstant.STR_CONNECTOR,
                                data.getDocNo(),
                                data.getExpenseName(),
                                String.valueOf(data.getTax()),
                                data.getSaleTo()
                        )
                ));

        // 遍历每个分组进行合并
        for (Map.Entry<String, List<AcrcFormMarketData>> entry : groupMap.entrySet()) {
            String mergeKey = entry.getKey();
            List<AcrcFormMarketData> details = entry.getValue();
            int size = details.size();
            if (1 == size) {
                //合并key只有一条的，不需要合并
                result.addAll(details);
            } else if (size > 1) {
                //合并key包含多条的，才需要合并
                // 初始化累加器
                BigDecimal totalBeforeTax = BigDecimal.ZERO;
                BigDecimal totalBeforeTaxEx = BigDecimal.ZERO;
                BigDecimal totalAfterTax = BigDecimal.ZERO;
                BigDecimal totalAfterTaxEx = BigDecimal.ZERO;
                BigDecimal totalAmtInBox = BigDecimal.ZERO;

                // 单次遍历计算总和
                for (AcrcFormMarketData detail : details) {
                    totalBeforeTax = totalBeforeTax.add(NumberUtil.nullToZero(detail.getPriceBefDisc()));
                    totalBeforeTaxEx = totalBeforeTaxEx.add(NumberUtil.nullToZero(detail.getPriceBefDiscExtax()));
                    totalAfterTax = totalAfterTax.add(NumberUtil.nullToZero(detail.getPriceAftDisc()));
                    totalAfterTaxEx = totalAfterTaxEx.add(NumberUtil.nullToZero(detail.getPriceAftDiscExtax()));
                    totalAmtInBox = totalAmtInBox.add(NumberUtil.nullToZero(detail.getAmtInbox()));
                }

                // 使用首条数据构建合并对象
                AcrcFormMarketData firstDetail = details.getFirst();
                AcrcFormMarketData merged = new AcrcFormMarketData();
                merged.setBatchNo(firstDetail.getBatchNo());
                merged.setSalesOrg(firstDetail.getSalesOrg());
                merged.setDocNo(firstDetail.getDocNo());
                merged.setSlDataType(firstDetail.getSlDataType());
                merged.setVoucherType(firstDetail.getVoucherType());
                merged.setVoucherTypeTxt(firstDetail.getVoucherTypeTxt());
                merged.setExpenseName(firstDetail.getExpenseName());
                merged.setTax(firstDetail.getTax());
                merged.setPriceBefDisc(totalBeforeTax);
                merged.setPriceBefDiscExtax(totalBeforeTaxEx);
                merged.setPriceAftDisc(totalAfterTax);
                merged.setPriceAftDiscExtax(totalAfterTaxEx);
                merged.setAmtInbox(totalAmtInBox);
                merged.setSumAmount(firstDetail.getSumAmount());
                merged.setMergeUuid(null);
                merged.setSlNo(mergeKey);
                merged.setIsMerge(1);
                merged.setSaleTo(firstDetail.getSaleTo());
                result.add(merged);
            }
        }
        return result;
    }

    /**
     * @MethodName: canMtchByMrtl
     * @Description: 是否能按物料号匹配
     * @Author: yangmingrui
     * @Date: 2025/5/13 20:32
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    public static boolean canMtchByMrtl(String batchNo) {
        /*
         * 若对账规则包含商品编码/条码号，匹配时先用商品编码/条码号匹一遍，
         * 差异数量不为0的数据，再用客户数据的物料号（包含物料映射）匹一遍
         */
        if (StringUtils.isEmpty(batchNo)) {
            return false;
        }

        IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
        AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHeadFromMaster(batchNo);
        if (ObjectUtil.isEmpty(batchHead)) {
            return false;
        }

        //对账规则
        String acctRule = batchHead.getBalanceAccountRule();
        //对账规则是否包含商品编码/条码号
        return StringUtils.isNotEmpty(acctRule) && (acctRule.contains(AcrcConstant.RULE_BAR_CODE)
                || acctRule.contains(AcrcConstant.RULE_GOODS));
    }

    /**
     * @MethodName: replaceRuleByMrtl
     * @Description: 用物料号替换对行规则
     * @Author: yangmingrui
     * @Date: 2025/5/13 21:36
     * @param: mtchByMtch
     * @param: acctRule
     * @return: java.lang.String
     */
    public static String replaceRuleByMrtl(boolean mtchByMtch, String acctRule) {
        if (!mtchByMtch || StringUtils.isEmpty(acctRule)) {
            return acctRule;
        }

        // 定义需要替换的常量对（原常量 -> 替换常量）
        final String[][] REPLACE_PAIRS = {
                {AcrcConstant.RULE_BAR_CODE, AcrcConstant.RULE_MRTL},
                {AcrcConstant.RULE_GOODS, AcrcConstant.RULE_MRTL}
        };

        for (String[] pair : REPLACE_PAIRS) {
            acctRule = acctRule.replace(pair[0], pair[1]);
        }

        return acctRule;
    }

    /**
     * @MethodName: getMatnrPackUnit
     * @Description: 获取物料外包装单位
     * @Author: yangmingrui
     * @Date: 2025/5/23 17:41
     * @param: wlList
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getMatnrPackUnit(List<String> wlList) {
        // 1. 过滤 wlList 中的 null 值
        List<String> filteredWlList = Optional.ofNullable(wlList)
                .orElse(Collections.emptyList())
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(filteredWlList)) {
            return Collections.emptyMap();
        }

        RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
        R<List<MdmSapMaterialHead>> result = sysCommonService.getMdmSapMaterialHeadByList(
                filteredWlList, SecurityConstants.INNER);

        if (HttpStatus.SUCCESS != result.getCode()) {
            return Collections.emptyMap();
        }


        List<MdmSapMaterialHead> matList = result.getData();
        if (CollUtil.isEmpty(matList)) {
            return Collections.emptyMap();
        }

        Map<String, String> map = new HashMap<>();
        for (MdmSapMaterialHead mat : matList) {
            String matnr = mat.getMatnr();
            String zwunit = mat.getZwunit();
            map.put(matnr, zwunit);
        }
        return map;
    }

    public static void dealCustData(AcrcCustDataForm acrcCustDataForm) {
        if (ObjectUtil.isNotEmpty(acrcCustDataForm)) {
            List<AcrcFormDiscountFee> dfList = acrcCustDataForm.getDfList();
            if (CollUtil.isNotEmpty(dfList)) {
                dfList.forEach(bean -> {
                    bean.setZqhs(NumberUtil.round(bean.getZqhs(), 2));
                    bean.setZqws(NumberUtil.round(bean.getZqws(), 2));
                    bean.setZhhs(NumberUtil.round(bean.getZhhs(), 2));
                    bean.setZhws(NumberUtil.round(bean.getZhws(), 2));
                });
            }
        }
    }

    /**
     * @MethodName: countDistinctSalesUnitsByGroup
     * @Description: 统计每组销售单位数量
     * @Author: yangmingrui
     * @Date: 2025/6/10 11:28
     * @param: sapList
     * @return: java.util.Map<java.lang.Integer, java.lang.Integer>
     */
    public static Map<Integer, Integer> countDistinctSalesUnitsByGroup(List<AcrcFormSapData> sapList) {
        Map<Integer, Set<String>> distinctSalesUnitsByGroup = new HashMap<>();

        for (AcrcFormSapData data : sapList) {
            Integer groupNo = data.getGroupNo();
            String salesUnit = data.getSalesUnit();

            distinctSalesUnitsByGroup.computeIfAbsent(groupNo, k -> new HashSet<>()).add(salesUnit);
        }

        Map<Integer, Integer> result = new HashMap<>();
        for (Map.Entry<Integer, Set<String>> entry : distinctSalesUnitsByGroup.entrySet()) {
            result.put(entry.getKey(), entry.getValue().size());
        }

        return result;
    }

    /**
     * @MethodName: getBusinessType
     * @Description: 获取业务类型
     * @Author: yangmingrui
     * @Date: 2025/6/20 9:03
     * @param: businessId
     * @return: java.lang.String
     */
    public static String getBusinessType(String businessId) {
        String businessType = StringUtils.EMPTY;
        if (StringUtils.isNotEmpty(businessId)) {
            ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
            CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotNull(commCcpHead)) {
                businessType = commCcpHead.getBusinessType();
            }
        }
        return businessType;
    }

    /**
     * @MethodName: getMatHeadList
     * @Description: 获取物料抬头信息清单
     * @Author: yangmingrui
     * @Date: 2025/6/22 16:27
     * @param: wlList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialHead>
     */
    public static List<MdmSapMaterialHead> getMatHeadList(List<String> wlList) {
        List<MdmSapMaterialHead> list = new ArrayList<>();
        RemoteSysCommonService sysCommonService = SpringUtils.getBean(RemoteSysCommonService.class);
        R<List<MdmSapMaterialHead>> result = sysCommonService.getMdmSapMaterialHeadByList(wlList, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            list = result.getData();
        }
        return list;
    }

    public static BigDecimal convertZeroToNull(BigDecimal value) {
        if (null != value) {
            return 0 == value.compareTo(BigDecimal.ZERO) ? null : value;
        }
        return value;
    }

    /**
     * @MethodName: getMrtlMidClss
     * @Description: 获取物料中类Map
     * @Author: yangmingrui
     * @Date: 2025/6/29 18:58
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getMrtlMidClss() {
        // 处理贸易类型描述和物料中类描述
        Map<String, String> mrtlMidClassMap = new HashMap<>();
        RemoteMdmDataService remoteMdmDataService = SpringUtils.getBean(RemoteMdmDataService.class);
        R<List<MdmMaterialMidClass>> mdmMaterialMidClassR = remoteMdmDataService.listMatMidClass(SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == mdmMaterialMidClassR.getCode()) {
            List<MdmMaterialMidClass> mdmMaterialMidClassList = mdmMaterialMidClassR.getData();
            if (CollUtil.isNotEmpty(mdmMaterialMidClassList)) {
                mrtlMidClassMap.putAll(mdmMaterialMidClassList.stream()
                        .collect(Collectors.toMap(
                                MdmMaterialMidClass::getMidClass,
                                MdmMaterialMidClass::getMidClassTxt,
                                (key1, key2) -> key1)));
            }
        }
        return mrtlMidClassMap;
    }

    /**
     * @MethodName: linkCodeDesc
     * @Description: 拼接代码和描述和描述
     * @Author: yangmingrui
     * @Date: 2025/7/1 15:42
     * @param: linkSymbol
     * @param: code
     * @param: desc
     * @return: java.lang.String
     */
    public static String linkCodeDesc(String linkSymbol, String code, String desc) {
        if (StringUtils.isNotEmpty(code)) {
            if (StringUtils.isNotEmpty(desc)) {
                return String.join(linkSymbol, code, desc);
            }
            return code;
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: checkRequiredField
     * @Description: 校验必输字段
     * @Author: yangmingrui
     * @Date: 2025/7/10 10:26
     * @param: checkRequestFieldMap
     * @param: nullFieldList
     */
    public static void checkRequiredField(Map<String, String> checkRequestFieldMap, List<String> nullFieldList) {
        //checkRequestFieldMap的key是字段名称，value是字段值，如果字段值为空，则会返回为空的字段名称list
        checkRequestFieldMap.forEach((key, value) -> {
            if (StringUtils.isEmpty(value)) {
                nullFieldList.add(key);
            }
        });
    }

    /**
     * @MethodName: disPoseAcctAndSplitRecord
     * @Description: 处理对账及拆分记录
     * @Author: yangmingrui
     * @Date: 2024/5/8 11:51
     * @param: isSave
     * @param: head
     * @param: list
     * @return: boolean
     */
    public boolean disposeAcctAndSplitRecord(boolean isSave, AcrcFormBatchHead head,
                                             List<AcrcFormSapData> list, List<AcrcFormSapData> saveSplitList) {
        boolean rs = true;
        if (ObjectUtil.isNotEmpty(head) && CollUtil.isNotEmpty(list)) {
            //处理对账记录
            boolean rs1 = disposeAcctRecord(isSave, head, list);
            //处理拆分记录
            boolean rs2 = disposeSplitRecord(isSave, head, saveSplitList);

            rs = rs1 && rs2;
        }
        return rs;
    }

    /**
     * @MethodName: disposeAcctRecord
     * @Description: 处理对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/8 17:24
     * @param: isSave
     * @param: head
     * @param: list
     * @return: boolean
     */
    public boolean disposeAcctRecord(boolean isSave, AcrcFormBatchHead head, List<AcrcFormSapData> list) {
        boolean rs = true;
        R<Boolean> result = new R<>();
        result.setData(true);
        /*
         * isSave:true-保存；false-删除；加入对账批次的提单需要保存到对账记录表；从对账批次删除的，也需要同步删除提单对账记录；
         * 重要：如果删除操作，针对拆分的我司数据，只有拆分数据全部删除，才能删除对应的提单对账记录，否则不能删除
         */
        if (CollUtil.isNotEmpty(list)) {
            String batchNo = head.getBatchNo();
            List<AcrcRecordDelvo> recordsList = new ArrayList<>();
            Map<String, String> map = new HashMap<>();
            //拆分的单独处理
            List<AcrcFormSapData> splitList = list.stream().filter(obj -> 1 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
            //正常的非拆分数据
            List<AcrcFormSapData> normalList = list.stream().filter(obj -> 0 == NumberUtil.nullToZero(obj.getIsSplit())).toList();
            //处理正常数据
            if (CollUtil.isNotEmpty(normalList)) {
                for (AcrcFormSapData sap : normalList) {
                    String dataTypeFlag = sap.getDataTypeFlag();
                    if (AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                            || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) {
                        //有参照的退货单，有可能参照的提单还没对账，不能存参照提单的对账记录，只能存真实的提单信息
                        String zdfBolNo = sap.getZdfBolNo();
                        String zdfBolItemNo = sap.getZdfBolItemNo();
                        if (StringUtils.isNotEmpty(zdfBolNo) && StringUtils.isNotEmpty(zdfBolItemNo)) {
                            String zdfKey = zdfBolNo + AcrcConstant.STR_CONNECTOR + zdfBolItemNo;
                            if (!map.containsKey(zdfKey)) {
                                AcrcRecordDelvo zdfRecord = new AcrcRecordDelvo();
                                zdfRecord.setVbeln(zdfBolNo);
                                zdfRecord.setPosnr(zdfBolItemNo);
                                zdfRecord.setBatchNo(batchNo);
                                recordsList.add(zdfRecord);
                                map.put(zdfKey, zdfKey);
                            }
                        } else {
                            String bolNo = sap.getBolNo();
                            String bolItemNo = sap.getBolItemNo();
                            String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                            if (!map.containsKey(key)) {
                                AcrcRecordDelvo record = new AcrcRecordDelvo();
                                record.setVbeln(bolNo);
                                record.setPosnr(bolItemNo);
                                record.setBatchNo(batchNo);
                                recordsList.add(record);
                                map.put(key, key);
                            }
                        }
                    } else {
                        //提单信息
                        String bolNo = sap.getBolNo();
                        String bolItemNo = sap.getBolItemNo();
                        String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                        if (!map.containsKey(key)) {
                            AcrcRecordDelvo record = new AcrcRecordDelvo();
                            record.setVbeln(bolNo);
                            record.setPosnr(bolItemNo);
                            record.setBatchNo(batchNo);
                            recordsList.add(record);
                            map.put(key, key);
                        }

//                        //ZDF调整单的提单信息也需要记录
//                        String zdfBolNo = sap.getZdfBolNo();
//                        if (StringUtils.isNotEmpty(zdfBolNo)) {
//                            String zdfBolItemNo = sap.getZdfBolItemNo();
//                            String zdfKey = zdfBolNo + AcrcConstant.STR_CONNECTOR + zdfBolItemNo;
//                            if (!map.containsKey(zdfKey)) {
//                                AcrcRecordDelvo zdfRecord = new AcrcRecordDelvo();
//                                zdfRecord.setVbeln(zdfBolNo);
//                                zdfRecord.setPosnr(zdfBolItemNo);
//                                zdfRecord.setBatchNo(batchNo);
//                                recordsList.add(zdfRecord);
//                                map.put(zdfKey, zdfKey);
//                            }
//                        }
                    }
                }
            }
            /*
             * 处理拆分数据：
             * 根据相同系统发票信息，在拆分记录中的数量和list进行比较
             * 如果拆分记录中的数量大于list中的，则不需要删除对账记录；
             * 如果相等，则需要删除对账记录；
             * 拆分记录中的数量不可能小于list中的
             */
            if (CollUtil.isNotEmpty(splitList)) {
                //查询拆分记录
                IDiffFormSapdataSplitService splitService = SpringUtils.getBean(IDiffFormSapdataSplitService.class);
                String vkorg = head.getSalesOrg();
                String kunnr = head.getCust();
                String bu = head.getBu();
                List<DiffFormSapdataSplit> splitRecordList = splitService.searchSplitDataNoMerge(vkorg, bu, kunnr);
                if (CollUtil.isNotEmpty(splitRecordList)) {
                    //统计拆分记录中的数量
                    Map<String, Long> splitCountMap = splitRecordList.stream()
                            .collect(Collectors.groupingBy(
                                    diffForm -> diffForm.getSysInvoice() + AcrcConstant.STR_CONNECTOR + diffForm.getInvoiceItem(),
                                    Collectors.counting()
                            ));
                    //统计list中的数量
                    Map<String, Long> sapCountMap = splitList.stream()
                            .collect(Collectors.groupingBy(
                                    sap -> sap.getSysInvoice() + AcrcConstant.STR_CONNECTOR + sap.getInvoiceItem(),
                                    Collectors.counting()
                            ));
                    for (AcrcFormSapData sap : splitList) {
                        String sysInvoice = sap.getSysInvoice();
                        String invoiceItem = sap.getInvoiceItem();
                        String ivKey = sysInvoice + AcrcConstant.STR_CONNECTOR + invoiceItem;
                        Long splitNum = NumberUtil.nullToZero(splitCountMap.get(ivKey));
                        Long sapNum = NumberUtil.nullToZero(sapCountMap.get(ivKey));

                        String dataTypeFlag = sap.getDataTypeFlag();
                        if (AcrcConstant.DATA_TYPE_FLAG_TH.equals(dataTypeFlag)
                                || AcrcConstant.DATA_TYPE_FLAG_TZ.equals(dataTypeFlag)
                                || AcrcConstant.DATA_TYPE_FLAG_OD.equals(dataTypeFlag)) {
                            //有参照的退货单，有可能参照的提单还没对账，不能存对账记录，只能存真实的提单信息
                            if (isSave || (!isSave && sapNum >= splitNum)) {
                                //保存必须记录，如果是删除，则必须拆分的全部删除，才能删除对账记录
                                String zdfBolNo = sap.getZdfBolNo();
                                String zdfBolItemNo = sap.getZdfBolItemNo();
                                if (StringUtils.isNotEmpty(zdfBolNo) && StringUtils.isNotEmpty(zdfBolItemNo)) {
                                    String zdfKey = zdfBolNo + AcrcConstant.STR_CONNECTOR + zdfBolItemNo;
                                    if (!map.containsKey(zdfKey)) {
                                        AcrcRecordDelvo zdfRecord = new AcrcRecordDelvo();
                                        zdfRecord.setVbeln(zdfBolNo);
                                        zdfRecord.setPosnr(zdfBolItemNo);
                                        zdfRecord.setBatchNo(batchNo);
                                        recordsList.add(zdfRecord);
                                        map.put(zdfKey, zdfKey);
                                    }
                                } else {
                                    String bolNo = sap.getBolNo();
                                    String bolItemNo = sap.getBolItemNo();
                                    String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                                    if (!map.containsKey(key)) {
                                        AcrcRecordDelvo record = new AcrcRecordDelvo();
                                        record.setVbeln(bolNo);
                                        record.setPosnr(bolItemNo);
                                        record.setBatchNo(batchNo);
                                        recordsList.add(record);
                                        map.put(key, key);
                                    }
                                }
                            }
                        } else {
                            //保存必须记录，如果是删除，则必须拆分的全部删除，才能删除对账记录
                            if (isSave || (!isSave && sapNum >= splitNum)) {
                                String bolNo = sap.getBolNo();
                                String bolItemNo = sap.getBolItemNo();
                                String key = bolNo + AcrcConstant.STR_CONNECTOR + bolItemNo;
                                if (!map.containsKey(key)) {
                                    AcrcRecordDelvo record = new AcrcRecordDelvo();
                                    record.setVbeln(bolNo);
                                    record.setPosnr(bolItemNo);
                                    record.setBatchNo(batchNo);
                                    recordsList.add(record);
                                    map.put(key, key);
                                }
//
//                                //ZDF调整单的提单信息也需要记录
//                                String zdfBolNo = sap.getZdfBolNo();
//                                if (StringUtils.isNotEmpty(zdfBolNo)) {
//                                    String zdfBolItemNo = sap.getZdfBolItemNo();
//                                    String zdfKey = zdfBolNo + AcrcConstant.STR_CONNECTOR + zdfBolItemNo;
//                                    if (!map.containsKey(zdfKey)) {
//                                        AcrcRecordDelvo zdfRecord = new AcrcRecordDelvo();
//                                        zdfRecord.setVbeln(zdfBolNo);
//                                        zdfRecord.setPosnr(zdfBolItemNo);
//                                        zdfRecord.setBatchNo(batchNo);
//                                        recordsList.add(zdfRecord);
//                                        map.put(zdfKey, zdfKey);
//                                    }
//                                }
                            }
                        }
                    }
                }
            }

            //处理对账记录
            if (CollUtil.isNotEmpty(recordsList)) {
                RemoteMdmSapDelvoService remoteMdmSapDelvoService = SpringUtils.getBean(RemoteMdmSapDelvoService.class);
                if (isSave) {
                    result = remoteMdmSapDelvoService.saveRecord(recordsList, SecurityConstants.INNER);
                } else {
                    result = remoteMdmSapDelvoService.deleteRecord(recordsList, SecurityConstants.INNER);
                }
                if (HttpStatus.SUCCESS != result.getCode()) {
                    result.setData(false);
                    throw new ServiceException("处理对账记录失败！");
                }
                //记录日志
                String msg = JSONUtil.toJsonStr(recordsList);
                BatchFormUtils.saveAcctLog(
                        head, null,
                        isSave ? AcrcConstant.LOG_OP_TYPE_SAVE_ACCT_RECORD : AcrcConstant.LOG_OP_TYPE_DELE_ACCT_RECORD,
                        msg, AcrcConstant.MSG_TYPE_INFO);
            }
        }
        rs = result.getData();
        return rs;
    }

    /**
     * @MethodName: disposeSplitRecord
     * @Description: 处理拆分记录-仅处理有拆分历史的拆分数据，首次拆分由无法匹配流程处理
     * @Author: yangmingrui
     * @Date: 2024/5/8 17:25
     * @param: isSave
     * @param: head
     * @param: list
     * @return: boolean
     */
    public boolean disposeSplitRecord(boolean isSave, AcrcFormBatchHead head, List<AcrcFormSapData> splitList) {
        boolean rs = true;
        String batchNo = head.getBatchNo();
        //先过滤出拆分记录
        if (CollUtil.isNotEmpty(splitList)) {
            IDiffFormSapdataSplitService splitService = SpringUtils.getBean(IDiffFormSapdataSplitService.class);
            if (isSave) {
                //需要将原始的数据查出来，赋值用
                //查询拆分记录
                String vkorg = head.getSalesOrg();
                String kunnr = head.getCust();
                String bu = head.getBu();
                List<DiffFormSapdataSplit> splitRecordList = splitService.searchSplitData(vkorg, bu, kunnr);
                Map<String, List<DiffFormSapdataSplit>> splitCountMap = new HashMap<>();
                if (CollUtil.isNotEmpty(splitRecordList)) {
                    // 根据系统发票号+发票行项目号分组
                    splitCountMap = splitRecordList.stream()
                            .collect(Collectors.groupingBy(
                                    diffForm -> diffForm.getSysInvoice() + AcrcConstant.STR_CONNECTOR + diffForm.getInvoiceItem()
                            ));
                }
                Map<String, List<AcrcFormSapData>> sapMap = new HashMap<>();
                if (splitList.stream().anyMatch(sap -> null == sap.getId())) {
                    IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                    List<AcrcFormSapData> batchSapList = sapDataService.queryFormSapDataFromMaster(batchNo, null);
                    if (CollUtil.isNotEmpty(batchSapList)) {
                        sapMap = batchSapList.stream().collect(Collectors.groupingBy(
                                sap -> String.join(
                                        AcrcConstant.STR_CONNECTOR,
                                        sap.getSysInvoice(),
                                        sap.getInvoiceItem(),
                                        null == sap.getGroupNo() ? "" : sap.getGroupNo().toString())
                        ));
                    }
                }
                List<DiffFormSapdataSplit> saveList = new ArrayList<>();
                for (AcrcFormSapData sap : splitList) {
                    String sysInvoice = sap.getSysInvoice();
                    String invoiceItem = sap.getInvoiceItem();
                    String groupNo = null == sap.getGroupNo() ? "" : sap.getGroupNo().toString();
                    String splitKey = String.join(AcrcConstant.STR_CONNECTOR, sap.getSysInvoice(), sap.getInvoiceItem(), groupNo);
                    Long refId = sap.getId();
                    if (null == refId && sapMap.containsKey(splitKey) && CollUtil.isNotEmpty(sapMap.get(splitKey))) {
                        refId = sapMap.get(splitKey).getFirst().getId();
                    }
                    String keyStr = sysInvoice + AcrcConstant.STR_CONNECTOR + invoiceItem;
                    if (splitCountMap.containsKey(keyStr)) {
                        DiffFormSapdataSplit splitSapdata;
                        List<DiffFormSapdataSplit> tempSplitsList = splitCountMap.get(keyStr);
                        // 根据对账批次号+RefId，判断拆分数据是否已存在，存在时更新拆分数量
                        Long finalRefId = refId;
                        List<DiffFormSapdataSplit> currentList = tempSplitsList.
                                stream()
                                .filter(item -> StringUtils.equals(item.getBatchNo(), batchNo) && Objects.equals(item.getRefId(), finalRefId))
                                .toList();
                        if (CollUtil.isNotEmpty(currentList)) {
                            // 有当前数据时，更新拆分数据
                            splitSapdata = currentList.getFirst();
                            // 拆分数量无变化时，跳过
                            if (splitSapdata.getSplitSalesAmt().compareTo(sap.getSalesAmt()) == 0) {
                                continue;
                            }
                        } else {
                            // 不存在，且有拆分历史记录时，参考第一次参数数据新增拆分记录
                            splitSapdata = tempSplitsList.getFirst();
                            //  清空ID
                            splitSapdata.setId(null);
                            // 更新业务数据
                            splitSapdata.setBatchNo(batchNo);
                            splitSapdata.setRefId(refId);
                            splitSapdata.setCreateBy(sap.getCreateBy());
                            splitSapdata.setCreateTime(null);
                        }
                        // 赋值拆分数量和拆分金额
                        splitSapdata.setSplitSalesAmt(sap.getSalesAmt());
                        splitSapdata.setSplitBoxNum(sap.getBoxNum());
                        splitSapdata.setSplitTonNum(sap.getTonNum());
                        splitSapdata.setSplitMinUnitNum(sap.getMinUnitNum());
                        splitSapdata.setSplitBolUnitNum(sap.getBolUnitNum());
                        splitSapdata.setSplitPriceAftDisc(sap.getPriceAftDisc());
                        splitSapdata.setSplitPriceBefDisc(sap.getPriceBefDisc());
                        splitSapdata.setSplitPriceAftDiscExtax(sap.getPriceAftDiscExtax());
                        splitSapdata.setSplitPriceBefDiscExtax(sap.getPriceBefDiscExtax());
                        splitSapdata.setGroupNo(sap.getGroupNo());
                        splitSapdata.setVirtualNo(sap.getVirtualNo());
                        splitSapdata.setMtchReason(sap.getMtchReason());
                        splitSapdata.setUpdateBy(sap.getUpdateBy());
                        splitSapdata.setUpdateTime(null);
                        saveList.add(splitSapdata);
                    }
                }
                //保存拆分数据
                if (CollUtil.isNotEmpty(saveList)) {
                    rs = splitService.saveOrUpdateBatch(saveList);
                }
            } else {
                //删除我司数据时，需要删除拆分记录
                List<Long> refIdList = splitList.stream().map(AcrcFormSapData::getId) // 过滤掉id为null的项
                        .filter(Objects::nonNull)
                        .toList();
                //删除拆分数据
                if (CollUtil.isNotEmpty(refIdList)) {
                    rs = splitService.deleteSplitData(batchNo, null, null, refIdList);
                }
            }
        }
        return rs;
    }

    /**
     * @MethodName: sapZeroAmount
     * @Description: 判断是否是金额为0的我司数据
     * @Author: yangmingrui
     * @Date: 2025/7/18 16:57
     * @param: sap
     * @return: boolean
     */
    public static boolean sapZeroAmount(AcrcFormSapData sap) {
        //对账数据排除有系统发票号且金额=0的数据（即系统发票号有值且KZWI1=0）,PriceAftDisc(kzwi1)
        return StringUtils.isNotEmpty(sap.getSysInvoice()) && 0 == BigDecimal.ZERO.compareTo(sap.getPriceAftDisc());
    }

    /**
     * @MethodName: handlePriceDiffConvertFactor
     * @Description: 获取折扣金额转成销售单位折扣金额的转换系数
     * @Author: yangmingrui
     * @Date: 2025/7/29 15:57
     * @param: list
     */
    public static void handlePriceDiffConvertFactor(List<DiffFormSpreadBatch> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<String> wlList = list.stream().map(DiffFormSpreadBatch::getMrtl).filter(StringUtils::isNotEmpty).distinct().toList();
        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(wlList);
        for (DiffFormSpreadBatch data : list) {
            String mrtl = data.getMrtl();
            String salesUnit = data.getSalesUnit();
            String kmein = data.getKmein();
            String batchUnit = data.getBatchUnit();

            if (StringUtils.equals(kmein, salesUnit)) {
                data.setConvertFactor(BigDecimal.ONE);
            }

            if (StringUtils.equals(kmein, batchUnit)) {
                data.setAcctConvertFactor(BigDecimal.ONE);
            }

            List<MdmSapMaterialUnit> matUnitList = matUnitMap.get(mrtl);
            if (StringUtils.isEmpty(mrtl) || StringUtils.isEmpty(salesUnit) || StringUtils.isEmpty(kmein)
                    || CollUtil.isEmpty(matUnitList)) {
                continue;
            }
            //获取转换系数
            data.setConvertFactor(BatchFormUtils.getPriceDiffConvertFactor(kmein, salesUnit, matUnitList));
            data.setAcctConvertFactor(BatchFormUtils.getPriceDiffConvertFactor(kmein, batchUnit, matUnitList));
        }
    }

    /**
     * @MethodName: getPriceDiffConvertFactor
     * @Description: 获取折扣金额转成销售单位折扣金额的转换系数
     * @Author: yangmingrui
     * @Date: 2025/7/29 16:14
     * @param: sourceUnit
     * @param: targetUnit
     * @param: matUnitList
     * @return: java.math.BigDecimal
     */
    public static BigDecimal getPriceDiffConvertFactor(String sourceUnit, String targetUnit, List<MdmSapMaterialUnit> matUnitList) {
        if (StringUtils.isEmpty(sourceUnit) || StringUtils.isEmpty(targetUnit) || CollUtil.isEmpty(matUnitList)) {
            return BigDecimal.ZERO;
        }
        if (StringUtils.equals(sourceUnit, targetUnit)) {
            return BigDecimal.ONE;
        } else {
            /*
             * 1、找到meinh=当前单位的行，umrez1，umren1
             * 2、找到meinh=目标单位的行，umrez2，umren2
             * 转换系数 = umrez1/unren1   x  umren2/umrez2
             */
            List<MdmSapMaterialUnit> sourceConvertList = matUnitList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit)).toList();
            List<MdmSapMaterialUnit> targetConvertList = matUnitList.stream().filter(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), targetUnit)).toList();
            if (CollUtil.isNotEmpty(sourceConvertList) && CollUtil.isNotEmpty(targetConvertList)) {
                MdmSapMaterialUnit sourceConvert = sourceConvertList.getFirst();
                BigDecimal umrez1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmrez())));
                BigDecimal umren1 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(sourceConvert.getUmren())));
                MdmSapMaterialUnit targetConvert = targetConvertList.getFirst();
                BigDecimal umrez2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmrez())));
                BigDecimal umren2 = NumberUtil.nullToZero(NumberUtil.toBigDecimal(StringUtils.trim(targetConvert.getUmren())));

                BigDecimal denominator = NumberUtil.mul(umren1, umrez2);
                if (!NumberUtil.equals(denominator, BigDecimal.ZERO)) {
                    return NumberUtil.div(denominator, NumberUtil.mul(umrez1, umren2), 4, RoundingMode.HALF_UP);
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * @MethodName: isOriginQuanMtched
     * @Description: 判断是否是原始数量的匹配
     * @Author: yangmingrui
     * @Date: 2025/8/13 21:38
     * @param: compareNumType
     * @param: compareData
     * @return: boolean
     */
    public static boolean isOriginQuanMtched(String compareNumType, CompareDataDTO compareData) {
        // 判断数量差是否为零（使用内联表达式）
        boolean isQuanMtched = BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(compareData.getOriginDiffAmt())) == 0;

        // 合并条件判断，直接返回结果
        return isQuanMtched && (
                (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumType)
                        && compareData.isSameSapSalesUnit()
                )
        );
    }

    /**
     * @MethodName: existsInProc
     * @Description: 是否存在审批中的流程
     * @Author: yangmingrui
     * @Date: 2025/8/26 15:58
     * @param: busidList
     * @return: boolean
     */
    public static boolean existsInProc(List<String> busidList) {
        boolean hasInProcFlow = false;
        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            if (CollUtil.isNotEmpty(procList)) {
                Map<String, String> procMap = procList.stream()
                        .collect(Collectors.toMap(
                                FlowInstance::getBusinessId,  // 键是businessId
                                FlowInstance::getStatus,      // 值是status
                                (oldValue, newValue) -> newValue
                        ));

                for (String busId : busidList) {
                    String status = procMap.get(busId);
                    if (StringUtils.isEmpty(status) || (!ProcessConstants.Status.COMPLETED.getState().equals(status)
                            && !ProcessConstants.Status.CANCELED.getState().equals(status))) {
                        hasInProcFlow = true;
                        break;
                    }
                }
            } else {
                //busidList不为空的情况下procList为空， 说明busidList全部是草稿
                hasInProcFlow = true;
            }
        }

        return hasInProcFlow;
    }

    /**
     * @MethodName: handleVoucherTypeTxt
     * @Description: 处理收退货类型
     * @Author: yangmingrui
     * @Date: 2025/8/29 10:55
     * @param: mktData
     * @param: mktDeleData
     */
    public static void handleVoucherTypeTxt(Object data) {
        if (data != null) {
            processVoucherType(data);
        }
    }

    // 内部处理方法，不作为公开方法
    private static void processVoucherType(Object data) {
        // 使用instanceof检查类型，因为两个参数类型不同但有相同方法
        if (data instanceof AcrcFormMarketData) {
            AcrcFormMarketData marketData = (AcrcFormMarketData) data;
            if (AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(marketData.getSlDataType())) {
                marketData.setVoucherTypeTxt("票折费用");
            } else {
                if ("实销实补".equals(marketData.getVoucherType())) {
                    marketData.setVoucherTypeTxt("实销实补");
                } else {
                    marketData.setVoucherTypeTxt("收退货");
                }
            }
        } else if (data instanceof AcrcFormMarketDataDele) {
            AcrcFormMarketDataDele marketDeleData = (AcrcFormMarketDataDele) data;
            if (AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(marketDeleData.getSlDataType())) {
                marketDeleData.setVoucherTypeTxt("票折费用");
            } else {
                if ("实销实补".equals(marketDeleData.getVoucherType())) {
                    marketDeleData.setVoucherTypeTxt("实销实补");
                } else {
                    marketDeleData.setVoucherTypeTxt("收退货");
                }
            }
        }
    }

    /**
     * @MethodName: getInValidMrtlList
     * @Description: 获取无效的物料号集合
     * @Author: yangmingrui
     * @Date: 2025/9/9 15:00
     * @param: mrtlList
     * @return: java.util.List<java.lang.String>
     */
    public static List<String> getInValidMrtlList(List<String> mrtlList) {
        if (CollUtil.isEmpty(mrtlList)) {
            return CollUtil.toList();
        }

        Map<String, MdmSapMaterialHead> matHeadMap = BatchFormUtils.getMatHeadMap(mrtlList);
        if (CollUtil.isEmpty(matHeadMap)) {
            return mrtlList;
        }
        return mrtlList.stream().filter(mrtl -> !matHeadMap.containsKey(mrtl)).collect(Collectors.toList());
    }

    /**
     * @MethodName: getInProcFlow
     * @Description: 获取审批中的单据信息
     * @Author: yangmingrui
     * @Date: 2025/9/16 21:45
     * @param: batchNo
     * @param: procType
     * @param: businessType
     * @return: java.util.List<java.lang.String>
     */
    public static List<String> getInProcFlow(String batchNo, String procType, String businessType) {
        // 参数校验
        if (StringUtils.isEmpty(batchNo)) {
            return Collections.emptyList();
        }

        // 查询对账批次头信息
        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(StringUtils.isNotEmpty(batchNo), CommCcpHead::getBatchNo, batchNo)
                .eq(StringUtils.isNotEmpty(procType), CommCcpHead::getProcType, procType)
                .eq(StringUtils.isNotEmpty(businessType), CommCcpHead::getBusinessType, businessType));

        // 如果没有找到批次头信息，返回空列表
        if (CollUtil.isEmpty(commHeadList)) {
            return Collections.emptyList();
        }

        // 提取业务ID列表
        List<String> busidList = commHeadList.stream()
                .map(CommCcpHead::getBusinessId)
                .filter(StringUtils::isNotEmpty)
                .toList();

        if (CollUtil.isEmpty(busidList)) {
            return Collections.emptyList();
        }

        // 查询流程状态
        IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
        List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);

        // 如果没有流程实例，说明所有业务ID都是草稿状态
        if (CollUtil.isEmpty(procList)) {
            return new ArrayList<>(busidList);
        }

        // 构建业务ID到状态的映射
        Map<String, String> procStatusMap = procList.stream()
                .collect(Collectors.toMap(
                        FlowInstance::getBusinessId,
                        FlowInstance::getStatus,
                        (oldValue, newValue) -> newValue
                ));

        // 筛选出未完成且未取消的业务ID
        return busidList.stream()
                .filter(busId -> {
                    String status = procStatusMap.get(busId);
                    return StringUtils.isEmpty(status) ||
                            (!ProcessConstants.Status.COMPLETED.getState().equals(status) &&
                                    !ProcessConstants.Status.CANCELED.getState().equals(status));
                })
                .toList();
    }

    /**
     * @MethodName: sendJobMatchSseMessage
     * @Description: 对账批次匹配完成发送消息通知前端
     * @Author: yangmingrui
     * @Date: 2025/10/27 14:14
     * @param: batchNo
     */
    public static void sendJobMatchSseMessage(String batchNo) {
        log.info("对账批次匹配完成发送消息通知前端  {}", batchNo);
        if (StringUtils.isNotEmpty(batchNo)) {
            List<String> list = BatchFormUtils.getInProcFlow(batchNo, null, AcrcConstant.BUSINESS_TYPE_MATCH);
            if (CollUtil.isNotEmpty(list)) {
                String uid = String.join("@", batchNo, "dataChange");
                BatchFormUtils.sseSendMsg(uid, true, null, false);
                log.info("对账批次匹配完成发送消息通知前端成功  {}", batchNo);
            }
        }
    }

    /**
     * @MethodName: getKkberByBatchNo
     * @Description: 从对账批次获取信贷范围
     * @Author: yangmingrui
     * @Date: 2026/1/15 15:00
     * @param: batchNo
     * @return: java.lang.String
     */
    public static String getKkberByBatchNo(String batchNo){
        if(StringUtils.isEmpty(batchNo)){
            return StringUtils.EMPTY;
        }
        IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
        List<AcrcFormSapData> sapList = sapDataService.queryFormSapDataFromMaster(batchNo, null);
        if(CollUtil.isNotEmpty(sapList)){
            return sapList.getFirst().getCreditArea();
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: isBillProcOnline
     * @Description: 票折是否上线
     * @Author: yangmingrui
     * @Date: 2026/1/26 10:55
     * @return: boolean
     */
    public static boolean isBillProcOnline(){
        RedisService redisService = SpringUtils.getBean(RedisService.class);
        String cfgDate = redisService.getCacheObject(
                CacheConstants.SYS_CONFIG_KEY + DiscountConstant.PROC_AR05_ONLINE_DATE);
        if(com.ruoyi.common.core.utils.StringUtils.isEmpty(cfgDate)){
            return false;
        }

        Date startDate = DateUtil.parse(cfgDate, AcrcConstant.DATE_FORMAT_PART2);
        Date curDate = DateUtils.getNowDate();
        return startDate.before(curDate);
    }

}
