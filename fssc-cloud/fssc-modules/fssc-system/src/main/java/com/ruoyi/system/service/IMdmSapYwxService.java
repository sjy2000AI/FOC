package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapYwx;
import com.ruoyi.system.domain.vo.mdm.MuleResultYwxVO;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sap_ywx(记账用业务线)】的数据库操作Service
* @createDate 2024-03-14 18:36:52
*/
public interface IMdmSapYwxService extends IService<MdmSapYwx> {

    /**
     * 保存记账用业务线数据
     * @param list
     * @return
     */
    int insertBatch(List<MdmSapYwx> list);

    /**
     * 从缓存获取业务线数据
     * @return
     */
    List<MdmSapYwx> listAll();

    /**
     * xxlJob调用mule接口查询同步记账用业务线
     */
    MuleResultYwxVO synSapYwx();

}
