package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.BussDataBase;
import cn.wilmar.voucher.domain.VoucherTemplate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 凭证模板Service
 */
public interface IVoucherTemplateService extends IService<VoucherTemplate> {
    /**
     * 新增凭证模板
     *
     * @param voucherTemplate 凭证模板
     * @return 结果
     */
    VoucherTemplate add(VoucherTemplate voucherTemplate);

    /**
     * 新增凭证模板
     *
     * @param voucherTemplate 凭证模板
     * @return 结果
     */
    VoucherTemplate copy(Long templateId,VoucherTemplate voucherTemplate);

    /**
     * 启用/禁用凭证模板
     *
     * @param id      主键
     * @param enabled 启用状态
     */
    boolean changeEnabled(Long id, Integer enabled);

    /**
     * 发布凭证模板
     *
     * @param id             主键
     * @param templateStatus 模板状态
     */
    boolean changeTemplateStatus(Long id, Integer templateStatus);

    /**
     * 删除凭证模板
     *
     * @param id 主键
     */
    void deleteById(Long id);

    /**
     * 根据id查询凭证模板
     *
     * @param id 主键
     * @return 凭证模板
     */
    VoucherTemplate selectById(Long id);

    /**
     * 条件查询凭证模板列表
     *
     * @param voucherTemplate 查询条件
     * @return list
     */
    List<VoucherTemplate> selectList(VoucherTemplate voucherTemplate);

    /**
     * 根据业务单据匹配凭证模板
     *
     * @param bussDataBase 业务单据
     * @return 凭证模板
     */
    VoucherTemplate matchTemplate(BussDataBase bussDataBase);

    /**
     * 校验唯一
     *
     * @param voucherTemplate 凭证模板
     * @return 凭证模板
     */
    VoucherTemplate checkUnique(VoucherTemplate voucherTemplate);
}
