package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.DiffFormSapdataSplit;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @Description: 针对表【diff_form_sapdata_split(未匹配数据跟进流程-sap对账数据拆分表)】的数据库操作Service
 * @Author: xinpu
 * @Date: 2024-01-03 17:34
 * @Version: v1.0
 **/
public interface IDiffFormSapdataSplitService extends IService<DiffFormSapdataSplit> {
    /**
     * @Description 根据销售组织、事业部、客户编码查询拆分数据
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSapdataSplit>
     * @Author xinpu
     * @Date 2024-01-18 09:26
     */
    List<DiffFormSapdataSplit> searchSplitData(String vkorg, String bu, String kunnr);

    /**
     * @Description 根据销售组织、事业部、客户编码查询拆分的对账数据
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormSapdataSplit>
     * @Author xinpu
     * @Date 2024-01-18 09:26
     */
    List<AcrcFormSapData> searchSplitSapData(String vkorg, String bu, String kunnr);

    /**
     * @Description 根据系统发票号和发票行项目号查询拆分数据
     * @param sysInvoice 系统发票号
     * @param invoiceItem 发票行项目号
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormSapdataSplit>
     * @Author xinpu
     * @Date 2024-04-25 2:34
     */
    List<DiffFormSapdataSplit> searchSplitDataBySysInvoice(String sysInvoice, String invoiceItem);

    /**
     * @Description 根据系统发票号和发票行项目号查询拆分对账数据
     * @param sysInvoice 系统发票号
     * @param invoiceItem 发票行项目号
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormSapdataSplit>
     * @Author xinpu
     * @Date 2024-04-25 2:34
     */
    List<AcrcFormSapData> searchSplitSapDataBySysInvoice(String sysInvoice, String invoiceItem);

    /**
     * @Description 根据对账批次号，系统发票和发票行号删除拆分数据
     * @param batchNo 对账批次号 必传
     * @param sysInvoice 系统发票号
     * @param invoiceItem 发票行项目号
     * @param refIds 对账批次中的id
     * @return boolean
     * @Author xinpu
     * @Date 2024-04-25 2:29
     */
    boolean deleteSplitData(@NotEmpty String batchNo, String sysInvoice, String invoiceItem, List<Long> refIds);

    /**
     * @MethodName: searchSplitDataNoMerge
     * @Description: 根据销售组织、事业部、客户编码查询拆分数据
     * @Author: yangmingrui
     * @Date: 2024/5/14 14:51
     * @param: vkorg
     * @param: bu
     * @param: kunnr
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormSapdataSplit>
     */
    List<DiffFormSapdataSplit> searchSplitDataNoMerge(String vkorg, String bu, String kunnr);

}
