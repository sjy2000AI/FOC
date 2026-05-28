package cn.wilmar.work.service.impl;

import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.WorkDocumenMdataMapper;
import cn.wilmar.work.domain.WorkDocumenMdata;
import cn.wilmar.work.service.IWorkDocumenMdataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 单据类型主数据Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-25
 */
@Service
public class WorkDocumenMdataServiceImpl extends ServiceImpl<WorkDocumenMdataMapper, WorkDocumenMdata> implements IWorkDocumenMdataService
{
    @Autowired
    private WorkDocumenMdataMapper workDocumenMdataMapper;

    private static final Logger log = LoggerFactory.getLogger(WorkDocumenMdataServiceImpl.class);

    @Slave
    @Override
    public List<WorkDocumenMdata> listByDocumentTypeCodes(List<String> documentTypeCodes) {
        // list为空时，不允许in查询，直接返回空List
        if(CollUtil.isNotEmpty(documentTypeCodes)) {
            LambdaQueryWrapper<WorkDocumenMdata> mdataLambdaQueryWrapper = new LambdaQueryWrapper<WorkDocumenMdata>()
                    .in(WorkDocumenMdata::getDocumentTypeCode, documentTypeCodes);
            return super.list(mdataLambdaQueryWrapper);
        } else {
            return new ArrayList<>();
        }
    }

    /**
     * 根据id查询
     * 
     * @param id 单据类型主数据主键
     * @return 单据类型主数据
     */
    @Slave
    @Override
    public WorkDocumenMdata selectWorkDocumenMdataById(String id) {
        return workDocumenMdataMapper.selectById(id);
    }

    /**
     * 根据id查询
     *
     * @param id 单据类型主数据主键
     * @return 单据类型主数据
     */
    @Slave
    @Override
    public WorkDocumenMdata selectWorkDocumenMdataByCode(String documentTypeCode) {
        return workDocumenMdataMapper.selectWorkDocumenMdataByCode(documentTypeCode);
    }


    /**
     * 查询列表
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 单据类型主数据
     */
    @Slave
    @Override
    public List<WorkDocumenMdata> selectWorkDocumenMdataList(WorkDocumenMdata workDocumenMdata) {
        /**
         * TODO 这里待改
         * @author kongjie
         */
        return workDocumenMdataMapper.selectWorkDocumenMdataList(workDocumenMdata);
    }

    /**
     * 新增
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    @Override
    public boolean insertWorkDocumenMdata(WorkDocumenMdata workDocumenMdata) {
        workDocumenMdata.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workDocumenMdata);
    }

    /**
     * 修改
     * 
     * @param workDocumenMdata 单据类型主数据
     * @return 结果
     */
    @Override
    public boolean updateWorkDocumenMdata(WorkDocumenMdata workDocumenMdata)
    {
        workDocumenMdata.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(workDocumenMdata);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的单据类型主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkDocumenMdataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 单据类型主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteWorkDocumenMdataById(String id)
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
    public String importWorkDocumenMdata(List<WorkDocumenMdata> dataList, boolean updateSupport, String operName)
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

    @Slave
    @Override
    public String getEpmRawCode(String focCode) throws Exception{
        LambdaQueryWrapper<WorkDocumenMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkDocumenMdata::getDocumentTypeCode, focCode)
                .orderByDesc(BaseEntity::getCreateTime)
                .last("limit 1");
        WorkDocumenMdata mData = super.getOne(wrapper);
        if (mData != null) {
            return mData.getEpmTypeCode();
        }else{
            throw new ServiceException("FOC未找到对应单据类型编码");
        }
    }

    /**
     * 获取所有单据类型描述列表
     *
     * @return 单据类型描述列表
     */
    public List<String> getAllDocumentTypes() {
        // 使用MyBatis Plus QueryWrapper查询所有记录的document_type_desc字段
        QueryWrapper<WorkDocumenMdata> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("document_type_desc")
                .eq("is_deleted", 0);

        // 查询并返回去重后的document_type_desc列表
        return workDocumenMdataMapper.selectList(queryWrapper)
                .stream()
                .map(WorkDocumenMdata::getDocumentTypeDesc)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }



}
