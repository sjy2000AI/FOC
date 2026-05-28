package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.DiffFormLoan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.SapIdocStatusData;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【diff_form_loan(借贷项抬头/明细信息;dz08,dz09借贷项抬头/明细信息)】的数据库操作Mapper
 * @createDate 2024-03-20 14:00:06
 * @Entity cn.wilmar.acrc.domain.DiffFormLoan
 */
public interface DiffFormLoanMapper extends BaseMapper<DiffFormLoan> {
    /**
     * @Description 回写借贷项处理结果
     * @param data SAP返回的数据
     * @Author xinpu
     * @Date 2024-03-26 13:12
     */
    void updateSoData(List<DiffFormLoan> data);

    /**
     * @Description 回写创建VF01发票结果
     * @param data SAP返回的数据
     * @Author xinpu
     * @Date 2024-03-26 13:13
     */
    void updateInvoiceData(List<SapIdocStatusData> data);

}




