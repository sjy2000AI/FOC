package cn.wilmar.work.service;

import cn.wilmar.work.domain.EpmpendingEpmInfo;
import cn.wilmar.work.domain.Epmpendinginfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 任务池派单Service接口
 * 
 * @author kongjie
 * @date 2023-12-26
 */
public interface IEpmpendingEpmFileService extends IService<EpmpendingEpmInfo>
{


    List<EpmpendingEpmInfo>getFiles(String documentNumber, Integer pushTimes);
}
