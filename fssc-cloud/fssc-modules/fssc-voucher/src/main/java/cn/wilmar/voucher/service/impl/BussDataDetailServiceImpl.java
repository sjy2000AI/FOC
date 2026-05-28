package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.BussDataDetail;
import cn.wilmar.voucher.mapper.BussDataDetailMapper;
import cn.wilmar.voucher.service.IBussDataDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BussDataDetailServiceImpl extends ServiceImpl<BussDataDetailMapper, BussDataDetail> implements IBussDataDetailService {
}
