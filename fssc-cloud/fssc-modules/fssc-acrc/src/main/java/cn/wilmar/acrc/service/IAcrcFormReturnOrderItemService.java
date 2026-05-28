package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormReturnOrderItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_return_order_item(云砺财务基础数据-退货单子表)】的数据库操作Service
* @createDate 2024-08-20 22:11:11
*/
public interface IAcrcFormReturnOrderItemService extends IService<AcrcFormReturnOrderItem> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 13:53
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormReturnOrderItem> list);

}
