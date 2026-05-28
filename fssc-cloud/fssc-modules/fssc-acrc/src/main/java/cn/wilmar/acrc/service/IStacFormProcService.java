package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.dto.StacResultMsg;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【stac_form_proc(按rv单生成的清账子流程信息)】的数据库操作Service
 * @createDate 2024-02-01 16:48:05
 */
public interface IStacFormProcService extends IService<StacFormProc> {

    /**
     * 按业务单号获取赊销客户应收清账流程信息
     * @param: businessId
     * @return:
     */
    StacFormProc queryStacFormById(String businessId);

    /**
     * 按子流程编号获取子流程信息，返回Map
     * @param: busIdList
     * @return:
     */
    Map<String, StacFormProc> querySubProcInfo(List<String> busIdList);

    /**
     * 按公司代码+银行流水号判断是否触发过子流程
     * @param: bukrs
     * @param: bankrefid
     * @return: emType S触发过主流程，E未触发过主流程，msg为主流程编号
     */
    StacResultMsg checkHasInProc(String bukrs, String bankrefid);

    /**
     * 按关联单号查询子流程的关联单信息
     * @param: stacRefIdList
     * @return:
     */
    Map<String, StacFormProc> queryStacRefId(List<String> stacRefIdList);

    /**
     * @MethodName: queryStacProcFromMaster
     * @Description: 从主库查询流程信息
     * @Author: yangmingrui
     * @Date: 2025/7/7 13:18
     * @param: businessId
     * @return: cn.wilmar.acrc.domain.StacFormProc
     */
    StacFormProc queryStacProcFromMaster(String businessId);
}
