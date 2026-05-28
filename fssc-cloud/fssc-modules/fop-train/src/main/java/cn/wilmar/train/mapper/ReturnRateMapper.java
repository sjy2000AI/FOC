package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.ReturnRate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 退单率Mapper接口
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
public interface ReturnRateMapper extends BaseMapper<ReturnRate>
{
    /**
     * 查询退单率
     * 
     * @param id 退单率主键
     * @return 退单率
     */
//    public ReturnRate selectReturnRateById(String id);

    /**
     * 查询退单率列表
     * 
     * @param returnRate 退单率
     * @return 退单率集合
     */
    public List<ReturnRate> selectReturnRateList(ReturnRate returnRate,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 新增退单率
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    public int insertReturnRate(@Param("item") ReturnRate returnRate,@Param("fopPublishSchema") String fopPublishSchema);

    /**
     * 修改退单率
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    public int updateReturnRate(ReturnRate returnRate);

    /**
     * 删除退单率
     * 
     * @param id 退单率主键
     * @return 结果
     */
//    public int deleteReturnRateById(String id);

    /**
     * 批量删除退单率
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteReturnRateByIds(String[] ids);

    List<ReturnRate> getDataByCompany(@Param("DocumentType") String DocumentType, @Param("CompanyName") String CompanyName, @Param("YearMonth") String YearMonth, String fopPublishSchema);


    void updateDelete(@Param("id")String id, @Param("fopPublishSchema")String fopPublishSchema);
}
