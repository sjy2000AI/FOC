package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormGoodsReceiptItem;
import cn.wilmar.acrc.service.IAcrcFormGoodsReceiptItemService;
import cn.wilmar.acrc.mapper.AcrcFormGoodsReceiptItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_goods_receipt_item(云砺财务基础数据-收货单子表)】的数据库操作Service实现
* @createDate 2024-08-20 22:10:20
*/
@Service
public class AcrcFormGoodsReceiptItemServiceImpl extends ServiceImpl<AcrcFormGoodsReceiptItemMapper, AcrcFormGoodsReceiptItem>
    implements IAcrcFormGoodsReceiptItemService {

    private final AcrcFormGoodsReceiptItemMapper goodsReceiptItemMapper;

    @Autowired
    public AcrcFormGoodsReceiptItemServiceImpl(AcrcFormGoodsReceiptItemMapper goodsReceiptItemMapper) {
        this.goodsReceiptItemMapper = goodsReceiptItemMapper;
    }

    @Override
    public int coverData(List<AcrcFormGoodsReceiptItem> list) {
        return goodsReceiptItemMapper.coverData(list);
    }
}




