package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.Epmpendinginfo;
import cn.wilmar.work.mapper.EpmpendingInfoMapper;
import cn.wilmar.work.service.IEpmpendingInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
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
public class EpmpendingInfoServiceImpl extends ServiceImpl<EpmpendingInfoMapper, Epmpendinginfo> implements IEpmpendingInfoService
{
    @Autowired
    private EpmpendingInfoMapper epmpendingInfoMapper;

    @Override
    public List<Epmpendinginfo>getFiles(String documentNumber){
        return epmpendingInfoMapper.getFiles(documentNumber);
    }

    @Override
    public void delFile(String id) {
        epmpendingInfoMapper.delFile(id);
    }

    @Override
    public void addFile(List<Epmpendinginfo> epmpendinginfos) {
        for (Epmpendinginfo epmpendinginfo : epmpendinginfos) {
            epmpendinginfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            epmpendingInfoMapper.addFile(epmpendinginfo);
        }
    }
}
