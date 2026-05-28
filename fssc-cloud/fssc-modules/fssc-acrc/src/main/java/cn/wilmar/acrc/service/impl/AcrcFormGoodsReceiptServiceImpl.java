package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormGoodsReceipt;
import cn.wilmar.acrc.service.IAcrcFormGoodsReceiptService;
import cn.wilmar.acrc.mapper.AcrcFormGoodsReceiptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_goods_receipt(云砺财务基础数据-收货单)】的数据库操作Service实现
* @createDate 2024-08-20 22:10:20
*/
@Service
public class AcrcFormGoodsReceiptServiceImpl extends ServiceImpl<AcrcFormGoodsReceiptMapper, AcrcFormGoodsReceipt>
    implements IAcrcFormGoodsReceiptService {

    private final AcrcFormGoodsReceiptMapper goodsReceiptMapper;

    @Autowired
    public AcrcFormGoodsReceiptServiceImpl(
            AcrcFormGoodsReceiptMapper goodsReceiptMapper){
        this.goodsReceiptMapper = goodsReceiptMapper;
    }

    @Override
    public int coverData(List<AcrcFormGoodsReceipt> list) {
        return goodsReceiptMapper.coverData(list);
    }
}




