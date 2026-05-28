package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.QualitySamplingMdataMapper;
import cn.wilmar.work.domain.QualitySamplingMdata;
import cn.wilmar.work.service.IQualitySamplingMdataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 质量抽检主数据维护Service业务层处理
 * 
 * @author lujunda
 * @date 2026-02-24
 */
@Service
public class QualitySamplingMdataServiceImpl extends ServiceImpl<QualitySamplingMdataMapper, QualitySamplingMdata> implements IQualitySamplingMdataService
{
    @Autowired
    private QualitySamplingMdataMapper qualitySamplingMdataMapper;

    private static final Logger log = LoggerFactory.getLogger(QualitySamplingMdataServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 质量抽检主数据维护主键
     * @return 质量抽检主数据维护
     */
    @Slave
    @Override
    public QualitySamplingMdata selectQualitySamplingMdataById(String id) {
        LambdaQueryWrapper<QualitySamplingMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualitySamplingMdata::getId, id)
            .orderByDesc(QualitySamplingMdata::getCreateTime)
            .last("limit 1");
        return qualitySamplingMdataMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 质量抽检主数据维护
     */
    @Slave
    @Override
    public List<QualitySamplingMdata> selectQualitySamplingMdataList(QualitySamplingMdata qualitySamplingMdata) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<QualitySamplingMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(qualitySamplingMdata.getXxx()), QualitySamplingMdata::getXxx, qualitySamplingMdata.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return qualitySamplingMdataMapper.selectQualitySamplingMdataList(qualitySamplingMdata);
    }

    /**
     * 新增
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    @Override
    public boolean insertQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata) {
        qualitySamplingMdata.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingMdata);
    }

    /**
     * 修改
     * 
     * @param qualitySamplingMdata 质量抽检主数据维护
     * @return 结果
     */
    @Override
    public boolean updateQualitySamplingMdata(QualitySamplingMdata qualitySamplingMdata)
    {
        qualitySamplingMdata.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(qualitySamplingMdata);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量抽检主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingMdataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 质量抽检主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteQualitySamplingMdataById(String id)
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
    public String importQualitySamplingMdata(List<QualitySamplingMdata> dataList, boolean updateSupport, String operName)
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

    @Override
    public List<Map<String, Object>> listQualitySamplingMdataCategory() {
        // 查询未被删除的数据
        LambdaQueryWrapper<QualitySamplingMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualitySamplingMdata::getIsDeleted, 0); // 排除已删除的数据

        // 查询所有未删除的数据
        List<QualitySamplingMdata> allData = this.list(wrapper);

        // 按 project_category 分组，并组装成前端所需的格式
        return allData.stream()
                .collect(Collectors.groupingBy(
                        QualitySamplingMdata::getProjectCategory,
                        Collectors.mapping(
                                item -> Map.of("sampling_project_name", item.getSamplingProjectName()),
                                Collectors.toList()
                        )
                ))
                .entrySet()
                .stream()
                .map(entry -> Map.of(
                        "project_category", entry.getKey(),
                        "sampling_projects", entry.getValue()
                ))
                .collect(Collectors.toList());
    }


}
