package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormReturnOrderItem;
import cn.wilmar.acrc.service.IAcrcFormReturnOrderItemService;
import cn.wilmar.acrc.mapper.AcrcFormReturnOrderItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_return_order_item(云砺财务基础数据-退货单子表)】的数据库操作Service实现
* @createDate 2024-08-20 22:11:11
*/
@Service
public class AcrcFormReturnOrderItemServiceImpl extends ServiceImpl<AcrcFormReturnOrderItemMapper, AcrcFormReturnOrderItem>
    implements IAcrcFormReturnOrderItemService {

    private final AcrcFormReturnOrderItemMapper returnOrderItemMapper;

    @Autowired
    public AcrcFormReturnOrderItemServiceImpl(AcrcFormReturnOrderItemMapper returnOrderItemMapper) {
        this.returnOrderItemMapper = returnOrderItemMapper;
    }

    @Override
    public int coverData(List<AcrcFormReturnOrderItem> list) {
        return returnOrderItemMapper.coverData(list);
    }
}




