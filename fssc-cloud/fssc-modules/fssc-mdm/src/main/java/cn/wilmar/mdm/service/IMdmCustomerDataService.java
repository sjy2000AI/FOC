package cn.wilmar.mdm.service;

import com.ruoyi.system.api.domain.MdmCustomerBasic;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据服务
 * @date 2024/1/18 16:39
 */
public interface IMdmCustomerDataService {

    /**
     * 接收并保存客户主数据
     *
     * @param customerDataList 客户主数据信息
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/1/18 16:41
     */
    boolean receiveCustomerData(List<MdmCustomerBasic> customerDataList);
}
