package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.DocumenBusinesstype;
import cn.wilmar.work.mapper.DocumenBusinesstypeMapper;
import cn.wilmar.work.service.IDocumenBusinesstypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 业务类型主数据维护Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
@Service
public class DocumenBusinesstypeServiceImpl extends ServiceImpl<DocumenBusinesstypeMapper, DocumenBusinesstype> implements IDocumenBusinesstypeService
{
    @Autowired
    private DocumenBusinesstypeMapper documenBusinesstypeMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumenBusinesstypeServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 业务类型主数据维护主键
     * @return 业务类型主数据维护
     */
    @Slave
    @Override
    public DocumenBusinesstype selectDocumenBusinesstypeById(String id) {
        LambdaQueryWrapper<DocumenBusinesstype> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenBusinesstype::getId, id)
            .orderByDesc(DocumenBusinesstype::getCreateTime)
            .last("limit 1");
        return documenBusinesstypeMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public DocumenBusinesstype selectDocumenBusinesstypeByTypeNo(String type) {
        LambdaQueryWrapper<DocumenBusinesstype> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenBusinesstype::getBusinesstypeName, type)
                .eq(DocumenBusinesstype::getIsDeleted,0)
                .orderByDesc(DocumenBusinesstype::getCreateTime)
                .last("limit 1");
        return documenBusinesstypeMapper.selectOne(wrapper);
    }

    /**
     * 根据type查询
     *
     * @param type 业务类型主数据维护主键
     * @return 业务类型主数据维护
     */
    @Slave
    @Override
    public DocumenBusinesstype selectDocumenBusinesstypeByType(String type,String dept) {
        LambdaQueryWrapper<DocumenBusinesstype> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenBusinesstype::getBusinesstypeName, type)
                .eq(DocumenBusinesstype::getIsDeleted,0)
                .eq(DocumenBusinesstype::getDept,dept)
                .orderByDesc(DocumenBusinesstype::getCreateTime)
                .last("limit 1");
        return documenBusinesstypeMapper.selectOne(wrapper);
    }




    /**
     * 查询列表
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 业务类型主数据维护
     */
    @Slave
    @Override
    public List<DocumenBusinesstype> selectDocumenBusinesstypeList(DocumenBusinesstype documenBusinesstype) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<DocumenBusinesstype> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(documenBusinesstype.getXxx()), DocumenBusinesstype::getXxx, documenBusinesstype.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return documenBusinesstypeMapper.selectDocumenBusinesstypeList(documenBusinesstype);
    }

    /**
     * 新增
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    @Override
    public boolean insertDocumenBusinesstype(DocumenBusinesstype documenBusinesstype) {
        documenBusinesstype.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenBusinesstype);
    }

    /**
     * 修改
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    @Override
    public boolean updateDocumenBusinesstype(DocumenBusinesstype documenBusinesstype)
    {
        documenBusinesstype.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenBusinesstype);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的业务类型主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenBusinesstypeByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 业务类型主数据维护主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenBusinesstypeById(String id)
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
    public String importDocumenBusinesstype(List<DocumenBusinesstype> dataList, boolean updateSupport, String operName)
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
    public List<DocumenBusinesstype> selectAllBu()
    {
        return documenBusinesstypeMapper.selectAllBu();
    }
}
