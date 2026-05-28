package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.RelateReturnData;
import cn.wilmar.acrc.domain.vo.RelateReturnFilterVO;
import cn.wilmar.acrc.domain.vo.RelateReturnResultVO;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IRelateReturnService
 * @Description: 关联返还服务
 * @Author: yangmingrui
 * @CreateAt: 2025-08-26 21:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-26 21:31
 * @Comments: 关联返还服务
 * @version: V1.0
 */
public interface IRelateReturnService {

    /**
     * @MethodName: getRelateReturnList
     * @Description: 查询关联返还数据
     * @Author: yangmingrui
     * @Date: 2025/8/26 21:33
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO>
     */
    List<RelateReturnData> getRelateReturnList(RelateReturnFilterVO filter);

    /**
     * @MethodName: getCcp3RelatedReturnData
     * @Description: 查询3.0关联返还数据
     * @Author: yangmingrui
     * @Date: 2025/8/26 21:33
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.Fssc2RelatedReturnDataDTO>
     */
    Fssc2RelatedReturnDataDTO getCcp3RelatedReturnData(BaseBatchVO filter);

    /**
     * @MethodName: saveRelateReturnData
     * @Description: 保存关联返还数据
     * @Author: yangmingrui
     * @Date: 2025-12-11 16:23:49
     * @param: data
     * @return: boolean
     */
    boolean saveRelateReturnData(RelateReturnResultVO data);

}
