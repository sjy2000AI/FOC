package cn.wilmar.train.service.impl;

import java.util.List;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.MaycurRecordMapper;
import cn.wilmar.train.domain.MaycurRecord;
import cn.wilmar.train.service.IMaycurRecordService;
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
 * 每刻日志Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-12-11
 */
@Service
@DS("maycur")
public class MaycurRecordServiceImpl extends ServiceImpl<MaycurRecordMapper, MaycurRecord> implements IMaycurRecordService
{
    @Autowired
    private MaycurRecordMapper maycurRecordMapper;


}
