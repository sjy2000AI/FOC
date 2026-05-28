package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.MdmVendorBase;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.vo.MdmVendorDataVO;

import java.util.List;

public interface IMdmVendorBaseService extends IService<MdmVendorBase> {
    /**
     * 接收数据
     *
     * @param vendorDataVOList 供应商列表
     * @return 接收结果
     */
    boolean receive(List<MdmVendorDataVO> vendorDataVOList);
}
