package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormGoodsReceiptItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_goods_receipt_item(云砺财务基础数据-收货单子表)】的数据库操作Mapper
* @createDate 2024-08-20 22:10:20
* @Entity cn.wilmar.acrc.domain.AcrcFormGoodsReceiptItem
*/
public interface AcrcFormGoodsReceiptItemMapper extends BaseMapper<AcrcFormGoodsReceiptItem> {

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




