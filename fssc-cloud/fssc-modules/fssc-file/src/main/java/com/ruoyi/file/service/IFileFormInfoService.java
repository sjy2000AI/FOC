package com.ruoyi.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.ruoyi.file.domain.vo.FileFormInfoVO;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【file_form_info】的数据库操作Service
 * @date 2024-03-25 15:24:33
 */
public interface IFileFormInfoService extends IService<FileFormInfo> {

    /**
     * 根据业务单号查询附件
     *
     * @param businessId 业务单号
     * @return: java.util.List<cn.wilmar.file.api.domain.FileFormInfo>
     * @author: zhanliangliang
     * @time: 2024/3/25 18:04
     */
    List<FileFormInfo> listByBusinessId(String businessId);

    /**
     * @MethodName: fuzzySearchByBizId
     * @Description: 根据业务单号模糊查询附件
     * @Author: yangmingrui
     * @Date: 2025/12/21 11:04
     * @param: businessId
     * @return: java.util.List<cn.wilmar.file.api.domain.FileFormInfo>
     */
    List<FileFormInfo> fuzzySearchByBizId(String businessId);


    /**
     * 根据查询条件查询附件
     *
     * @param fileFormInfoVO 查询条件
     * @return: java.util.List<cn.wilmar.file.api.domain.FileFormInfo>
     * @author: zhanliangliang
     * @time: 2024/3/28 9:09
     */
    List<FileFormInfo> listByCondition(FileFormInfoVO fileFormInfoVO);

    /**
     * 根据ID逻辑删除附件
     *
     * @param ids 附件id
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/25 15:39
     */
    boolean deleteByIdsLogical(Long[] ids);

    /**
     * 根据ID物料删除附件
     *
     * @param ids 附件id
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/25 15:39
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 查询单据附件数量
     *
     * @param businessId 单据号
     * @return: java.lang.Integer
     * @author: zhanliangliang
     * @time: 2024/10/25 14:49
     */
    Long countFile(String businessId);

    /**
     * @MethodName: getItemFileList
     * @Description: 获取表单行项目附件清单
     * @Author: yangmingrui
     * @Date: 2025/7/18 10:55
     * @param: businessId
     * @return: java.util.List<cn.wilmar.file.api.domain.FileFormInfo>
     */
    List<FileFormInfo> getItemFileList(String businessId);
}
