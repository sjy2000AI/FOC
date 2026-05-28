package cn.wilmar.work.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawpendingInfoMapper;
import cn.wilmar.work.domain.FlawpendingInfo;
import cn.wilmar.work.service.IFlawpendingInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 瑕疵分析信息Service业务层处理
 * 
 * @author lujunda
 * @date 2025-05-21
 */
@Service
public class FlawpendingInfoServiceImpl extends ServiceImpl<FlawpendingInfoMapper, FlawpendingInfo> implements IFlawpendingInfoService
{
    @Autowired
    private FlawpendingInfoMapper flawpendingInfoMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawpendingInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 瑕疵分析信息主键
     * @return 瑕疵分析信息
     */
    @Slave
    @Override
    public FlawpendingInfo selectFlawpendingInfoById(String id) {
        LambdaQueryWrapper<FlawpendingInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawpendingInfo::getId, id)
            .orderByDesc(FlawpendingInfo::getCreateTime)
            .last("limit 1");
        return flawpendingInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 瑕疵分析信息
     */
    @Slave
    @Override
    public List<FlawpendingInfo> selectFlawpendingInfoList(FlawpendingInfo flawpendingInfo) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawpendingInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawpendingInfo.getXxx()), FlawpendingInfo::getXxx, flawpendingInfo.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawpendingInfoMapper.selectFlawpendingInfoList(flawpendingInfo);
    }

    /**
     * 新增
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    @Override
    public boolean insertFlawpendingInfo(FlawpendingInfo flawpendingInfo) {
        flawpendingInfo.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingInfo);
    }

    /**
     * 修改
     * 
     * @param flawpendingInfo 瑕疵分析信息
     * @return 结果
     */
    @Override
    public boolean updateFlawpendingInfo(FlawpendingInfo flawpendingInfo)
    {
        flawpendingInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawpendingInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵分析信息主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵分析信息主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawpendingInfoById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    @Override
    public String importFlawpendingInfo(java.util.List<FlawpendingInfo> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public List<Map<String, Object>> getHighFrequencyFlawsTop10(String startDate, String endDate) {
        return flawpendingInfoMapper.getHighFrequencyFlawsTop10(startDate,endDate);
    }

    @Override
    public long getTotalFlawsCount(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(23, 59, 59);

        LambdaQueryWrapper<FlawpendingInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(FlawpendingInfo::getApproveTime, startDateTime, endDateTime);
        return this.count(wrapper);
    }

    @Override
    public List<FlawpendingInfo> getFlawpendingInfoByProcessNumber(String processNumber) {
        return flawpendingInfoMapper.selectList(
                new LambdaQueryWrapper<FlawpendingInfo>()
                        .eq(FlawpendingInfo::getProcessNumber, processNumber)
        );
    }

    @Override
    public String getFirstDocumentTypeByProcessNumber(String processNumber) {
        if (StringUtils.isBlank(processNumber)) return null;

        FlawpendingInfo first = this.lambdaQuery()
                .eq(FlawpendingInfo::getProcessNumber, processNumber)
                .orderByAsc(FlawpendingInfo::getCreateTime)
                .orderByAsc(FlawpendingInfo::getId)
                .last("limit 1")
                .one();
        return first == null ? null : first.getDocumentType();
    }

    @Override
    public List<String> selectCheckPointsByProcessNumber(String processNumber) {
        return flawpendingInfoMapper.selectCheckPointsByProcessNumber(processNumber);
    }

    @Override
    public List<Map<String, Object>> getMyHighFrequencyFlaws(String ownerId, String startDate, String endDate) {
        return flawpendingInfoMapper.getMyHighFrequencyFlaws(ownerId, startDate,endDate);
    }

    @Override
    public Map<String, Object> buildMyChart2(List<Map<String, Object>> data,String ownerId, String startDate, String endDate) {
        Map<String, Object> chart = new HashMap<>();
        chart.put("title", "我的高频瑕疵（TOP5）");

        // 提取 loopIssueMajorType 作为 x 轴
        List<String> xAxisData = data.stream()
                .map(map -> map.get("loopIssueMajorType"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .collect(Collectors.toList());

        // 构建细分的 series 数据
        Map<String, List<Map<String, Object>>> seriesMap = new LinkedHashMap<>();
        for (String majorType : xAxisData) {
            // 先按 documentType 分组
            Map<String, List<Map<String, Object>>> groupedByDocType = data.stream()
                    .filter(map -> Objects.equals(map.get("loopIssueMajorType"), majorType))
                    .filter(map -> map.get("documentType") != null)
                    .collect(Collectors.groupingBy(map -> map.get("documentType").toString()));

            // 处理每个 documentType
            List<Map<String, Object>> seriesItem = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : groupedByDocType.entrySet()) {
                String documentType = entry.getKey();
                List<Map<String, Object>> items = entry.getValue();

                Map<String, Object> detail = new HashMap<>();
                detail.put("documentType", documentType);

                // 计算该 documentType 的总数
                int total = items.stream()
                        .mapToInt(map -> ((Number) map.get("count")).intValue())
                        .sum();
                detail.put("total", total);

                // 细分 businessType
                Map<String, Integer> businessTypeDetail = new HashMap<>();
                for (Map<String, Object> item : items) {
                    String businessType = (String) item.get("businessType");
                    if (businessType != null) {
                        int count = ((Number) item.get("count")).intValue();
                        businessTypeDetail.merge(businessType, count, Integer::sum);
                    }
                }
                detail.put("businessTypes", businessTypeDetail);
                seriesItem.add(detail);
            }
            seriesMap.put(majorType, seriesItem);
        }

        // 获取上期数据并计算环比增长率
        String prevStartDate = calculatePrevStartDate(startDate, endDate);
        String prevEndDate = calculatePrevEndDate(startDate);

        List<Map<String, Object>> previousData = getMyHighFrequencyFlaws(ownerId, prevStartDate, prevEndDate);

        Map<String, Double> growthRateData = new LinkedHashMap<>();
        for (String type : xAxisData) {
            long currentCount = data.stream()
                    .filter(map -> map.get("loopIssueMajorType").equals(type))
                    .mapToLong(map -> ((Number) map.get("count")).longValue())
                    .sum();

            long previousCount = previousData.stream()
                    .filter(map -> map.get("loopIssueMajorType").equals(type))
                    .mapToLong(map -> ((Number) map.get("count")).longValue())
                    .sum();

            double growthRate = previousCount == 0 ? 0 : ((double) (currentCount - previousCount) / previousCount) * 100;
            growthRateData.put(type, growthRate);
        }

        // 计算 TOP5 总数 和 占比
        long topTotal = data.stream()
                .mapToLong(map -> ((Number) map.get("count")).longValue())
                .sum();

        // 查询当前周期内所有瑕疵总数
        long totalFlaws = getTotalFlawsCount(startDate, endDate);

        double percentage = totalFlaws == 0 ? 0.0 : ((double) topTotal / totalFlaws) * 100;

        // 时间区间描述
        String currentPeriod = getPeriodLabel(startDate, endDate);

        // 添加描述信息到 chart
        Map<String, Object> description = new HashMap<>();
        description.put("currentPeriod", currentPeriod); // 时间区间
        description.put("topTotal", topTotal);           // TOP5总数
        description.put("totalFlaws", totalFlaws);       // 总瑕疵数
        description.put("percentage", Math.round(percentage * 100.0) / 100.0); // 百分比保留两位小数

        chart.put("xAxisData", xAxisData);
        chart.put("seriesData", seriesMap);
        chart.put("growthRateData", growthRateData);
        chart.put("description", description);

        return chart;
    }

    @Override
    public List<FlawpendingInfo> selectFlawpendingInfo(String loopIssueMajorType, List<String> chart2BusinessTypes, String documentType) {
        return flawpendingInfoMapper.selectFlawpendingInfoByConditions(loopIssueMajorType, chart2BusinessTypes, documentType );
    }

    /**
     * 计算前一周期的开始日期
     *
     * @param startDate 当前周期开始日期
     * @param endDate   当前周期结束日期
     * @return 前一周期的开始日期字符串
     */
    private String calculatePrevStartDate(String startDate, String endDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        long daysBetween = ChronoUnit.DAYS.between(start, end);

        LocalDate prevStart = start.minusDays(daysBetween + 1);
        return prevStart.toString();
    }

    /**
     * 计算前一周期的结束日期
     *
     * @param startDate 当前周期开始日期
     * @return 前一周期的结束日期字符串
     */
    private String calculatePrevEndDate(String startDate) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate prevEnd = start.minusDays(1);
        return prevEnd.toString();
    }

    /**
     * 获取时间区间的文本描述
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 时间区间的描述文本
     */
    private String getPeriodLabel(String startDate, String endDate) {
        return startDate + " 至 " + endDate;
    }


}
