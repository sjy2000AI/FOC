package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.domain.vo.StacFeeAcrcBatchVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【stac_form_bill_fee_items(账扣费用明细表)】的数据库操作Mapper
 * @createDate 2026-03-02 15:02:29
 * @Entity cn.wilmar.acrc.domain.StacFormBillFeeItems
 */
public interface StacFormBillFeeItemMapper extends BaseMapper<StacFormBillFeeItem> {
    /**
     * @Description 根据：销售组织，事业部，客户查询可关联对账批次
     * @param saleOrg 业务部门
     * @param bu 事业部
     * @param cust 客户
     * @return java.util.List<cn.wilmar.acrc.domain.vo.StacAcrcBatchVo>
     */
    List<StacFeeAcrcBatchVo> queryAcctBatchData(@Param("saleOrg") String saleOrg,
                                                @Param("bu") String bu,
                                                @Param("cust") String cust);

    /**
     * @Description 扣费差异流程审批完成后回写处理方式
     * @param riBusinessId  扣费差异业务单号
     * @param stacFeeBusinessId 账扣费用业务单号
     */
    void writeBackHandMethod(@Param("riBusinessId") String riBusinessId,
                             @Param("stacFeeBusinessId") String stacFeeBusinessId);


    /**
     * @Description 查询非当前单据发起E18流程的账扣费用数据
     * @param commCcpHead 公共表头
     * @param item 账扣费用行项目
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormBillFeeItem>
     */
    List<StacFormBillFeeItem> searchOtherItemForReimburseE18(@Param("commCcpHead") CommCcpHead commCcpHead,
                                                             @Param("item") StacFormBillFeeItem item);

    /**
     * @Description 查询非当前单据发起非E18流程的账扣费用数据
     * @param commCcpHead 公共表头
     * @param item 账扣费用行项目
     * @return java.util.List<cn.wilmar.acrc.domain.StacFormBillFeeItem>
     */
    List<StacFormBillFeeItem> searchOtherItemForReimburseNoE18(@Param("commCcpHead") CommCcpHead commCcpHead,
                                                               @Param("item") StacFormBillFeeItem item);

    /**
     * @Description 查询待关联返还接口
     * @param commCcpHead 公共表头
     * @param sign 金额正负
     * @param handleMethod 处理方式
     * @param bu 事业部
     * @param relateBid 关联业务单号
     * @param excludeIds 需排除的行项目ID列表（当前单已勾选行）
     */
    List<StacFormBillFeeItem> queryToRelateReturnList(@Param("commCcpHead") CommCcpHead commCcpHead,
                                                      @Param("sign") int sign,
                                                      @Param("handleMethod") String handleMethod,
                                                      @Param("bu") String bu,
                                                      @Param("relateBid") String relateBid,
                                                      @Param("excludeIds") List<Long> excludeIds);
}
