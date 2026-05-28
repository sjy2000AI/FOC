package cn.wilmar.voucher.service;

import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.domain.BussDataBase;
import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.dto.CodeName;
import cn.wilmar.voucher.dto.VoucherPostingResultDTO;
import cn.wilmar.voucher.dto.VoucherTemplateContentInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 凭证数据信息Service
 */
public interface IVoucherDataInfoService extends IService<VoucherDataInfo> {
    /**
     * 创建凭证数据信息
     *
     * @param bussDataBase 业务数据基本信息
     */
    Boolean create(BussDataBase bussDataBase);

    /**
     * 修改凭证数据信息
     *
     * @param voucherDataInfo 凭证数据
     */
    Boolean edit(VoucherDataInfo voucherDataInfo);

    /**
     * 查询凭证数据信息
     *
     * @param id 主键
     * @return 凭证数据信息
     */
    VoucherDataInfo selectById(Long id);

    /**
     * 查询凭证数据信息
     *
     * @param voucherDataInfo 查询条件
     * @return List
     */
    List<VoucherDataInfo> selectList(VoucherDataInfo voucherDataInfo);

    /**
     * 查询凭证数据信息各状态数量
     *
     * @param voucherStatus 凭证状态
     * @return List
     */
    List<CodeName> countByStatus(String voucherStatus);

    /**
     * 查询数量
     *
     * @param voucherDataInfo 查询参数
     * @return List
     */
    Long countList(VoucherDataInfo voucherDataInfo);

    /**
     * 生成凭证数据
     *
     * @param ids 凭证id
     * @return Boolean
     */
    Boolean gen(List<Long> ids);

    /**
     * 推送SAP
     *
     * @param ids 凭证id
     * @return Boolean
     */
    Boolean pushSap(List<Long> ids);

    /**
     * 获取凭证数据
     *
     * @param id 凭证id
     * @return Map
     */
    Map<String, VoucherTemplateContentInfo.VoucherTemplateFieldInfo> reCalc(Long id);

    /**
     * 校验凭证数据是否满足规则
     *
     * @param voucherDataInfo 凭证数据
     */
    void validateRule(VoucherDataInfo voucherDataInfo);

    /**
     * 记账结果推送业务系统
     *
     * @param id 凭证id
     */
    void pushResultBussSys(Long id);

    /**
     * 接收业务单据操作指令
     *
     * @param bussOperatorDto 业务单据操作指令
     * @return Boolean
     */
    Boolean revBussOpr(@RequestBody BussOperatorDto bussOperatorDto);

    /**
     * 接收记账结果
     *
     * @param voucherPostingResultDTOList 记账结果
     */
    Boolean revSapVoucherResult(List<VoucherPostingResultDTO> voucherPostingResultDTOList);
}
