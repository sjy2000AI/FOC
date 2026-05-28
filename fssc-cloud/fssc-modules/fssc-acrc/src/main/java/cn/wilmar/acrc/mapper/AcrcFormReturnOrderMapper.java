package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormReturnOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_return_order(云砺财务基础数据-退货单)】的数据库操作Mapper
* @createDate 2024-08-20 22:11:11
* @Entity cn.wilmar.acrc.domain.AcrcFormReturnOrder
*/
public interface AcrcFormReturnOrderMapper extends BaseMapper<AcrcFormReturnOrder> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 13:29
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormReturnOrder> list);

}




