package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoPart;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_part(提单交货单合作伙伴ZSGSD004)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoPartService extends IService<MdmSapDelvoPart> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增提单交货单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:04
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoPart> list);

    /**
     * @MethodName: getSapDelvoPart
     * @Description: 查询提单交货单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:45
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoPart>
     */
    List<MdmSapDelvoPart> getSapDelvoPart(MdmSapDelvoPart filter);

    /**
     * @MethodName: getSapDelvoPartByVbelnList
     * @Description: 根据提单号List查询提单交货单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024-4-14 12:04:24
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoPart>
     */
    List<MdmSapDelvoPart> getSapDelvoPartByVbelnList(List<String> vbelnList);

    /**
     * @MethodName: delete
     * @Description: 根据提单号删除提单交货单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:45
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @MethodName: updateDelFlag
     * @Description: 更新删除标记
     * @Author: yangmingrui
     * @Date: 2024/6/11 12:56
     * @param: delFlag
     * @param: list
     * @return: int
     */
    int updateDelFlag(int delFlag, List<MdmSapDelvoHead> list);

}
