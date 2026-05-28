package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.ConfirmationReportDTO;
import cn.wilmar.acrc.domain.vo.ConfirmationFormVO;
import cn.wilmar.acrc.domain.vo.ConfirmationQueryVO;
import cn.wilmar.acrc.domain.vo.ConfirmationReportVO;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcFormConfirmationService
 * @Description: 询证函服务接口
 * @Author: yangmingrui
 * @CreateAt: 2025-04-08 18:01
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-08 18:01
 * @Comments: 询证函服务接口
 * @version: V1.0
 */
public interface IAcrcFormConfirmationService {

    /**
     * @MethodName: querItems
     * @Description: 根据条件查询询证函行项目
     * @Author: yangmingrui
     * @Date: 2025/4/15 10:39
     * @param: filter
     * @param: multiFilters
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormConfirmationItem>
     */
    List<AcrcFormConfirmationItem> querItems(ConfirmationQueryVO filter, Map<String, MultiVauleFilterVo> multiFilters);

    /**
     * @MethodName: complementFormHead
     * @Description: 完善询证函表单表单抬头
     * @Author: yangmingrui
     * @Date: 2025/4/17 16:26
     * @param: filter
     * @return: cn.wilmar.acrc.domain.vo.ConfirmationFormVO
     */
    ConfirmationFormVO complementFormHead(ConfirmationQueryVO filter);

    /**
     * @MethodName: submitForm
     * @Description: 客户询证流程提交接口
     * @Author: yangmingrui
     * @Date: 2025/4/18 16:08
     * @param: confirmationFormVO 表单信息
     * @param: nodeType 节点类型
     * @return: cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(ConfirmationFormVO confirmationFormVO, String nodeType);

    /**
     * @MethodName: saveForm
     * @Description: 保存单据信息
     * @Author: yangmingrui
     * @Date: 2025/4/18 16:16
     * @param: confirmationFormVO
     * @param: nodeType
     * @return: cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(ConfirmationFormVO confirmationFormVO, String nodeType);

    /**
     * @MethodName: sendMqMessage
     * @Description: 发送MQ消息
     * @Author: yangmingrui
     * @Date: 2025/4/19 15:40
     * @param: filter
     */
    void sendMqMessage(ConfirmationQueryVO filter);

    /**
     * @MethodName: sendConfirmationEmail
     * @Description: 发送询证函邮件
     * @Author: yangmingrui
     * @Date: 2025/4/19 15:40
     * @param: businessId
     * @return: boolean
     */
    boolean sendConfirmationEmail(String businessId);

    /**
     * @MethodName: autoConfirmation
     * @Description: 自动询证
     * @Author: yangmingrui
     * @Date: 2025/4/22 10:20
     * @param: bukrs 公司
     * @param: kunnr 客户
     * @param: isCashSale 是否现销
     */
    void autoConfirmation(String bukrs, String kunnr, boolean isCashSale);

    /**
     * @MethodName: createFormForJob
     * @Description: job自动创建客户询证流程
     * @Author: yangmingrui
     * @Date: 2025/4/22 17:05
     * @param: filter
     * @return: boolean
     */
    boolean createFormForJob(ConfirmationQueryVO filter);

    /**
     * @MethodName: queryConfirmationReport
     * @Description: 查询询证跟进报表
     * @Author: yangmingrui
     * @Date: 2025-4-23 13:09:46
     * @param: confirmationReportVO
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ConfirmationReportDTO>
     */
    List<ConfirmationReportDTO> queryConfirmationReport(ConfirmationReportVO confirmationReportVO);


}
