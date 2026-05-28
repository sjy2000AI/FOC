package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.dto.AcrcFormDiscountFeeDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_discount_fee(客户数据-折让费用)】的数据库操作Service
 * @createDate 2023-12-25 16:39:25
 */
public interface IAcrcFormDiscountFeeService extends IService<AcrcFormDiscountFee> {

    /**
     * @MethodName: getDiscountFeeData
     * @Description: 查询客户折让费用信息
     * @Author: yangmingrui
     * @Date: 2023/12/27 9:07
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormDiscountFee>
     */
    List<AcrcFormDiscountFee> getDiscountFeeData(AcrcFormDiscountFee filter);

    /**
     * @MethodName: updateBatch
     * @Description: 更新折让费用数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:13
     * @param: list
     * @return: int
     */
    int updateBatch(List<AcrcFormDiscountFee> list);

    /**
     * @MethodName: updateAcctFlag
     * @Description: 更新是否对账标记
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:08
     * @param: isAcct
     * @param: list
     * @return: int
     */
    int updateAcctFlag(int isAcct, List<AcrcFormMarketData> list);

    /**
     * @MethodName: getListByUuid
     * @Description: 根据uuid获取客户折让费用信息
     * @Author: yangmingrui
     * @Date: 2024/6/17 10:03
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormDiscountFee>
     */
    List<AcrcFormDiscountFee> getListByUuid(List<String> list);

    /**
     * @MethodName: genCustUploadData
     * @Description: 生成客户上传数据
     * @Author: yangmingrui
     * @Date: 2024-12-10 15:21:53
     * @param: acrcRuleForm
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormDiscountFeeDTO>
     */
    List<AcrcFormDiscountFeeDTO> genCustUploadData(boolean ruleExists, AcrcRuleForm acrcRuleForm);


    /**
     * @MethodName: checkUploadCustData
     * @Description: 校验上传的折让费用数据
     * @Author: yangmingrui
     * @Date: 2024/12/11 20:40
     * @param: acrcRuleForm
     * @param: list
     * @return: cn.wilmar.acrc.domain.rfc.ReturnMsg
     */
    ReturnMsg checkUploadCustData(AcrcRuleForm acrcRuleForm, List<AcrcFormDiscountFeeDTO> list);

    /**
     * @MethodName: convertUploadData
     * @Description: 将客户数据上传excel中的数据转换为折让费用数据
     * @Author: yangmingrui
     * @Date: 2024/12/15 20:51
     * @param: dataVOList
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormDiscountFee>
     */
    List<AcrcFormDiscountFee> convertUploadData(AcrcRuleForm acrcRuleForm, List<AcrcFormDiscountFeeDTO> dataVOList);

    /**
     * @MethodName: getMergeDetailByBatchNo
     * @Description: 根据批次号获取合并详情
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:08
     * @param: batchNo
     * @return: List<AcrcFormDiscountFee>
     */
    List<AcrcFormDiscountFee> getMergeDetailByBatchNo(@Param("batchNo") String batchNo);
}
