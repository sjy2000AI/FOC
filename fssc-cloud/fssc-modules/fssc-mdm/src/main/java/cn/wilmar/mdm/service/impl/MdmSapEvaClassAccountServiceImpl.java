package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapEvaClassAccountMapper;
import cn.wilmar.mdm.service.IMdmSapEvaClassAccountService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.api.domain.MdmSapEvaClassAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MdmSapEvaClassAccountServiceImpl extends ServiceImpl<MdmSapEvaClassAccountMapper, MdmSapEvaClassAccount> implements IMdmSapEvaClassAccountService {
    /**
     * @see IMdmSapEvaClassAccountService#receive(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receive(List<MdmSapEvaClassAccount> data) {
        this.lambdaUpdate()
                .remove();
        return this.saveBatch(data);
    }
}
