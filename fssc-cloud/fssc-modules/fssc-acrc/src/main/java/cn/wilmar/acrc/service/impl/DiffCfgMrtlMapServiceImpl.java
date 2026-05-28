package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.dto.CfgMrtlMapTemplateDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.MrtlMapFilterVo;
import cn.wilmar.acrc.domain.vo.MrtlMapVo;
import cn.wilmar.acrc.mapper.DiffCfgMrtlMapMapper;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IDiffCfgMrtlMapService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description: 无法匹配流程-物料映射表【diff_cfg_mrtl_map】的数据库操作Service实现
 * @Author: xinpu
 * @Date: 2024-01-03 08:49:37
 * @Version: v1.0
 **/
@Service
public class DiffCfgMrtlMapServiceImpl extends ServiceImpl<DiffCfgMrtlMapMapper, DiffCfgMrtlMap>
        implements IDiffCfgMrtlMapService {
    
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public DiffCfgMrtlMapServiceImpl(IAcrcMdmService acrcMdmService) {
        this.acrcMdmService = acrcMdmService;
    }

    @Override
    @Slave
    public List<DiffCfgMrtlMap> handleMrtlMapData(List<MrtlMapVo> data) {
        /*
         * 逻辑：
         * 1、根据：销售组织、客户编码、事业部和物料编码清单判断是否有入库数据
         * 2、判断是否有入库记录
         * 2.1、无入库数据时，直接保存，结束。
         * 2.2、有入库记录，且只有一个分组时，在当前分组编码中增加其余物料
         * 2.3、有入库记录，且有多个分组时
         * 3、转换系统=都默认1
         */
        // 转换待存储数据
        List<DiffCfgMrtlMap> entryList = BeanUtil.copyToList(data, DiffCfgMrtlMap.class);
        // 分组号默认从1开始
        int groupId = 1;
        // 销售组织，事业部，客户编码取第一行数据的值
        MrtlMapVo firstData = data.getFirst();
        // 取待校验物料清单，并去重
        List<String> mrtlList = data.stream().map(MrtlMapVo::getMrtl).distinct().toList();
        List<DiffCfgMrtlMap> checkData = list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                .select(DiffCfgMrtlMap::getGroupId, DiffCfgMrtlMap::getMrtl)
                .eq(DiffCfgMrtlMap::getVkorg, firstData.getVkorg())
                .eq(DiffCfgMrtlMap::getBu, firstData.getBu())
                .eq(DiffCfgMrtlMap::getKunnr, firstData.getKunnr())
                .in(DiffCfgMrtlMap::getMrtl, mrtlList)
                .orderByAsc(DiffCfgMrtlMap::getGroupId)
        );
        if (checkData.isEmpty()) {
            // 查询分组号最大值
            List<DiffCfgMrtlMap> maxGroupIdList = list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                    .select(DiffCfgMrtlMap::getGroupId)
                    .eq(DiffCfgMrtlMap::getVkorg, firstData.getVkorg())
                    .eq(DiffCfgMrtlMap::getBu, firstData.getBu())
                    .eq(DiffCfgMrtlMap::getKunnr, firstData.getKunnr())
                    .orderByDesc(DiffCfgMrtlMap::getGroupId)
                    .last("LIMIT 1")
            );
            if (CollUtil.isNotEmpty(maxGroupIdList)) {
                groupId = maxGroupIdList.getFirst().getGroupId() + 1;
            }
        } else {
            // 都同步为最小分组号
            groupId = checkData.getFirst().getGroupId();
            // 已存在的物料清单
            List<String> hasMrtllist = checkData.stream()
                    .map(DiffCfgMrtlMap::getMrtl)
                    .distinct().toList();
            // 当前数据中移除已存在的物料数据
            List<DiffCfgMrtlMap> tempEntryList = entryList.stream()
                    .filter(o -> !hasMrtllist.contains(o.getMrtl()))
                    .toList();
            entryList.clear();
            entryList.addAll(tempEntryList);
            // 查询除所有分组号的数据
            List<Integer> groupIdList = checkData.stream()
                    .map(DiffCfgMrtlMap::getGroupId)
                    .distinct().toList();
            List<DiffCfgMrtlMap> hasAllData = list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                    .eq(DiffCfgMrtlMap::getVkorg, firstData.getVkorg())
                    .eq(DiffCfgMrtlMap::getBu, firstData.getBu())
                    .eq(DiffCfgMrtlMap::getKunnr, firstData.getKunnr())
                    .in(DiffCfgMrtlMap::getGroupId, groupIdList)
            );
            entryList.addAll(hasAllData);
        }
        // 赋值分组号
        final int fid = groupId;
        int itemNum = 1;
        for (DiffCfgMrtlMap item : entryList) {
            item.setGroupId(fid);
            item.setGroupItem(itemNum++);
        }
        return entryList;
    }

    @Override
    public Integer deleteMrtlMap(List<Integer> data) {
        return super.baseMapper.deleteBatchIds(data);
    }

    @Override
    @Slave
    public List<DiffCfgMrtlMap> searchMrtlMap(String vkorg, String bu, String kunnr) {
        return Optional
                .ofNullable(super.list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                        .eq(DiffCfgMrtlMap::getVkorg, vkorg)
                        .eq(DiffCfgMrtlMap::getBu, bu)
                        .eq(DiffCfgMrtlMap::getKunnr, kunnr)
                        .eq(DiffCfgMrtlMap::getStatusFlag, 0)
                        .orderByAsc(Arrays.asList(DiffCfgMrtlMap::getGroupId, DiffCfgMrtlMap::getGroupItem))))
                .orElse(new ArrayList<>());
    }

    @Override
    @Slave
    public Map<String, BigDecimal> searchMapByMrtl(MrtlMapFilterVo data) {
        return Optional
                .ofNullable(super.list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                        .eq(DiffCfgMrtlMap::getVkorg, data.getVkorg())
                        .eq(DiffCfgMrtlMap::getBu, data.getBu())
                        .eq(DiffCfgMrtlMap::getKunnr, data.getKunnr())
                        .eq(DiffCfgMrtlMap::getMrtl, data.getMrtl())
                        .orderByAsc(Arrays.asList(DiffCfgMrtlMap::getGroupId, DiffCfgMrtlMap::getGroupItem))))
                .map(list -> list.stream()
                        .collect(Collectors
                                .toMap(DiffCfgMrtlMap::getMrtl, DiffCfgMrtlMap::getCoefficient, (key1, key2) -> key2)))
                .orElse(new HashMap<>());
    }

    @Slave
    @Override
    public List<DiffCfgMrtlMap> getMrtlMapList(MrtlMapFilterVo data) {
        List<DiffCfgMrtlMap> list = new  ArrayList<>();
        String vkorg = data.getVkorg();
        String bu = data.getBu();
        String kunnr = data.getKunnr();
        String mrtl = data.getMrtl();
        Integer status = data.getStatus();

        Date dateFrom = null, dateTo = null;
        List<String> createTimeList = data.getCreateTime();
        if (CollUtil.isNotEmpty(createTimeList)) {
            dateFrom = DateUtil.parseDate(createTimeList.getFirst());
            // 解析后加1天（23:59:59时刻）
            dateTo = DateUtil.offsetDay(DateUtil.parseDate(createTimeList.getLast()), 1);
        }
        list =  super.list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                .eq(StringUtils.isNotEmpty(vkorg), DiffCfgMrtlMap::getVkorg, data.getVkorg())
                .eq(StringUtils.isNotEmpty(bu), DiffCfgMrtlMap::getBu, data.getBu())
                .eq(StringUtils.isNotEmpty(kunnr), DiffCfgMrtlMap::getKunnr, data.getKunnr())
                .eq(StringUtils.isNotEmpty(mrtl), DiffCfgMrtlMap::getMrtl, data.getMrtl())
                .eq(ObjectUtils.isNotNull(status), DiffCfgMrtlMap::getStatusFlag, status)
                .gt(null != dateFrom, DiffCfgMrtlMap::getCreateTime, dateFrom)
                .lt(null != dateTo, DiffCfgMrtlMap::getCreateTime, dateTo)
                .orderByAsc(DiffCfgMrtlMap::getVkorg)
                .orderByAsc(DiffCfgMrtlMap::getKunnr)
                .orderByAsc(DiffCfgMrtlMap::getBu)
                // 自定义create_time排序（降序+NULL最后）
                .orderByDesc(DiffCfgMrtlMap::getCreateTime)
        );

        //处理描述字段
        return dealItemDescription(list);
    }

    @Slave
    @Override
    public List<DiffCfgMrtlMap> getListAll() {
        return dealItemDescription(super.list());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchUpdateStatus(List<Integer> ids, Integer status) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        // 每批处理1000条
        int batchSize = 1000;
        for (int i = 0; i < ids.size(); i += batchSize) {
            // 截取当前批次
            List<Integer> batchIds = ids.subList(i, Math.min(i + batchSize, ids.size()));

            // 构建更新条件
            LambdaUpdateWrapper<DiffCfgMrtlMap> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper
                    .set(DiffCfgMrtlMap::getStatusFlag, status)
                    .in(DiffCfgMrtlMap::getId, batchIds);

            // 执行批量更新
            this.update(updateWrapper);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ReturnMsg checkAndUpload(List<CfgMrtlMapTemplateDTO> dataList) {
        ReturnMsg returnMsg = new ReturnMsg();
        returnMsg.setEmType(StacConstant.COMM_RESULT_S);
        returnMsg.setEmMessage("上传数据成功！");
        if (CollUtil.isEmpty(dataList)) {
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage("上传数据为空，请检查！");
            return returnMsg;
        }

        // 检查数据
        String checkStr = checkImportData(dataList);
        if(StringUtils.isNotEmpty(checkStr)){
            returnMsg.setEmType(StacConstant.COMM_RESULT_E);
            returnMsg.setEmMessage(checkStr);
            return returnMsg;
        }

        //将按dataList销售组织+客户+事业部分组
        Map<String, List<CfgMrtlMapTemplateDTO>> map = dataList.stream().collect(Collectors.groupingBy(
                item -> String.join("_", item.getVkorg(), item.getBu(), item.getKunnr())));
        for (Map.Entry<String, List<CfgMrtlMapTemplateDTO>> entry : map.entrySet()) {
            List<CfgMrtlMapTemplateDTO> list = entry.getValue();
            if (CollUtil.isNotEmpty(list)) {
                String vkorg = list.getFirst().getVkorg();
                String kunnr = list.getFirst().getKunnr();
                String bu = list.getFirst().getBu();
                //按销售组织+客户+事业先删除数据，然后更新
                LambdaUpdateWrapper<DiffCfgMrtlMap> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper
                        .eq(StringUtils.isNotEmpty(vkorg), DiffCfgMrtlMap::getVkorg, vkorg)
                        .eq(StringUtils.isNotEmpty(kunnr), DiffCfgMrtlMap::getKunnr, kunnr)
                        .eq(StringUtils.isNotEmpty(bu), DiffCfgMrtlMap::getBu, bu);
                this.remove(updateWrapper);
                List<DiffCfgMrtlMap> saveList = new ArrayList<>();
                list.forEach(item -> {
                    DiffCfgMrtlMap bean = new DiffCfgMrtlMap();
                    BeanUtil.copyProperties(item, bean, true);
                    String cust = bean.getKunnr();
                    cust = StringUtils.isNotEmpty(cust) ? StringUtils.padl(cust, 10, '0') : cust;
                    bean.setKunnr(cust);
                    bean.setStatusFlag(0);
                    saveList.add(bean);
                });
                dealItemDescription(saveList);
                this.saveBatch(saveList);
            }
        }
        return returnMsg;
    }

    /**
     * @MethodName: dealItemDescription
     * @Description: 处理描述字段
     * @Author: yangmingrui
     * @Date: 2025/6/29 18:37
     * @param: list
     */
    private List<DiffCfgMrtlMap> dealItemDescription(List<DiffCfgMrtlMap> list) {
        if(CollUtil.isNotEmpty(list)){
            //物料清单
            List<String> mrtlList = list.stream().map(DiffCfgMrtlMap::getMrtl).filter(
                    StringUtils::isNotEmpty).distinct().toList();
            Map<String, MdmSapMaterialHead> mrtlHeadMap = BatchFormUtils.getMatHeadMap(mrtlList);
            //销售组织
            Map<String, String> vkorgMap = acrcMdmService.queryVkorgMap();
            //事业部
            Map<String, String> buMap = acrcMdmService.queryBuMap();
            //物料中类
            Map<String, String> midClssMap = BatchFormUtils.getMrtlMidClss();
            for(DiffCfgMrtlMap item : list){
                String mrtl = item.getMrtl();
                String vkorg = item.getVkorg();
                String kunnr = item.getKunnr();
                String bu = item.getBu();
                String midClss = item.getMidClss();
                String brand = item.getBrand();
                Integer status = NumberUtil.nullToZero(item.getStatusFlag());
                item.setVtext(StringUtils.isEmpty(item.getVtext()) ? vkorgMap.get(vkorg) : item.getVtext());
                item.setKtext(null);
                item.setBuTxt(StringUtils.isEmpty(item.getBuTxt()) ? buMap.get(bu) : item.getBuTxt());
                item.setMidClssTxt(StringUtils.isEmpty(item.getMidClssTxt()) ? midClssMap.get(midClss) : item.getMidClssTxt());
                item.setBrandTxt(brand);
                item.setStatusFlagTxt(0 == status ? "生效" : "删除");
                if(mrtlHeadMap.containsKey(mrtl) && StringUtils.isEmpty(item.getXxtxt2())){
                    MdmSapMaterialHead matHead = mrtlHeadMap.get(mrtl);
                    if(null != matHead){
                        item.setXxtxt2(matHead.getXxtxt2());
                    }
                }
            }
        }
        return list;
    }

    /**
     * @MethodName: checkImportData
     * @Description: 校验上传数据
     * @Author: yangmingrui
     * @Date: 2025/6/30 16:12
     * @param: dataList
     * @return: java.lang.String
     */
    private String checkImportData(List<CfgMrtlMapTemplateDTO> dataList){
        /*
         * 1、销售组织、事业部、客户、分组号、物料必输；
         * 2、同一分组号，品牌和中类必须一致；
         * 3、如果品牌，中类，小小类为空，需要根据物料号查询，查询后在进行2的校验；
         */
        String msgFormat = "第{0}行{1}";
        String nullFormat = "{0}字段不能为空";
        String notInFormat = "物料{0}在主数据中不存在";
        String unMtchFormat = "分组号{0}同一分组内品牌&物料中类不一致";


        List<String> nullFieldList = new ArrayList<>();
        List<String> errorList = new ArrayList<>();
        List<String> rowMsgList = new ArrayList<>();
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        Map<String, Boolean> validMap = new HashMap<>();
        Map<String, String> brandMidMap = new HashMap<>();
        List<String> wlhList = dataList.stream().map(CfgMrtlMapTemplateDTO::getMrtl).filter(StringUtils::isNotEmpty).distinct().toList();
        Map<String, MdmSapMaterialHead> mrtlMap = new HashMap<>();
        if(CollUtil.isNotEmpty(wlhList)){
            mrtlMap = BatchFormUtils.getMatHeadMap(wlhList);
        }
        for(int i = 0; i < dataList.size(); i++){
            CfgMrtlMapTemplateDTO item = dataList.get(i);
            int currRowNum = i+2;
            nullFieldList.clear();
            rowMsgList.clear();
            checkRequestFieldMap.clear();
            String vkorg = item.getVkorg();
            String kunnr = item.getKunnr();
            String bu = item.getBu();
            String groupId = null == item.getGroupId() ? StringUtils.EMPTY : item.getGroupId().toString();
            String groupItem = null == item.getGroupItem() ? StringUtils.EMPTY : item.getGroupItem().toString();
            String mrtl = item.getMrtl();

            //必输性校验
            checkRequestFieldMap.put("销售组织", vkorg);
            checkRequestFieldMap.put("客户", kunnr);
            checkRequestFieldMap.put("事业部", bu);
            checkRequestFieldMap.put("分组号", groupId);
            checkRequestFieldMap.put("序号", groupItem);
            checkRequestFieldMap.put("物料号", mrtl);
            checkImportRequiredField(checkRequestFieldMap, nullFieldList);
            if (CollUtil.isNotEmpty(nullFieldList)) {
                rowMsgList.add(MessageFormat.format(nullFormat, String.join(AcrcRuleConstant.CAESURA_CN, nullFieldList)));
            }

            //物料信息校验
            String brand = item.getBrand();
            String midClss = item.getMidClss();
            String xxlei2 = item.getXxlei2();
            //如果字段不全则先从物料主数据查询
            if(StringUtils.isEmpty(brand) || StringUtils.isEmpty(midClss) || StringUtils.isEmpty(xxlei2)){
                if (mrtlMap.containsKey(mrtl)) {
                    MdmSapMaterialHead matHead = mrtlMap.get(mrtl);
                    if(null != matHead){
                        if(StringUtils.isEmpty(brand)){
                            item.setBrand(matHead.getPinpa());
                        }
                        if(StringUtils.isEmpty(midClss)){
                            item.setMidClss(matHead.getXilei());
                        }
                        if(StringUtils.isEmpty(xxlei2)){
                            item.setXxlei2(matHead.getXxlei2());
                        }
                    }else{
                        rowMsgList.add(MessageFormat.format(notInFormat, mrtl));
                    }
                }else{
                    rowMsgList.add(MessageFormat.format(notInFormat, mrtl));
                }
            }

//            //同一分组品牌&中类一致校验
//            brand = item.getBrand();
//            midClss = item.getMidClss();
//            //按相同销售组织+客户+事业部+分组号校验
//            String key = String.join(AcrcRuleConstant.SPLIT_DELIMITER, vkorg, kunnr, bu, groupId);
//            String brandMid = String.join(AcrcRuleConstant.SPLIT_DELIMITER, brand, midClss);
//            if(brandMidMap.containsKey(key)){
//                //为true的情况下才校验，避免重复校验
//                if (validMap.get(key)) {
//                    String lastBrandMid = brandMidMap.get(key);
//                    if(!StringUtils.equals(lastBrandMid, brandMid)){
//                        rowMsgList.add(MessageFormat.format(unMtchFormat, groupId));
//                        //防止多次校验，消息重出
//                        validMap.put(key, false);
//                    }
//                }
//            }else{
//                brandMidMap.put(key, brandMid);
//                validMap.put(key, true);
//            }

            if (CollUtil.isNotEmpty(rowMsgList)) {
                errorList.add(MessageFormat.format(msgFormat, currRowNum, String.join(AcrcRuleConstant.DELIMITER_CN, rowMsgList)));
            }
        }
        if(CollUtil.isNotEmpty(errorList)){
            return String.join(AcrcRuleConstant.SEMICOLON_CN, errorList);
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: checkImportRequiredField
     * @Description: 校验必输字段
     * @Author: yangmingrui
     * @Date: 2025/6/30 17:15
     * @param: checkRequestFieldMap
     * @param: nullFieldList
     */
    private static void checkImportRequiredField(Map<String, String> checkRequestFieldMap, List<String> nullFieldList) {
        checkRequestFieldMap.forEach((key, value) -> {
            if (StringUtils.isEmpty(value)) {
                nullFieldList.add(key);
            }
        });
    }

}




