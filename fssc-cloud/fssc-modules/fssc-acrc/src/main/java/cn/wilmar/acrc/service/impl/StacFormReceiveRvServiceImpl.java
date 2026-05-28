package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.StacFormReceiveRv;
import cn.wilmar.acrc.domain.StacFormReceiveRvHis;
import cn.wilmar.acrc.domain.rfc.StacReceiveRv;
import cn.wilmar.acrc.mapper.StacFormReceiveRvMapper;
import cn.wilmar.acrc.service.IStacFormReceiveRvHisService;
import cn.wilmar.acrc.service.IStacFormReceiveRvService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_receive_rv(sap推送过来的rv单信息)】的数据库操作Service实现
* @createDate 2024-02-01 16:47:36
*/
@Slf4j
@Service
public class StacFormReceiveRvServiceImpl extends ServiceImpl<StacFormReceiveRvMapper, StacFormReceiveRv>
    implements IStacFormReceiveRvService {

    private final IStacFormReceiveRvHisService hisService;
    @Autowired
    public StacFormReceiveRvServiceImpl(IStacFormReceiveRvHisService hisService){
        this.hisService = hisService;
    }

    @Override
    public BigDecimal getTotalAmount(String bankrefid) {
        List<StacFormReceiveRv> list = super.list(new LambdaQueryWrapper<StacFormReceiveRv>()
                .eq(StacFormReceiveRv::getBankrefid, bankrefid)
                .select(StacFormReceiveRv::getWrbtrRv));
        if(CollUtil.isNotEmpty(list)){
            return list.stream().map(item -> NumberUtil.nullToZero(item.getWrbtrRv())).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        return new BigDecimal("-1");
    }

    @Override
    public boolean checkValid(StacReceiveRv rvInfo) {
        if(ObjectUtil.isEmpty(rvInfo)){
            return true;
        }
        List<String> list = Arrays.asList(rvInfo.getUname(),
                rvInfo.getBankrefid(), rvInfo.getVkorg(), rvInfo.getKunnr(),
                rvInfo.getKkber(), rvInfo.getBelnr());
        return list.stream().anyMatch(StringUtils::isEmpty)
                || ObjectUtil.isEmpty(rvInfo.getBudat());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveRvBack(String bankrefid, String businessId) {
        log.info("开始处理将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{}", bankrefid, businessId);
        if(StringUtils.isEmpty(bankrefid)){
            //银行流水号为空时，直接返回
            return ;
        }
        List<StacFormReceiveRv> list = super.list(new LambdaQueryWrapper<StacFormReceiveRv>().eq(StacFormReceiveRv::getBankrefid, bankrefid));
        if(CollUtil.isEmpty(list)){
            //如果按银行流水号查询数据为空时，直接返回
            log.info("开始处理将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{},按银行流水号查询数据为空", bankrefid, businessId);
            return ;
        }
        List<StacFormReceiveRvHis> hisList = new ArrayList<>();
        list.forEach(item->{
            item.setBusinessId(businessId);
            StacFormReceiveRvHis rvHis = new StacFormReceiveRvHis();
            BeanUtil.copyProperties(item, rvHis);
            rvHis.setId(null);
            hisList.add(rvHis);
        });
        //如果业务单号不为空，则将业务单号更新到接收RV单数据表
        if(StringUtils.isNotEmpty(businessId)){
            super.updateBatchById(list);
        }
        //保存历史数据
        hisService.saveBatch(hisList);
        //删除接收表的数据
        super.remove(new LambdaQueryWrapper<StacFormReceiveRv>().eq(StacFormReceiveRv::getBankrefid, bankrefid));
        log.info("结束处理将接收到的RV单信息迁移到备份表：银行流水：{}，单据号：{}", bankrefid, businessId);
    }


}




