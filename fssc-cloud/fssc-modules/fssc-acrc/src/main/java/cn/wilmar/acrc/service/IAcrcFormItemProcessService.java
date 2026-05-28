package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormItemProcess;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_item_process(对账平台-行项目流程信息)】的数据库操作Service
 * @createDate 2023-12-29 13:08:50
 */
public interface IAcrcFormItemProcessService extends IService<AcrcFormItemProcess> {

    /**
     * @MethodName: getItemProcess
     * @Description: 获取行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 13:11
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormItemProcess>
     */
    List<AcrcFormItemProcess> getItemProcess(AcrcFormItemProcess filter);

    /**
     * @MethodName: getItemProcessFromMaster
     * @Description: 获取行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2023/12/29 13:11
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormItemProcess>
     */
    List<AcrcFormItemProcess> getItemProcessFromMaster(AcrcFormItemProcess filter);

    /**
     * @MethodName: getItemProcByList
     * @Description: 获取行项目子流程信息
     * @Author: yangmingrui
     * @Date: 2024/1/16 12:44
     * @param: batchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormItemProcess>
     */
    List<AcrcFormItemProcess> getItemProcByList(List<String> batchNoList);

    /**
     * @MethodName: initItemProcMap
     * @Description: 获取对账批次子流程信息
     * @Author: yangmingrui
     * @Date: 2024/1/22 21:56
     * @param: batchNo
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> initItemProcMap(String batchNo);

    /**
     * @MethodName: delteItemProc
     * @Description: 根据批次号和业务单号删除行项目流程信息
     * @Author: yangmingrui
     * @Date: 2024/4/25 13:35
     * @param: batchNo
     * @param: businessId
     * @return: int
     */
    int delteItemProc(String batchNo, String businessId);

    /**
     * @MethodName: coverItemProcData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/15 15:20
     * @param: list
     * @return: int
     */
    int coverItemProcData(List<AcrcFormItemProcess> list);


}
