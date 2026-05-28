package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.vo.InventoryFormVO;
import cn.wilmar.acrc.domain.vo.InventoryQueryVO;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.SapIdocStatusData;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.service
 * @InterfaceName: IDiffFormInventoryService
 * @Description: 盘盈亏单据服务接口
 * @Author: yangmingrui
 * @CreateAt: 2024-02-19 20:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-19 20:35
 * @Comments: 盘盈亏单据服务接口
 * @version: V1.0
 */
public interface IDiffFormInventoryService {

    /**
     * @MethodName: excuteSapInventory
     * @Description: 执行SAP盘盈亏接口
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:39
     * @param: head
     * @param: list
     * @return: boolean
     */
    R<Boolean> excuteSapInventory(CommCcpHead head, List<DiffFormInventoryItem> list);

    /**
     * @MethodName: checkInventory
     * @Description: 校验盘盈亏数据
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:45
     * @param: scenario
     * @param: head
     * @param: list
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     */
    String checkInventory(String scenario, CommCcpHead head, List<DiffFormInventoryItem> list);

    /**
     * @MethodName: getPageInitData
     * @Description: 初始化页面数据
     * @Author: yangmingrui
     * @Date: 2024/3/25 10:07
     * @param: bukrs
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.diff.domain.dto.DicDataDto>>
     */
    Map<String, List<DicDataDto>> getPageInitData(String bukrs);

    /**
     * @MethodName: handleInventoryWsResponse
     * @Description: 处理盘盈亏WS响应
     * @Author: yangmingrui
     * @Date: 2024/3/28 10:06
     * @param: sapIdocStatusList
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    R<Boolean> handleInventoryWsResponse(List<SapIdocStatusData> sapIdocStatusList);

    /**
     * @MethodName: startProcess
     * @Description: 启动流程
     * @Author: yangmingrui
     * @Date: 2024/4/7 18:03
     * @param: businessId
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    R<Boolean> startProcess(String businessId) throws Exception;

    /**
     * @MethodName: createForm
     * @Description: 创建表单
     * @Author: yangmingrui
     * @Date: 2024/4/24 21:26
     * @param: formVo
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    R<Boolean> createForm(InventoryFormVO formVo);

    /**
     * @MethodName: autoInvnetoryWs
     * @Description: 针对审批完成，但盘盈亏操作未完成的自动盘盈亏操作
     * @Author: yangmingrui
     * @Date: 2024/5/24 14:07
     * @param: startDate
     */
    void autoInvnetoryWs(Date startDate);

    /**
     * @MethodName: getDataForInventory
     * @Description: 获取批次中的可盘盈亏
     * @Author: yangmingrui
     * @Date: 2024/6/3 18:55
     * @param: commHead 盘盈亏表头
     * @param: queryVO 盘盈亏查询条件
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> getDataForInventory(CommCcpHead commHead, InventoryQueryVO queryVO);

    /**
     * @MethodName: submitForm
     * @Description: 提交表单
     * @Author: yangmingrui
     * @Date: 2024/10/23 13:23
     * @param: businessId
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    R<Boolean> submitForm(String businessId, List<DiffFormInventoryItem> data) throws Exception;

    /**
     * @MethodName: checkFlowEvent
     * @Description: 作废流程或删除草稿校验
     * @Author: yangmingrui
     * @Date: 2024/11/1 14:20
     * @param: businessId 单据号
     * @param: action 操作类型
     * @return: java.lang.String
     */
    String checkFlowEvent(String businessId, String action);
}
