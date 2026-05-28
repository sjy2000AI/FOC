package cn.wilmar.train.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.TrainTutorMapper;
import cn.wilmar.train.domain.TrainTutor;
import cn.wilmar.train.service.ITrainTutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 带教管理Service业务层处理
 *
 * @author shijunyi
 * @date 2024-02-03
 */
@Service
public class TrainTutorServiceImpl extends ServiceImpl<TrainTutorMapper, TrainTutor> implements ITrainTutorService
{
    @Autowired
    private TrainTutorMapper trainTutorMapper;

    private static final Logger log = LoggerFactory.getLogger(TrainTutorServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 带教管理主键
     * @return 带教管理
     */
    @Slave
    @Override
    public TrainTutor selectTrainTutorById(Long id) {
        return trainTutorMapper.selectById(id);
    }

    /**
     * 查询列表
     *
     * @param trainTutor 带教管理
     * @return 带教管理
     */
    @Slave
    @Override
    public List<TrainTutor> selectTrainTutorList(TrainTutor trainTutor) {
        /**
         * TODO 这里待改
         * @author kongjie
         */
        return trainTutorMapper.selectTrainTutorList(trainTutor);
    }

    /**
     * 新增
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    @Override
    public boolean insertTrainTutor(TrainTutor trainTutor) {
        trainTutor.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainTutor);
    }

    /**
     * 修改
     *
     * @param trainTutor 带教管理
     * @return 结果
     */
    @Override
    public boolean updateTrainTutor(TrainTutor trainTutor)
    {
        trainTutor.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(trainTutor);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的带教管理主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainTutorByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 带教管理主键
     * @return 结果
     */
    @Override
    public boolean deleteTrainTutorById(Long id)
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
    public String importTrainTutor(List<TrainTutor> dataList, boolean updateSupport, String operName)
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
