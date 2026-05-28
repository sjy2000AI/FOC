package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.BussDataFieldSet;
import cn.wilmar.voucher.mapper.BussDataFieldSetMapper;
import cn.wilmar.voucher.service.IBussDataFieldSetService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class BussDataFieldSetServiceImpl extends ServiceImpl<BussDataFieldSetMapper, BussDataFieldSet> implements IBussDataFieldSetService {
    /**
     * @see #selectList(BussDataFieldSet)
     */
    @Slave
    @Override
    public List<BussDataFieldSet> selectList(BussDataFieldSet bussDataFieldSet) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(bussDataFieldSet.getId()), BussDataFieldSet::getId, bussDataFieldSet.getId())
                .eq(Objects.nonNull(bussDataFieldSet.getFieldId()), BussDataFieldSet::getFieldId, bussDataFieldSet.getFieldId())
                .like(StringUtils.isNotBlank(bussDataFieldSet.getFieldName()), BussDataFieldSet::getFieldName, bussDataFieldSet.getFieldName())
                .like(StringUtils.isNotBlank(bussDataFieldSet.getFieldType()), BussDataFieldSet::getFieldType, bussDataFieldSet.getFieldType())
                .eq(Objects.nonNull(bussDataFieldSet.getFieldPosition()), BussDataFieldSet::getFieldPosition, bussDataFieldSet.getFieldPosition())
                .list();
    }

    /**
     * @see #selectByFieldId(String,String)
     */
    @Slave
    @Override
    public BussDataFieldSet selectByFieldId(String fieldId, String fieldPosition) {
        return this.lambdaQuery()
                .eq(BussDataFieldSet::getFieldId, fieldId)
                .eq(BussDataFieldSet::getFieldPosition, fieldPosition)
                .one();
    }
}
