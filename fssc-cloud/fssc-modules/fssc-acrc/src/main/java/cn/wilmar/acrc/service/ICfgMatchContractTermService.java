package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgMatchContractTerm;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【cfg_match_contract_term(匹配合同条款配置表)】的数据库操作Service
* @createDate 2025-08-14 14:46:34
*/
public interface ICfgMatchContractTermService extends IService<CfgMatchContractTerm> {

    /**
     * @MethodName: queryMtchContract
     * @Description: 查询匹配合同条款配置表
     * @Author: yangmingrui
     * @Date: 2025/8/14 21:51
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgMatchContractTerm>
     *
     */
    List<CfgMatchContractTerm> queryMtchContract(CfgMatchContractTerm filter);

    /**
     * @MethodName: checkData
     * @Description: 校验数据
     * @Author: yangmingrui
     * @Date: 2025/8/14 21:53
     * @param: list
     * @return: java.lang.String
     *
     */
    String checkData(List<CfgMatchContractTerm> list);

}
