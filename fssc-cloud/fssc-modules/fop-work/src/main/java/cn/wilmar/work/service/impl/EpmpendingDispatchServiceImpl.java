package cn.wilmar.work.service.impl;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.mapper.EpmpendingFlowMapper;
import cn.wilmar.work.mapper.EpmpendingMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.EpmpendingDispatchMapper;
import cn.wilmar.work.domain.EpmpendingDispatch;
import cn.wilmar.work.service.IEpmpendingDispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * EPM作业代办派单记录Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-10
 */
@Service
public class EpmpendingDispatchServiceImpl extends ServiceImpl<EpmpendingDispatchMapper, EpmpendingDispatch> implements IEpmpendingDispatchService
{
    @Autowired
    private EpmpendingDispatchMapper epmpendingDispatchMapper;

    @Autowired
    private EpmpendingFlowMapper flowMapper;

    @Autowired
    private EpmpendingMapper epmpendingMapper;

    private static final Logger log = LoggerFactory.getLogger(EpmpendingDispatchServiceImpl.class);

    /**
     * 查询EPM作业代办派单记录
     * 
     * @param id EPM作业代办派单记录主键
     * @return EPM作业代办派单记录
     */
    @Slave
    @Override
    public EpmpendingDispatch selectEpmpendingDispatchById(String id) {
        return epmpendingDispatchMapper.selectEpmpendingDispatchById(id);
    }

    @Slave
    @Override
    public long selectEpmpendingDispatchCount(EpmpendingDispatch epmpendingDispatch) {
        return epmpendingDispatchMapper.selectEpmpendingDispatchCount(epmpendingDispatch);
    }

    /**
     * 查询EPM作业代办派单记录列表
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return EPM作业代办派单记录
     */
    @Slave
    @Override
    public List<EpmpendingDispatch> selectEpmpendingDispatchList(EpmpendingDispatch epmpendingDispatch) {
        return epmpendingDispatchMapper.selectEpmpendingDispatchList(epmpendingDispatch);
    }

    /**
     * 新增EPM作业代办派单记录
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return 结果
     */
    @Override
    public int insertEpmpendingDispatch(EpmpendingDispatch epmpendingDispatch) {
        epmpendingDispatch.setCreateTime(DateUtils.getNowDate());
        return epmpendingDispatchMapper.insertEpmpendingDispatch(epmpendingDispatch);
    }

    /**
     * 修改EPM作业代办派单记录
     * 
     * @param epmpendingDispatch EPM作业代办派单记录
     * @return 结果
     */
    @Override
    public int updateEpmpendingDispatch(EpmpendingDispatch epmpendingDispatch)
    {
        epmpendingDispatch.setUpdateTime(DateUtils.getNowDate());
        return epmpendingDispatchMapper.updateEpmpendingDispatch(epmpendingDispatch);
    }

    /**
     * 批量删除EPM作业代办派单记录
     * 
     * @param ids 需要删除的EPM作业代办派单记录主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingDispatchByIds(String[] ids)
    {
        return epmpendingDispatchMapper.deleteEpmpendingDispatchByIds(ids);
    }

    /**
     * 删除EPM作业代办派单记录信息
     * 
     * @param id EPM作业代办派单记录主键
     * @return 结果
     */
    @Override
    public int deleteEpmpendingDispatchById(String id)
    {
        return epmpendingDispatchMapper.deleteEpmpendingDispatchById(id);
    }

    /**
     * 导入EPM作业代办派单记录数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importEpmpendingDispatch(List<EpmpendingDispatch> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public void dispatchFlow(Map paramMap) {
        epmpendingDispatchMapper.dispatchFlow(paramMap);
    }

    @Override
    public int dispatchFlowDocumentNumber(Map<String, Object> paramMap) {
        return epmpendingDispatchMapper.dispatchFlowDocumentNumber(paramMap);
    }

    @Override
    public void dispatchRemovePool(String docuMentListStr) {
        epmpendingDispatchMapper.dispatchRemovePool(docuMentListStr);
    }

    @Override
    public Boolean checkIfExistsInFlow(String documentNumber) {
        LambdaQueryWrapper<EpmpendingFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EpmpendingFlow::getDocumentNumber, documentNumber);
        return !flowMapper.selectList(wrapper).isEmpty();
    }

    @Override
    public int updateBillFlag(String documentNumber, String userCode) {
        return epmpendingDispatchMapper.updateBillFlag(documentNumber, userCode);
    }


}
