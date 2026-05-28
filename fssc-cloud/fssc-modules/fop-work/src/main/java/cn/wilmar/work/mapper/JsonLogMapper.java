package cn.wilmar.work.mapper;

import java.util.Date;
import java.util.List;
import cn.wilmar.work.domain.JsonLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 接口json日志记录Mapper接口
 * 
 * @author kongjie
 * @date 2024-04-11
 */
public interface JsonLogMapper extends BaseMapper<JsonLog>
{
    /**
     * 查询接口json日志记录
     * 
     * @param id 接口json日志记录主键
     * @return 接口json日志记录
     */
    public JsonLog selectJsonLogById(String id);

    /**
     * 查询接口json日志记录列表
     * 
     * @param jsonLog 接口json日志记录
     * @return 接口json日志记录集合
     */
    public List<JsonLog> selectJsonLogList(JsonLog jsonLog);

    /**
     * 新增接口json日志记录
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    public int insertJsonLog(JsonLog jsonLog);

    /**
     * 修改接口json日志记录
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    public int updateJsonLog(JsonLog jsonLog);

    /**
     * 删除接口json日志记录
     * 
     * @param id 接口json日志记录主键
     * @return 结果
     */
    public int deleteJsonLogById(String id);

    /**
     * 批量删除接口json日志记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteJsonLogByIds(String[] ids);

    // 根据id范围清理
    int clearByIdRange(@Param("startId") String startId, @Param("endId") String endId);

    // 根据create_time范围清理
    int clearByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    long selectJsonLogCount(JsonLog jsonLog);
}
