package cn.wilmar.train.mapper;

import java.util.List;
import cn.wilmar.train.domain.GaodunAccount;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 高顿映射Mapper接口
 * 
 * @author kongjie
 * @date 2024-02-19
 */
public interface GaodunAccountMapper extends BaseMapper<GaodunAccount>
{
    /**
     * 查询高顿映射
     * 
     * @param id 高顿映射主键
     * @return 高顿映射
     */
    public GaodunAccount selectGaodunAccountById(String id);

    /**
     * 查询高顿映射列表
     * 
     * @param gaodunAccount 高顿映射
     * @return 高顿映射集合
     */
    public List<GaodunAccount> selectGaodunAccountList(GaodunAccount gaodunAccount);

    /**
     * 新增高顿映射
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    public int insertGaodunAccount(GaodunAccount gaodunAccount);

    /**
     * 修改高顿映射
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    public int updateGaodunAccount(GaodunAccount gaodunAccount);

    /**
     * 删除高顿映射
     * 
     * @param id 高顿映射主键
     * @return 结果
     */
    public int deleteGaodunAccountById(String id);

    /**
     * 批量删除高顿映射
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteGaodunAccountByIds(String[] ids);
}
