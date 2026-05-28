package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head_txt_detail(提单抬头文本明细ZSGSD003)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoHeadTxtDetailService extends IService<MdmSapDelvoHeadTxtDetail> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增提单抬头文本明细
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:06
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoHeadTxtDetail> list);

    /**
     * @MethodName: getSapDelvoTxtDetail
     * @Description: 提单抬头文本明细
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:27
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>
     */
    List<MdmSapDelvoHeadTxtDetail> getSapDelvoHeadTxtDetail(MdmSapDelvoHeadTxtDetail filter);

    /**
     * @MethodName: getSapDelvoTxtDetailByVbelnList
     * @Description: 根据VbelnList查询提单抬头文本明细
     * @MethodName: getSapDelvoHeadTxtDetailByVbelnList
     * @Description: 根据List<String>查询提单抬头文本明细
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:27
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>
     */
    List<MdmSapDelvoHeadTxtDetail> getSapDelvoHeadTxtDetailByVbelnList(List<String> vbelnList);

    /**
     * @MethodName: delete
     * @Description: 删除提单抬头文本明细
     * @Author: yangmingrui
     * @Date: 2024/2/21 11:12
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
