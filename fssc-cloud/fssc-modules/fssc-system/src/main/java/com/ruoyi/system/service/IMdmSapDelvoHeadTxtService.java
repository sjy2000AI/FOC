package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head_txt(提单抬头文本ZSGSD002)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoHeadTxtService extends IService<MdmSapDelvoHeadTxt> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量新增或更新提单抬头文本
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:06
     * @param: list 待保存数据
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoHeadTxt> list);

    /**
     * @MethodName: getSapDelvoHeadTxt
     * @Description: 提单抬头文本
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:30
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt>
     */
    List<MdmSapDelvoHeadTxt> getSapDelvoHeadTxt(MdmSapDelvoHeadTxt filter);

    /**
     * @MethodName: getSapDelvoHeadTxtByVbelnList
     * @Description: 根据List<String>查询提单抬头文本
     * @MethodName: getSapDelvoHeadTxtByVbelnList
     * @Description: 根据提单号List查询提单抬头文本
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:30
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt>
     */
    List<MdmSapDelvoHeadTxt> getSapDelvoHeadTxtByVbelnList(List<String> vbelnList);

    /**
     * @MethodName: delete
     * @Description: 删除提单抬头文本
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:20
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
