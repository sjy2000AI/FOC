package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.JsonLog;
import cn.wilmar.work.domain.vo.JsonLogClearVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 接口json日志记录Service接口
 * 
 * @author kongjie
 * @date 2024-04-11
 */
public interface IJsonLogService extends IService<JsonLog>
{
    /**
     * 查询
     * 
     * @param id 接口json日志记录主键
     * @return 接口json日志记录
     */
    public JsonLog selectJsonLogById(String id);

    /**
     * 查询列表
     * 
     * @param jsonLog 接口json日志记录
     * @return 接口json日志记录集合
     */
    public long selectJsonLogCount(JsonLog jsonLog);
    public List<JsonLog> selectJsonLogList(JsonLog jsonLog);

    /**
     * 新增
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    public boolean insertJsonLog(JsonLog jsonLog);

    /**
     * 修改
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    public boolean updateJsonLog(JsonLog jsonLog);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的接口json日志记录主键集合
     * @return 结果
     */
    public boolean deleteJsonLogByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 接口json日志记录主键
     * @return 结果
     */
    public boolean deleteJsonLogById(String id);

    /**
     * 导入
     *
     */
    public String importJsonLog(List<JsonLog> dataList, boolean updateSupport, String operName);

    /**
     * 清理接口日志
     * @param jsonLogClearVO
     */
    int clearData(JsonLogClearVO jsonLogClearVO);
}
