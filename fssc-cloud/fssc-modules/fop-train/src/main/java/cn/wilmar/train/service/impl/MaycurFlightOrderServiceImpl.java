package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.MaycurFlightOrderDetail;
import cn.wilmar.train.mapper.MaycurFlightOrderMapper;
import cn.wilmar.train.service.MaycurFlightOrderDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


@Service
public class MaycurFlightOrderServiceImpl
        extends ServiceImpl<MaycurFlightOrderMapper, MaycurFlightOrderDetail> implements MaycurFlightOrderDetailService
{

}
