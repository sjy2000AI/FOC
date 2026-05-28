package cn.wilmar.work.service.impl;

import java.util.List;

import cn.wilmar.work.domain.QualitySamplingFlaw;
import cn.wilmar.work.mapper.QualitySamplingFlawMapper;
import cn.wilmar.work.service.IQualitySamplingFlawService;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 抽检瑕疵生成Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-02-04
 */
@Service
public class QualitySamplingFlawServiceImpl extends ServiceImpl<QualitySamplingFlawMapper, QualitySamplingFlaw> implements IQualitySamplingFlawService
{
    @Autowired
    private QualitySamplingFlawMapper qualitySamplingFlawMapper;

    private static final Logger log = LoggerFactory.getLogger(QualitySamplingFlawServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 抽检瑕疵生成主键
     * @return 抽检瑕疵生成
     */
    @Slave
    @Override
    public QualitySamplingFlaw selectWorkQualitySamplingFlawById(String id) {
        LambdaQueryWrapper<QualitySamplingFlaw> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualitySamplingFlaw::getId, id)
            .orderByDesc(QualitySamplingFlaw::getCreateTime)
            .last("limit 1");
        return qualitySamplingFlawMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 抽检瑕疵生成
     */
    @Slave
    @Override
    public List<QualitySamplingFlaw> selectWorkQualitySamplingFlawList(QualitySamplingFlaw qualitySamplingFlaw) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<WorkQualitySamplingFlaw> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(workQualitySamplingFlaw.getXxx()), WorkQualitySamplingFlaw::getXxx, workQualitySamplingFlaw.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return qualitySamplingFlawMapper.selectWorkQualitySamplingFlawList(qualitySamplingFlaw);
    }

    /**
     * 新增
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    @Override
    public boolean insertWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw) {
        qualitySamplingFlaw.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingFlaw);
    }

    /**
     * 修改
     * 
     * @param qualitySamplingFlaw 抽检瑕疵生成
     * @return 结果
     */
    @Override
    public boolean updateWorkQualitySamplingFlaw(QualitySamplingFlaw qualitySamplingFlaw)
    {
        qualitySamplingFlaw.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingFlaw);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的抽检瑕疵生成主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkQualitySamplingFlawByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 抽检瑕疵生成主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkQualitySamplingFlawById(String id)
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
    public String importWorkQualitySamplingFlaw(List<QualitySamplingFlaw> dataList, boolean updateSupport, String operName)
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
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
