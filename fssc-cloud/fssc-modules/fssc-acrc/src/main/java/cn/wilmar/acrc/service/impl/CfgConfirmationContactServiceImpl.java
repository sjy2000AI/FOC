package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.CfgConfirmationContact;
import cn.wilmar.acrc.domain.dto.ConfirmationContactTemplate;
import cn.wilmar.acrc.mapper.CfgConfirmationContactMapper;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICfgConfirmationContactService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【cfg_confirmation_contact(询证对接人配置表)】的数据库操作Service实现
* @createDate 2025-04-21 14:28:19
*/
@Service
public class CfgConfirmationContactServiceImpl extends ServiceImpl<CfgConfirmationContactMapper, CfgConfirmationContact>
    implements ICfgConfirmationContactService {

    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public CfgConfirmationContactServiceImpl(IAcrcMdmService acrcMdmService) {
        this.acrcMdmService = acrcMdmService;
    }

    @Slave
    @Override
    public List<CfgConfirmationContact> queryAllCfg() {
        return super.list();
    }

    @Override
    public List<ConfirmationContactTemplate> getTemplateDemoData() {
        List<ConfirmationContactTemplate> list = new ArrayList<>();
        ConfirmationContactTemplate demo = new ConfirmationContactTemplate(
                "格式：代码",
                "格式：文本，与客户主数据中我司注册地址一致则无需配置，若不一致需增加配置，优先取配置信息",
                "格式：域账号"
        );
        list.add(demo);
        return list;
    }

    @Override
    public String checkData(List<CfgConfirmationContact> input, boolean isImport) {
        //判断新增的数据是否已经存在
        StringBuilder sbf = new StringBuilder();
        boolean bukrsNull = false;
        boolean empIdNull = false;
        if (CollUtil.isNotEmpty(input)) {
            //判断input内部数据是否重复；重复性校验：同一个公司+询证邮寄地址+我司询证接收人不能重复维护多行
            Map<String, List<CfgConfirmationContact>> groupedByFields = input.stream()
                    .collect(Collectors.groupingBy(obj ->
                            String.join(AcrcConstant.STR_CONNECTOR, obj.getBukrs(), obj.getContactsAddress(),
                                    obj.getEmpId())));
            if(groupedByFields.values().stream()
                    .anyMatch(group -> group.size() > 1)){
                sbf.append("要新增或修改的数据重复，请检查！");
            }

            //获取数据已有数据,和数据库已有数据校验重复性
            List<CfgConfirmationContact> allList = super.list();
            Map<String, Long> map = new HashMap<>();
            if (CollUtil.isNotEmpty(allList)) {
                map = allList.stream().collect(
                        Collectors.toMap(obj ->
                                        String.join(AcrcConstant.STR_CONNECTOR, obj.getBukrs(), obj.getContactsAddress(),
                                                obj.getEmpId()),
                                CfgConfirmationContact::getId,
                                (oldValue, newValue) -> oldValue));
            }

            //有效的公司主数据
            Map<String, String> bukrsMap = acrcMdmService.getBukrsMap();
            if(CollUtil.isEmpty(bukrsMap)){
                sbf.append("公司主数据为空，请检查！");
            }

            //逐行校验
            for (CfgConfirmationContact bean : input) {
                String bukrs = bean.getBukrs();
                String address = bean.getContactsAddress();
                String empId = bean.getEmpId();
                String key = String.join(AcrcConstant.STR_CONNECTOR, bukrs, address, empId);
                if(!bukrsNull && StringUtils.isEmpty(bukrs)){
                    sbf.append("公司代码不能为空！");
                    bukrsNull =true;
                }

                if(!empIdNull && StringUtils.isEmpty(empId)){
                    sbf.append("我司询证接收人不能为空！");
                    empIdNull =true;
                }

                //id为空的是新增的
                if (null == bean.getId() && map.containsKey(key)) {
                    sbf.append(MessageFormat.format("公司：{0}，询证接收人：{1}，邮寄地址：{2}已经存在，不能新增！",
                            bukrs, address, empId));
                }

                //如果是上传，校验公司是否有效
                if (isImport) {
                    if (CollUtil.isNotEmpty(bukrsMap)) {
                        // 检查bukrsMap是否包含公司代码
                        if (!bukrsMap.containsKey(bukrs)) {
                            // 如果不包含或者不匹配，则添加错误信息
                            sbf.append(MessageFormat.format("公司代码：{0}不存在，不能新增", bukrs));
                        }
                    }
                }
            }
        }else{
            sbf.append("要新增或修改的数据为空，请检查！");
        }
        return sbf.toString();
    }

}




