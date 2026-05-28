package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapEvaClassAccount;

import java.util.List;

public interface IMdmSapEvaClassAccountService extends IService<MdmSapEvaClassAccount> {
    /**
     * 接收数据
     *
     * @param data 数据
     * @return boolean
     */
    boolean receive(List<MdmSapEvaClassAccount> data);
}
