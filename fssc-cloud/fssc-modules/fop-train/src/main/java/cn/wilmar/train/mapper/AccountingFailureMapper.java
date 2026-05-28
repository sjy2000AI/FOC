package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.AccountingFailure;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 记账失败Mapper接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface AccountingFailureMapper extends BaseMapper<AccountingFailure>
{

    /**
     * 查询记账失败
     * 
     * @param id 记账失败主键
     * @return 记账失败
     */
//    public AccountingFailure selectAccountingFailureById(String id);

    /**
     * 查询记账失败列表
     * 
     * @param accountingFailure 记账失败
     * @return 记账失败集合
     */
    public List<AccountingFailure> selectAccountingFailureList(AccountingFailure accountingFailure,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 新增记账失败
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    public int insertAccountingFailure(@Param("item") AccountingFailure accountingFailure,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 修改记账失败
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    public int updateAccountingFailure(AccountingFailure accountingFailure);

    /**
     * 删除记账失败
     * 
     * @param id 记账失败主键
     * @return 结果
     */
//    public int deleteAccountingFailureById(String id);

    /**
     * 批量删除记账失败
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteAccountingFailureByIds(String[] ids);

    List<AccountingFailure> getDataByCompany(@Param("DocumentNumber") String DocumentNumber, @Param("CompanyName") String CompanyName, @Param("YearMonth") String YearMonth, String fopPublishSchema);


    void updateDelete(@Param("id")String id, @Param("fopPublishSchema")String fopPublishSchema);
}
