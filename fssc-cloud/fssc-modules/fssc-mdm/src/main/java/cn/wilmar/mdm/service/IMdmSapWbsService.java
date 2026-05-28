package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapWbs;

import java.util.List;

public interface IMdmSapWbsService extends IService<MdmSapWbs> {
    /**
     * 从sap获取wbs主数据
     *
     * @param start 开始日期
     * @param end   截止日期
     * @return List
     */
    List<MdmSapWbs> getMdmSapWbsFromSap(String start, String end);

    /**
     * 接收wbs主数据
     *
     * @param mdmSapWbsList wbs主数据
     * @return boolean
     */
    boolean receiveSapWbsData(List<MdmSapWbs> mdmSapWbsList);
}
