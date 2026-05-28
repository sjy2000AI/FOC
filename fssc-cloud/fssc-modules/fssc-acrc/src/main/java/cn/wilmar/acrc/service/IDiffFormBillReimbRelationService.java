package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormBillReimbRelation;
import cn.wilmar.acrc.domain.dto.BillDiscountReimbFormInfoDTO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_bill_reimb_relation(票折费用与报销单关联关系表)】的数据库操作Service
 * @createDate 2025-08-22 14:18:17
 */
public interface IDiffFormBillReimbRelationService extends IService<DiffFormBillReimbRelation> {

    /**
     * 查询FSSC2.0报销单信息
     *
     * @param billBusinessIds 报销单业务单号
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.BillDiscountReimbFormInfoDTO>
     * @author: zhanliangliang
     * @time: 2025/8/22 14:57
     */
    List<BillDiscountReimbFormInfoDTO> getBillDiscountReimbFormInfo(List<String> billBusinessIds);

    /**
     * 查询票折费用与报销单关联关系表
     *
     * @param filter 查询条件
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormBillReimbRelation>
     * @author: zhanliangliang
     * @time: 2025/8/22 14:25
     */
    List<DiffFormBillReimbRelation> listByCondition(DiffFormBillReimbRelation filter);

    /**
     * 根据报销单业务单号删除
     *
     * @param reimbBusinessIds 报销单业务单号
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/8/22 14:25
     */
    boolean deleteByReimbBusinessId(List<String> reimbBusinessIds);
}
