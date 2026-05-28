package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.mapper.DiffFormSpreadRppiMapper;
import cn.wilmar.acrc.service.IDiffFormSpreadRppiService;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author xinpu
 * @description 针对表【diff_form_spread_rppi(价差价策单信息)】的数据库操作Service实现
 * @createDate 2024-01-22 17:20:15
 */
@Service
public class DiffFormSpreadRppiServiceImpl extends ServiceImpl<DiffFormSpreadRppiMapper, DiffFormSpreadRppi>
        implements IDiffFormSpreadRppiService {

    @Override
    @Slave
    public List<DiffFormSpreadRppi> searchByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters) {
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormSpreadRppi> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormSpreadRppi.class);
        qw.eq(DiffFormSpreadRppi::getBusinessId, businessId).groupBy(DiffFormSpreadRppi::getId).orderByAsc(DiffFormSpreadRppi::getId);
        List<DiffFormSpreadRppi> output = list(qw);
        // 不再按金额分摊
        // output.forEach(item -> item.setAvailableAmount(item.getAmountSum().subtract(item.getSumUsedAmount())));
        return output;
    }

    @Override
    public boolean saveAndUpdateRppiData(List<DiffFormSpreadRppi> data) {
        return baseMapper.saveOrUpdateRppiBatch(data) > 0;
    }

    @Override
    public boolean addIgnoreRppiData(String businessId, List<MdmKmisPs> data) {
        // 数据转换
        List<DiffFormSpreadRppi> handleData = new ArrayList<>();
        data.forEach(item -> {
            DiffFormSpreadRppi rppiEntry = new DiffFormSpreadRppi();
            rppiEntry.setBusinessId(businessId);
            rppiEntry.setPriceNo(item.getAppNo());// 价策单号
            rppiEntry.setAmountSum(item.getBargainAmount());// 价策金额
            rppiEntry.setSumUsedAmount(item.getSumUsedAmount());// 已使用金额
            rppiEntry.setCreateAt(item.getStartDate());
            rppiEntry.setCloseAt(item.getEndDate());
            rppiEntry.setCust(item.getCust());
            rppiEntry.setCustTxt(item.getCustTxt());
            rppiEntry.setMatnr(item.getMatnr());
            rppiEntry.setMaktx(item.getMaktx());
            // rppiEntry.setProcUsedAmount(item);// 占用金额
            rppiEntry.setKaBasicBox(item.getKaBasicBox());// 基准KA价（箱）
            rppiEntry.setKaBasicBottle(item.getKaBasicBottle());// 基准KA价（瓶）
            rppiEntry.setKaSpecialBox(item.getKaSpecialBox());// 特供KA价（箱）
            rppiEntry.setKaSpecialBottle(item.getKaSpecialBottle());// 特供KA价（瓶）
            rppiEntry.setY601(item.getY601());// 分公司承担
            rppiEntry.setPsLimit(item.getPsLimit());// 限量
            rppiEntry.setCreateBy(item.getCreateBy());
            rppiEntry.setUpdateBy(item.getUpdateBy());
            handleData.add(rppiEntry);
        });
        return baseMapper.insertIgnoreRppiData(handleData) >= 0;
    }
}