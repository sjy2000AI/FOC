package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItemTxt;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_item_txt(提单项目文本ZSGSD006)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoItemTxtService extends IService<MdmSapDelvoItemTxt> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量新增或更新提单项目文本
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:04
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoItemTxt> list);

    /**
     * @MethodName: getSapDelvoItemTxt
     * @Description: 查询提单项目文本
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:41
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItemTxt>
     */
    List<MdmSapDelvoItemTxt> getSapDelvoItemTxt(MdmSapDelvoItemTxt filter);

    /**
     * @MethodName: getSapDelvoItemTxtByVbelnList
     * @Description: 根据VbelnList查询提单项目文本/**
     * @MethodName: getSapDelvoItemTxtByVbelnList
     * @Description: 根据提单号List查询提单项目文本
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:41
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItemTxt>
     */
    List<MdmSapDelvoItemTxt> getSapDelvoItemTxtByVbelnList(List<String> vbelnList);

    /**
     * @MethodName: delete
     * @Description: 删除提单项目文本
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:24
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
