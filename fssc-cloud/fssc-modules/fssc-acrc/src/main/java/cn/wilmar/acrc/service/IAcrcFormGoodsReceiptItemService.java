package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormGoodsReceiptItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_goods_receipt_item(云砺财务基础数据-收货单子表)】的数据库操作Service
* @createDate 2024-08-20 22:10:20
*/
public interface IAcrcFormGoodsReceiptItemService extends IService<AcrcFormGoodsReceiptItem> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 13:21
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormGoodsReceiptItem> list);


}
