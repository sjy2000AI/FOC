package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.InventoryConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.InventoryWsDetail;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteSapOrderReasonService;
import com.ruoyi.system.api.domain.MdmSapOrderReason;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.util
 * @ClassName: InventoryUtils
 * @Description: 盘盈亏单据工具类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-24 17:54
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-24 17:54
 * @Comments: 盘盈亏单据工具类
 * @version: V1.0
 */
public class InventoryUtils {

    private InventoryUtils() {
    }

    /**
     * @MethodName: convertItemToWsDetail
     * @Description: 将盘盈亏单据明细转换为调用SAP接口的明细
     * @Author: yangmingrui
     * @Date: 2024/3/24 17:56
     * @param: head
     * @param: list
     * @return: java.util.List<cn.wilmar.diff.domain.InventoryWsDetail>
     */
    public static List<InventoryWsDetail> convertItemToWsDetail(CommCcpHead head, List<DiffFormInventoryItem> list) {
        List<InventoryWsDetail> detailsList = new ArrayList<>();
        for (DiffFormInventoryItem item : list) {
            InventoryWsDetail detail = new InventoryWsDetail();
            //外围系统ID
            detail.setSysid(InventoryConstant.WS_ITEM_SYSID_CCP);
            //每笔凭证唯一id
            detail.setIntid(item.getId() + "");
            //盘盈亏单号
            detail.setZpykno(head.getBusinessId());
            //盘盈亏行号
            detail.setZpyksnr(item.getId() + "");
            //对账批次号
            detail.setZdzpcid(head.getBatchNo());
            //盘盈亏标记：PY：盘盈   PK：盘亏
            detail.setZpypk(item.getDiffType());
            //调整原因即订单原因
            detail.setZaugru(item.getOcType());
            //物料号
            detail.setZmatnr(item.getMrtl());
            //数量
            detail.setZlgmng(item.getDiffQuan());
            //单位
            detail.setZvrkme(item.getSalesUnit());
            //单价
            detail.setZkzwi(NumberUtil.round(item.getUnitPrice(), 2));
            //系统发票号
            detail.setZvbeln(item.getSysInvoice());
            //发票行项目号
            detail.setZposnr(item.getInvoiceItem());
            //销售订单号
            detail.setZaubel(item.getSalesOrder());
            //销售订单行项目号
            detail.setZaupos(item.getSalesOrderItem());
            //提单号
            detail.setZvgbel(item.getDelvNo());
            //提单行项目号
            detail.setZvgpos(item.getDelvNoItem());
            //备注1
            detail.setZbz1(item.getCauseRemarks());
            //备注2
            detail.setZbz2(null);
            detailsList.add(detail);
        }
        return detailsList;
    }

    /**
     * @MethodName: getOrderReasonMap
     * @Description: 获取订单原因Map
     * @Author: yangmingrui
     * @Date: 2024/3/27 12:57
     * @param: bukrs
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.diff.domain.dto.DicDataDto>>
     */
    public static Map<String, List<DicDataDto>> getOrderReasonMap(String bukrs) {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        RemoteSapOrderReasonService sapOrderReasonService = SpringUtils.getBean(RemoteSapOrderReasonService.class);
        R<List<MdmSapOrderReason>> result = sapOrderReasonService.listAll(SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode()){
            List<MdmSapOrderReason> rsnList = result.getData();
            if (CollUtil.isNotEmpty(rsnList)) {
                //如果公司不为空，则获取公司性质（营销公司或工厂），按照公司性质过滤数据，为空则返回所有数据
                if (StringUtils.isNotEmpty(bukrs)) {
                    int gsType = BatchFormUtils.getGsType(bukrs);
                    rsnList = rsnList.stream().filter(o -> o.getYx() == gsType).toList();
                }
                if (CollUtil.isNotEmpty(rsnList)) {
                    List<DicDataDto> valueList = new ArrayList<>();
                    for (MdmSapOrderReason reason : rsnList) {
                        valueList.add(new DicDataDto(0L, reason.getBezei(), reason.getAugru()));
                    }
                    // key：字典码编码驼峰式命名法转换
                    output.put("orderReason", valueList);
                }
            }
        }
        return output;
    }

    /**
     * @MethodName: getOcTypeMap
     * @Description: 获取订单原因Map
     * @Author: yangmingrui
     * @Date: 2024/4/7 14:13
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getOcTypeMap() {
        Map<String, String> ocTypeMap = new HashMap<>();
        RemoteSapOrderReasonService sapOrderReasonService = SpringUtils.getBean(RemoteSapOrderReasonService.class);
        R<List<MdmSapOrderReason>> result = sapOrderReasonService.listAll(SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
            ocTypeMap = result.getData().stream().collect(Collectors.toMap(MdmSapOrderReason::getAugru, MdmSapOrderReason::getBezei));
        }

        return ocTypeMap;
    }

    /**
     * @MethodName: getDiffTypeMap
     * @Description: 获取盘盈亏类型Map
     * @Author: yangmingrui
     * @Date: 2024/5/16 9:26
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getDiffTypeMap() {
        Map<String, String> diffTypeMap = new HashMap<>();
        //加载差异类型
        Map<String, List<DicDataDto>> inventoryTypeMap = DictUtil.getDicData(InventoryConstant.DICT_INVENTORY_TYPE);
        if (ObjectUtil.isNotEmpty(inventoryTypeMap)) {
            List<DicDataDto> diffTypeList = inventoryTypeMap.get(StringUtils.toCamelCase(InventoryConstant.DICT_INVENTORY_TYPE));
            if (CollUtil.isNotEmpty(diffTypeList)) {
                diffTypeMap = diffTypeList.stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
            }
        }
        return diffTypeMap;
    }

    /**
     * @MethodName: completeWaitNode
     * @Description: 盘盈亏结束等待节点
     * @Author: yangmingrui
     * @Date: 2024/7/23 13:28
     * @param: flowInstanceId
     * @param: inventoryCompleted
     * @param: commHead
     */
    public static void completeWaitNode(String flowInstanceId, Integer inventoryCompleted, CommCcpHead commHead){
        if(ObjectUtil.isNotEmpty(commHead)){
            IProcessService processService = SpringUtil.getBean(IProcessService.class);
            commHead.setInventoryCompleted(inventoryCompleted);
            ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
            headService.saveOrUpdate(commHead);
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            //盘盈亏是否完成字段传OA
            // processService.saveDraft(commHead, ProcessConstants.Status.IN_PROCESS.getState());
            //结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(flowInstanceId);
            taskVo.setIsFocPool(StacConstant.COMM_RESULT_N);
            processService.autoCompleteWaitTask(taskVo);
        }
    }

}
