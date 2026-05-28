package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.RuleFieldConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.domain.MdmRuleCamInfo;
import cn.wilmar.acrc.domain.dto.RuleCaExcelDTO;
import cn.wilmar.acrc.domain.rfc.ItQzfs;
import cn.wilmar.acrc.mapper.AcrcFormRuleCaMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleCaService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.IMdmRuleCamInfoService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.BeanUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author guofeng5
 * @description 针对表【(智能对账客户清账方式)】的数据库操作Service实现
 * @createDate 2023-12-26 08:40:03
 */
@Slf4j
@Service
public class AcrcFormRuleCaServiceImpl extends ServiceImpl<AcrcFormRuleCaMapper, AcrcFormRuleCa>
        implements IAcrcFormRuleCaService {
    private final AcrcFormRuleCaMapper ruleCaMapper;
    private final IAcrcMdmService acrcMdmService;
    private final IMdmRuleCamInfoService ruleCamInfoService;
    @Autowired
    public AcrcFormRuleCaServiceImpl(AcrcFormRuleCaMapper ruleCaMapper,
                                     IAcrcMdmService acrcMdmService,
                                     IMdmRuleCamInfoService ruleCamInfoService){
        this.ruleCaMapper = ruleCaMapper;
        this.acrcMdmService = acrcMdmService;
        this.ruleCamInfoService = ruleCamInfoService;
    }

    @Slave
    @Override
    public List<AcrcFormRuleCa> queryRuleCaByBusId(String businessId) {

        List<AcrcFormRuleCa> ruleCaList = new ArrayList<>();
        if (StringUtils.isEmpty(businessId)) {
            return ruleCaList;
        }
        ruleCaList = ruleCaMapper.selectList(
                new LambdaQueryWrapper<AcrcFormRuleCa>()
                        .eq(AcrcFormRuleCa::getBusinessId, businessId)
        );
        // 补充描述：账期控制类型描述
        Map<String, String> avCreditMap = acrcMdmService.loadDictDataMap(DictConstant.AR01_KUNNR_ATTR);
        ruleCaList.forEach(item -> item.setAvCreditTxt(avCreditMap.get(item.getAvCredit())));
        return ruleCaList;
    }

    @Override
    public List<AcrcFormRuleCa> generateRuleCa(List<RuleCaExcelDTO> dtoList) {
        List<AcrcFormRuleCa> list = new ArrayList<>();
        if (CollUtil.isEmpty(dtoList) && ObjectUtil.isEmpty(dtoList.getFirst())) {
            return list;
        }
        List<MdmRuleCamInfo> camInfoList = ruleCamInfoService.list();
        dtoList.forEach(item -> {
            AcrcFormRuleCa bean = new AcrcFormRuleCa();
            bean.setInforSources(AcrcRuleUtil.queryStrKey(item.getInforSources()));
            bean.setCam(AcrcRuleUtil.queryStrKey(item.getCam()));
            bean.setKkber(AcrcRuleUtil.queryStrKey(item.getKkber()));
            bean.setAvCredit(item.getAvCredit());
            //回款明细信息来源获取是否触发清账流程属性
            MdmRuleCamInfo camInfo = queryCamInfo(camInfoList, item.getInforSources(), item.getAvCredit(), item.getCam());
            if(ObjectUtil.isNotEmpty(camInfo)){
                bean.setTriggerProcess(camInfo.getTriggerProcess());
                bean.setKunnrAttr(camInfo.getKunnrAttr());
            }
            bean.setStacWaitTime(item.getStacWaitTime());
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<String> checkCam(List<AcrcFormRuleCa> ruleCaList) {
        List<String> errorMsg = new ArrayList<>();
        if(CollUtil.isEmpty(ruleCaList)){
            errorMsg.add("清账信息不能为空");
            return errorMsg;
        }
        List<MdmRuleCamInfo> camInfoList = ruleCamInfoService.list();
        //不在配置数据中
        String notInCfgData = MessageUtil.getMessage(AcrcRuleConstant.NOT_IN_CFG_DATA);

        ruleCaList.forEach(item->{
            //回款明细信息来源
            AcrcRuleUtil.vaildOption(item.getInforSources(), acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES), MessageUtil.getMessage(RuleFieldConstant.INFOR_SOURCES), errorMsg, notInCfgData);
            //清账方式
            AcrcRuleUtil.vaildOption(item.getCam(), acrcMdmService.loadDictDataMap(DictConstant.CAM), MessageUtil.getMessage(RuleFieldConstant.CAM), errorMsg, notInCfgData);

            boolean validKunnrAttr = camInfoList.stream().anyMatch(camInfo -> item.getInforSources().equals(camInfo.getInforSources())
                    && item.getCam().equals(camInfo.getCam())
                    && item.getAvCredit().equals(camInfo.getAvCredit()));
            if(!validKunnrAttr){
                errorMsg.add(MessageUtil.getMessage(StacConstant.VALID_CA_ATTR));
            }

        });
        return errorMsg;
    }

    @Override
    public List<RuleCaExcelDTO> exportConvertRuleCa(AcrcRuleForm ruleForm){
        List<RuleCaExcelDTO> list = new ArrayList<>();
        //销售组织
        String salesOrg = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getSalesOrg(), ruleForm.getSalesOrgTxt());
        //事业部
        String bu = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getBu(), ruleForm.getBuTxt());
        //客户
        String customer = AcrcRuleUtil.queryExportFieldDesc(ruleForm.getCustomer(), ruleForm.getCustomerTxt());

        List<AcrcFormRuleCa> ruleCaList = ruleForm.getRuleCaList();
        Map<String, String> inforSourcesMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        Map<String, String> triggerProcessMap = acrcMdmService.loadDictDataMap(DictConstant.TRIGG_ERPROCESS);
        Map<String, String> caMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);

        // 补充字段
        ruleCaList.forEach(item->{
            RuleCaExcelDTO dto = new RuleCaExcelDTO();
            BeanUtils.copyBeanProp(dto, item);
            dto.setSalesOrg(salesOrg);
            dto.setBu(bu);
            dto.setCustomer(customer);
            dto.setAvCredit(AcrcRuleUtil.queryExportFieldDesc(item.getAvCredit(), item.getAvCreditTxt()));
            dto.setInforSources(AcrcRuleUtil.queryExportFieldDesc(item.getInforSources(), inforSourcesMap.get(item.getInforSources())));
            dto.setTriggerProcess(AcrcRuleUtil.queryExportFieldDesc(item.getTriggerProcess(), triggerProcessMap.get(item.getTriggerProcess())));
            dto.setCam(AcrcRuleUtil.queryExportFieldDesc(item.getCam(), caMap.get(item.getCam())));
            list.add(dto);
        });
        return list;
    }

    @Override
    public List<AcrcFormRuleModifyLog> comparisonRuleCa(String businessId, String applicant, List<AcrcFormRuleCa> oldList, List<AcrcFormRuleCa> modifyList){
        List<AcrcFormRuleModifyLog> list = new ArrayList<>();
        StringBuilder oldKkberBuilder = new StringBuilder();
        StringBuilder modifyKkberBuilder = new StringBuilder();
        StringBuilder oldCaBuilder = new StringBuilder();
        StringBuilder modifyCaBuilder = new StringBuilder();
        StringBuilder oldInfoBuilder = new StringBuilder();
        StringBuilder modifyInfoBuilder = new StringBuilder();

        if(CollUtil.isNotEmpty(oldList)){
            oldList.forEach(item->{
                oldKkberBuilder.append(item.getKkber()).append(",");
                oldCaBuilder.append(item.getCam()).append(",");
                oldInfoBuilder.append(item.getInforSources()).append(",");
            });
        }
        if(CollUtil.isNotEmpty(modifyList)){
            modifyList.forEach(item->{
                modifyKkberBuilder.append(item.getKkber()).append(",");
                modifyCaBuilder.append(item.getCam()).append(",");
                modifyInfoBuilder.append(item.getInforSources()).append(",");
            });
        }
        String oldKkber = oldKkberBuilder.toString();
        String oldCa = oldCaBuilder.toString();
        String oldInfo = oldInfoBuilder.toString();

        String mdyKkber = modifyKkberBuilder.toString();
        String mdyCa = modifyCaBuilder.toString();
        String mdyInfo = modifyInfoBuilder.toString();
        if(!oldKkber.equals(mdyKkber)){
            acrcMdmService.loadDictDataMap(DictConstant.ACRC_YES_NO);
            AcrcFormRuleModifyLog kkberLog = new AcrcFormRuleModifyLog();
            kkberLog.setBusinessId(businessId);
            kkberLog.setOldValue(oldKkberBuilder.toString());
            kkberLog.setModifyValue(modifyKkberBuilder.toString());
            kkberLog.setFieldDesc(RuleFieldConstant.KKBER_DESC);
            kkberLog.setFieldName(RuleFieldConstant.KKBER);
            kkberLog.setCreateBy(applicant);
            kkberLog.setUpdateBy(applicant);
            list.add(kkberLog);
        }
        if(!oldCa.equals(mdyCa)){
            //清账方式
            Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
            AcrcFormRuleModifyLog caLog = new AcrcFormRuleModifyLog();
            caLog.setBusinessId(businessId);
            caLog.setOldValue(AcrcRuleUtil.getMultipleItemDesc(oldCa, camMap));
            caLog.setModifyValue(AcrcRuleUtil.getMultipleItemDesc(mdyCa, camMap));
            caLog.setFieldDesc(RuleFieldConstant.CAM_DESC);
            caLog.setFieldName(RuleFieldConstant.CAM);
            caLog.setCreateBy(applicant);
            caLog.setUpdateBy(applicant);
            list.add(caLog);
        }
        if(!oldInfo.equals(mdyInfo)){
            //回款明细信息来源
            Map<String, String> inforSourcesMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
            AcrcFormRuleModifyLog infoLog = new AcrcFormRuleModifyLog();
            infoLog.setBusinessId(businessId);
            infoLog.setOldValue(AcrcRuleUtil.getMultipleItemDesc(oldInfo, inforSourcesMap));
            infoLog.setModifyValue(AcrcRuleUtil.getMultipleItemDesc(mdyInfo, inforSourcesMap));
            infoLog.setFieldDesc(RuleFieldConstant.INFOR_SOURCES_DESC);
            infoLog.setFieldName(RuleFieldConstant.INFOR_SOURCES);
            infoLog.setCreateBy(applicant);
            infoLog.setUpdateBy(applicant);
            list.add(infoLog);
        }
        return list;
    }

    @Slave
    @Override
    public List<ItQzfs> querySynRuleCam(List<AcrcFormRuleBasis> ruleBasisList) {
        //获取所有业务单号
        List<String> busIdList = ruleBasisList.stream().map(AcrcFormRuleBasis::getBusinessId).toList();
        //将list转换成业务单号为键,业务数据为value的Map
        Map<String, AcrcFormRuleBasis> ruleBasisMap = ruleBasisList.stream().collect(
                Collectors.toMap(AcrcFormRuleBasis::getBusinessId,
                        ruleBasis -> ruleBasis, (key1, key2)->key1));
        //拆分查询条件,每个in最多1000个业务单号
        List<List<String>> lists = ListUtil.partition(busIdList, 1000);
        LambdaQueryWrapper<AcrcFormRuleCa> queryWrapper = new LambdaQueryWrapper<>();
        for(List<String> busIds: lists){
            queryWrapper.or().in(AcrcFormRuleCa::getBusinessId, busIds);
        }
        //按业务单号获取清账数据信息
        List<AcrcFormRuleCa> list = ruleCaMapper.selectList(queryWrapper);
        //封装需要推送SAP的清账规则信息
        List<ItQzfs> result = new ArrayList<>();
        List<MdmRuleCamInfo> camInfoList = ruleCamInfoService.list();
        list.forEach(item->{
            String businessId = item.getBusinessId();
            if(ruleBasisMap.containsKey(businessId)){
                AcrcFormRuleBasis ruleBasis = ruleBasisMap.get(businessId);
                MdmRuleCamInfo camInfo = queryCamInfo(camInfoList, item.getInforSources(), item.getAvCredit(), item.getCam());
                if(ObjectUtil.isNotEmpty(camInfo)){
                    item.setTriggerProcess(camInfo.getTriggerProcess());
                    item.setKunnrAttr(camInfo.getKunnrAttr());
                }
                result.add(convertItQzfs(item, ruleBasis.getBukrs(), ruleBasis.getSalesOrg(), ruleBasis.getCustomer(), ruleBasis.getRuleStatus()));
            }
        });
        return result;
    }

    public ItQzfs convertItQzfs(AcrcFormRuleCa item, String bukrs, String salesOrg, String kunnr, String ruleStatus){
        ItQzfs bean = new ItQzfs();
        bean.setBusinessId(item.getBusinessId());
        bean.setVkorg(salesOrg);//销售组织
        bean.setKunnr(kunnr);//客户代码
        bean.setBukrs(bukrs);//公司代码
        bean.setKkber(item.getKkber());//信用控制范围
        Date updateTime = ObjectUtil.isNotEmpty(item.getUpdateTime()) ? item.getUpdateTime() : item.getCreateTime();
        if(ObjectUtil.isNotEmpty(updateTime)){
            //最后记录修改日期
            bean.setMdate(DateUtils.parseDateToStr("yyyyMMdd", updateTime));
        }
        //对象修改人姓名
        bean.setMname(StringUtils.substring(item.getCreateBy(), 0, 10));
        bean.setZqzfs(item.getCam());//清账方式
        bean.setCcp3Live(AcrcRuleConstant.CCP3_LIVE);
        if(AcrcRuleConstant.RULE_STATUS_D.equals(ruleStatus) || AcrcRuleConstant.RULE_STATUS_MD.equals(ruleStatus)){
            //单据作废的情况下，需要将CCP3.0上线标记清空
            bean.setCcp3Live("");
        }
        if(AcrcRuleConstant.TRIGGER_PROCESS_TASK.equals(item.getTriggerProcess())){
            bean.setTriggerProcess(AcrcRuleConstant.SAP_TRIGGER_PROCESS);
        }
        bean.setOldcatta(item.getKunnrAttr());
        return bean;
    }

    public MdmRuleCamInfo queryCamInfo(List<MdmRuleCamInfo> camInfoList, String inforSources, String avCredit, String cam){
        if(StringUtils.isEmpty(inforSources) || StringUtils.isEmpty(avCredit) || StringUtils.isEmpty(cam)){
            return null;
        }
        List<MdmRuleCamInfo> camInfos = camInfoList.stream().filter(camInfo ->
                inforSources.equals(camInfo.getInforSources()) &&
                        avCredit.equals(camInfo.getAvCredit()) &&
                        cam.equals(camInfo.getCam())).toList();
        if(CollUtil.isNotEmpty(camInfos) && ObjectUtil.isNotEmpty(camInfos.getFirst())){
            return camInfos.getFirst();
        }
        return null;
    }

    /**
     * 从缓存获取数据
     * @return:
     */
    @Override
    public Map<String, String> queryAutoCamMap() {
        return acrcMdmService.loadDictDataMap(DictConstant.AUTO_CAM);
    }

    /**
     * 从缓存获取数据
     * @return:
     */
    @Override
    public Map<String, String> queryHandleCamMap() {
        return acrcMdmService.loadDictDataMap(DictConstant.HANDLE_CAM);
    }

}