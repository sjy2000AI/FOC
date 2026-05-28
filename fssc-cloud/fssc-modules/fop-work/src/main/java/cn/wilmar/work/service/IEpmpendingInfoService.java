package cn.wilmar.work.service;

import cn.wilmar.work.domain.Epmpendinginfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 任务池派单Service接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface IEpmpendingInfoService extends IService<Epmpendinginfo>
{

    List<Epmpendinginfo> getFiles(String documentNumber );

    void delFile(String id);

    void addFile(List<Epmpendinginfo> epmpendinginfos);
}
