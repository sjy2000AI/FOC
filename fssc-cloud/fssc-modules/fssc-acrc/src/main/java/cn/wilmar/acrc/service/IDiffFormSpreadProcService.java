package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.DiffFormSpreadProc;
import cn.wilmar.acrc.domain.dto.SpreadValidationResultDto;
import cn.wilmar.acrc.domain.vo.SpreadProcBatchUpdateVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.ValidateList;

import java.util.List;
import java.util.Map;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_proc(价差流程显示数据表)】的数据库操作Service
 * @createDate 2024-01-22 17:20:15
 */
public interface IDiffFormSpreadProcService extends IService<DiffFormSpreadProc> {
    /**
     * @Description 根据业务单号查询价差数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-01-23 8:26
     */
    List<DiffFormSpreadProc> searchByBusinessId(String businessId);

    /**
     * @Description 根据业务单号查询我司承担的差异数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-03-17 17:15
     */
    List<DiffFormSpreadProc> searchOurProcByBusinessId(String businessId);

    /**
     * @Description 根据分组编码查询价差数据
     * @param businessId 业务单号
     * @param groupNoList 分组编码清单
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-01-23 8:59
     */
    List<DiffFormSpreadProc> searchByGroupNo(String businessId, List<Integer> groupNoList, Map<String, MultiVauleFilterVo> filters);

    /**
     * @Description 根据业务单号查询分组编码清单
     * @param businessId 业务号
     * @param filters 过滤参数
     * @return java.util.List<java.lang.Integer>
     * @Author xinpu
     * @Date 2024-01-23 8:57
     */
    List<DiffFormSpreadProc> searchGroupNoList(String businessId, Map<String, MultiVauleFilterVo> filters);

    /**
     * @Description 根据单据号和差异数据类型查询分组编码清单
     * @param businessId 单据号
     * @param procType 差异类型
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-04-21 1:56
     */
    List<DiffFormSpreadProc> searchProcDataByProcType(String businessId, String procType);

    /**
     * @Description 根据单据号查询异常数据
     * @param businessId 单据号
     * @param loanErrorList 发票号或系统发票为空的行
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-04-21 1:56
     */
    List<DiffFormSpreadProc> searchExceptionProcData(String businessId, List<DiffFormLoan> loanErrorList);

    /**
     * @Description 更新差异明细：差异承担方，业务原因，订单原因，差异原因，修正系统发票号，修正系统发票行项目号
     * @param head 价差表头数据
     * @param data 差异数据
     * @param result 价差校验结果
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-17 10:25
     */
    boolean updateProcDataByGroupNoBatch(CommCcpHead head, List<DiffFormSpreadProc> data, boolean beMustRppi, SpreadValidationResultDto result);

    /**
     * @Description 差异数据批量赋值(根据分组号)
     * @param head 价差表头数据
     * @param data 批量赋值数据
     * @param beMustRppi 是否必须关联价策
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-17 11:37
     */
    boolean updateProcDataBatch(CommCcpHead head, SpreadProcBatchUpdateVo data, boolean beMustRppi);

    /**
     * @Description 根据业务单号查询差异明细数据中需关联价策的物料清单
     * @param businessId 业务单号
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-04-08 12:18
     */
    List<String> searchRppiMrtl(String businessId);

    /**
     * @Description 根据业务单号查询价差数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSpreadProc>
     * @Author xinpu
     * @Date 2024-01-23 8:26
     */
    List<DiffFormSpreadProc> searchByBusinessIdFromMaster(String businessId);

    /**
     * @Description 保存价差价策数据
     * @param data 价差数据
     */
    void saveProcRppiData(String businessId, DiffFormSpreadProc data);
}
