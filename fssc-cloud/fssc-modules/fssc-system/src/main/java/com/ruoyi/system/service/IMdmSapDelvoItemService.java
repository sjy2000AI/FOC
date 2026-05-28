package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_item(提单项目ZSGSD005)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoItemService extends IService<MdmSapDelvoItem> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增提单项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:05
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoItem> list);

    /**
     * @MethodName: getSapDelvoItem
     * @Description: 查询提单项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:33
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> getSapDelvoItem(MdmSapDelvoItem filter);

    /**
     * @MethodName: getSapDelvoItemBySpartList
     * @Description: 根据SpartList查询提单项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:33
     * @param: spartList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> getSapDelvoItemBySpartList(List<String> spartList);

    /**
     * @MethodName: getSapDelvoItemByVbelnList
     * @Description: 根据提单号列表查询提单项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/9 17:57
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> getSapDelvoItemByVbelnList(List<String> vbelnList);

    /**
     * @MethodName: delete
     * @Description: 删除提单项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:22
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @MethodName: getZdfDelvoItem
     * @Description: 获取提单zdf信息
     * @Author: yangmingrui
     * @Date: 2024/4/22 21:08
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> getZdfDelvoItem(List<String> vbelnList);

    /**
     * @MethodName: getDelvoItemForAcct
     * @Description: 对账平台查询提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/7 13:21
     * @param: spartList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> getDelvoItemForAcct(List<String> spartList);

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

    /**
     * 根据提单号查询项目列表
     *
     * @param vbeln 提单号
     * @return 提单项目列表（可能包含多个项目）
     */
    List<MdmSapDelvoItem> selectByVbeln(String vbeln);
}