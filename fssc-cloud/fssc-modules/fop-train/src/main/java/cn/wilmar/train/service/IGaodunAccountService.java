package cn.wilmar.train.service;

import java.util.List;
import cn.wilmar.train.domain.GaodunAccount;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 高顿映射Service接口
 * 
 * @author kongjie
 * @date 2024-02-19
 */
public interface IGaodunAccountService extends IService<GaodunAccount>
{
    /**
     * 查询
     * 
     * @param id 高顿映射主键
     * @return 高顿映射
     */
    public GaodunAccount selectGaodunAccountById(String id);

    /**
     * 查询列表
     * 
     * @param gaodunAccount 高顿映射
     * @return 高顿映射集合
     */
    public List<GaodunAccount> selectGaodunAccountList(GaodunAccount gaodunAccount);

    /**
     * 新增
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    public boolean insertGaodunAccount(GaodunAccount gaodunAccount);

    /**
     * 修改
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    public boolean updateGaodunAccount(GaodunAccount gaodunAccount);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的高顿映射主键集合
     * @return 结果
     */
    public boolean deleteGaodunAccountByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 高顿映射主键
     * @return 结果
     */
    public boolean deleteGaodunAccountById(String id);

    /**
     * 导入
     *
     */
    public String importGaodunAccount(List<GaodunAccount> dataList, boolean updateSupport, String operName);
}
