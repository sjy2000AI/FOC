package cn.wilmar.work.mapper;

import cn.wilmar.work.domain.Epmpendinginfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 任务池派单Mapper接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface EpmpendingInfoMapper extends BaseMapper<Epmpendinginfo>
{

    List<Epmpendinginfo> getFiles(String documentNumber);

    void delFile(String id);

    void addFile(Epmpendinginfo epmpendinginfo);
}
