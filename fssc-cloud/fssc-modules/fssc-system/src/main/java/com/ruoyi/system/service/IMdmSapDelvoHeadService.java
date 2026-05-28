package com.ruoyi.system.service;

import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_delvo_head(提单抬头ZSGSD001)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapDelvoHeadService extends IService<MdmSapDelvoHead> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 10:07
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapDelvoHead> list);

    /**
     * @MethodName: getSapDelvoHead
     * @Description: 获取sap提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 17:17
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHead>
     */
    List<MdmSapDelvoHead> getSapDelvoHead(MdmSapDelvoHead filter);

    /**
     * @MethodName: delete
     * @Description: 删除提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 11:05
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @Description 查询提单号理货状态相关字段
     * @param vbelnList
     * @return java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHead>
     * @Author xinpu
     * @Date 2024-03-24 13:21
     */
    List<MdmSapDelvoHead> getSapDelvoPgiStatus(@NotEmpty List<String> vbelnList);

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
     * @MethodName: queryAcctDelvo
     * @Description: 查询待对账提单信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 16:46
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> queryAcctDelvo(AcctFilterVO filter);

    /**
     * @MethodName: getSapDelvoHeadByVbelnList
     * @Description: 根据提单号查询提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 16:48
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHead>
     */
    List<MdmSapDelvoHead> getSapDelvoHeadByVbelnList(List<String> vbelnList);

    /**
     * 查询提单抬头列表（仅按提单号筛选）
     *
     * @param vbeln 提单号
     * @return 数据列表
     */
    List<MdmSapDelvoHead> selectPageList(String vbeln);

}
