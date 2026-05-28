package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.AccountingFailure;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 记账失败Service接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface IAccountingFailureService extends IService<AccountingFailure>
{
    /**
     * 查询
     * 
     * @param id 记账失败主键
     * @return 记账失败
     */
    public AccountingFailure selectAccountingFailureById(String id);

    /**
     * 查询列表
     * 
     * @param accountingFailure 记账失败
     * @return 记账失败集合
     */
    public List<AccountingFailure> selectAccountingFailureList(AccountingFailure accountingFailure);

    /**
     * 新增
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    public boolean insertAccountingFailure(AccountingFailure accountingFailure);

    /**
     * 修改
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    public boolean updateAccountingFailure(AccountingFailure accountingFailure);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的记账失败主键集合
     * @return 结果
     */
    public boolean deleteAccountingFailureByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 记账失败主键
     * @return 结果
     */
    public boolean deleteAccountingFailureById(String id);

    /**
     * 导入
     *
     */
    public String importAccountingFailure(List<AccountingFailure> dataList, boolean updateSupport, String operName);
}
