package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.rfc.StacResult;
import cn.wilmar.acrc.factory.SapIdocStatusOperator;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import com.alibaba.nacos.common.utils.JacksonUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory.impl
 * @className: StacAccountDeductionHandler
 * @description: 处理赊销客户应收清账申请，记账、清账、冲销接口返回数据逻辑
 * @author: guofeng5
 * @createAt: 2024-03-25 17:14
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-25 17:14
 * @comments: 处理记账、清账、冲销接口返回数据逻辑
 * @version: V1.0
 */
@Slf4j
public class StacAccountDeductionHandler implements SapIdocStatusOperator {

    @Override
    public boolean handleIdocStatus(List<SapIdocStatusData> sapIdocStatusList) {
        if(CollUtil.isEmpty(sapIdocStatusList)){
            log.info("");
        }
        List<StacResult> list = new ArrayList<>();
        sapIdocStatusList.forEach(item->{
            StacResult result = new StacResult();
            result.setReturnType(item.getStatus());//状态
            result.setMsg(item.getMessage());//返回消息
            String intId = item.getIntId();
            result.setNum(intId);

            //intid=流程号-sid
            if(StringUtils.isNotEmpty(intId) && intId.contains(StacConstant.SPLIT_DELIMITER)){
                String[] split = intId.split(StacConstant.SPLIT_DELIMITER);
                if(split.length == 2){
                    result.setNum(split[0]);
                    result.setSid(split[1]);
                } else if(split.length == 1){
                    result.setNum(split[0]);
                }
            }
            String flag = item.getNoteExt2();
            result.setFlag(flag);
            //凭证号（清账凭证、账扣凭证，冲销凭证）
            String belnr = item.getDocNumber();
            String year = StringUtils.substring(item.getDocYear(), 0, 4);
            String belnrYt = item.getNoteExt();//预提凭证
            String yearYt = StringUtils.substring(item.getNoteExt1(), 0, 4);//预提财年
            if(StacConstant.VOUCHER_OPERATE_P.equalsIgnoreCase(flag)){
                //记账
                result.setBelnrZq(belnr);
                result.setGjahrZq(year);
                result.setBuzeiZq(item.getNoteExt3());
                result.setBelnrYt(belnrYt);
                result.setGjahrYt(yearYt);
            } else if(StacConstant.VOUCHER_OPERATE_C.equalsIgnoreCase(flag)){
                //清账
                result.setBelnrQz(belnr);
                result.setGjahrQz(year);
            } else if(StacConstant.VOUCHER_OPERATE_R.equals(flag)){
                //冲销
                result.setBelnrZqc(belnr);
                result.setGjahrZqc(year);
                result.setBelnrZqc(belnrYt);
                result.setGjahrYtc(yearYt);
            }
            result.setNum(StringUtils.trimToEmpty(result.getNum()));
            result.setSid(StringUtils.trimToEmpty(result.getSid()));
            log.info("SAP返回清账凭证接收:"+ JacksonUtils.toJson(item));
            list.add(result);
        });
        IAcrcFormStacService stacService = SpringUtils.getBean(IAcrcFormStacService.class);
        EsbReturnMsg rs = stacService.receiveVoucher(list);
        log.info("SAP返回清账凭证接收结果:{},入参：{}", JacksonUtils.toJson(rs), JacksonUtils.toJson(rs));
        return ObjectUtils.isNotEmpty(rs) &&
                ObjectUtils.isNotEmpty(rs.getRspRslt()) &&
                StacConstant.COMM_RESULT_S.equals(rs.getRspRslt().getResponseCode());

//        return true;
    }


}