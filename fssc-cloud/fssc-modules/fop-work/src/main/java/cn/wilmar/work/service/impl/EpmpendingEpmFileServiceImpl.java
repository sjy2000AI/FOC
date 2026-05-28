package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.EpmpendingEpmInfo;
import cn.wilmar.work.mapper.EpmpendingEpmFileMapper;
import cn.wilmar.work.service.IEpmpendingEpmFileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 任务池派单Service业务层处理
 *
 * @author kongjie
 * @date 2023-12-26
 */
@Service
public class EpmpendingEpmFileServiceImpl extends ServiceImpl<EpmpendingEpmFileMapper, EpmpendingEpmInfo> implements IEpmpendingEpmFileService
{
    @Autowired
    private EpmpendingEpmFileMapper epmpendingEpmFileMapper;

    @Override
    public List<EpmpendingEpmInfo>getFiles(String documentNumber, Integer pushTimes){
        return epmpendingEpmFileMapper.getFiles(documentNumber,pushTimes);
    }

}
