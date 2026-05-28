package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_order_channel(订单渠道-价格组(客户))】的数据库操作Service
 * @createDate 2025-02-20 18:19:26
 */
public interface IMdmSapOrderChannelService extends IService<MdmSapOrderChannel> {

    /**
     * @MethodName: listAll
     * @Description: 查询所有订单渠道数据
     * @Author: yangmingrui
     * @Date: 2025/2/20 18:32
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapOrderChannel>
     */
    List<MdmSapOrderChannel> listAll();

    /**
     * @MethodName: saveBatch
     * @Description: 批量保存订单渠道数据
     * @Author: yangmingrui
     * @Date: 2025-8-7 14:58:11
     * @param list
     * @return: void
     */
    void saveBatch(List<MdmSapOrderChannel> list);

}
