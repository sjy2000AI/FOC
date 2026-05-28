package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.constant.JsonTypeConstants;
import cn.wilmar.work.domain.vo.JsonLogClearVO;
import cn.wilmar.work.util.EmptyUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.JsonLogMapper;
import cn.wilmar.work.domain.JsonLog;
import cn.wilmar.work.service.IJsonLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import springfox.documentation.spring.web.json.Json;

/**
 * 接口json日志记录Service业务层处理
 * 
 * @author kongjie
 * @date 2024-04-11
 */
@Service
public class JsonLogServiceImpl extends ServiceImpl<JsonLogMapper, JsonLog> implements IJsonLogService
{
    @Autowired
    private JsonLogMapper jsonLogMapper;

    private static final Logger log = LoggerFactory.getLogger(JsonLogServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 接口json日志记录主键
     * @return 接口json日志记录
     */
    @Slave
    @Override
    public JsonLog selectJsonLogById(String id) {
        LambdaQueryWrapper<JsonLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(JsonLog::getId, id)
            .orderByDesc(JsonLog::getCreateTime)
            .last("limit 1");
        return jsonLogMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public long selectJsonLogCount(JsonLog jsonLog) {
        return jsonLogMapper.selectJsonLogCount(jsonLog);
    }

    /**
     * 查询列表
     * 
     * @param jsonLog 接口json日志记录
     * @return 接口json日志记录
     */
    @Slave
    @Override
    public List<JsonLog> selectJsonLogList(JsonLog jsonLog) {
        //这里用MP的LambdaQueryWrapper来查询
        LambdaQueryWrapper<JsonLog> wrapper = new LambdaQueryWrapper<>();
//        wrapper
//                .like(EmptyUtil.isNotEmpty(jsonLog.getJsonType()), JsonLog::getJsonType, jsonLog.getJsonType())
//                .like(EmptyUtil.isNotEmpty(jsonLog.getDocumentNumber()), JsonLog::getDocumentNumber, jsonLog.getDocumentNumber())
//                .orderByDesc(JsonLog::getCreateTime)
//                ;
        List<JsonLog> jsonLogList = jsonLogMapper.selectJsonLogList(jsonLog);
        return jsonLogList;
    }

    /**
     * 新增
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    @Override
    public boolean insertJsonLog(JsonLog jsonLog) {
        jsonLog.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(jsonLog);
    }

    /**
     * 修改
     * 
     * @param jsonLog 接口json日志记录
     * @return 结果
     */
    @Override
    public boolean updateJsonLog(JsonLog jsonLog)
    {
        jsonLog.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(jsonLog);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的接口json日志记录主键
     * @return 结果
     */
    @Override
    public boolean deleteJsonLogByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 接口json日志记录主键
     * @return 结果
     */
    @Override
    public boolean deleteJsonLogById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importJsonLog(List<JsonLog> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            String errorMsg = "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
            log.error(errorMsg);
            return errorMsg;
        }
    }

    /**
     * 清理接口日志 注意：work_json_log表
     * @param jsonLogClearVO
     */
    @Override
    public int clearData(JsonLogClearVO jsonLogClearVO) {
        Integer clearMode = jsonLogClearVO.getClearMode();
        int num=0;
        switch(clearMode){
            // id范围清理
            case 0:
                if (jsonLogClearVO.getStartId() == null || jsonLogClearVO.getEndId()==null){
                    throw new ServiceException("ID范围清理模式下，开始ID和结束ID不可为空");
                }
                num = jsonLogMapper.clearByIdRange(jsonLogClearVO.getStartId(), jsonLogClearVO.getEndId());
                break;
            // 时间范围清理
            case 1:
                if (jsonLogClearVO.getStartDate() == null || jsonLogClearVO.getEndDate()==null){
                    throw new ServiceException("时间范围清理模式下，开始时间和结束时间不可为空");
                }
                num = jsonLogMapper.clearByDateRange(jsonLogClearVO.getStartDate(), jsonLogClearVO.getEndDate());
                break;
        }
        return num;
    }


}
