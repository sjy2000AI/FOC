package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherDimension;
import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import cn.wilmar.voucher.domain.VoucherDimensionDetail;
import cn.wilmar.voucher.dto.CodeName;
import cn.wilmar.voucher.enums.YesOrNoEnum;
import cn.wilmar.voucher.mapper.VoucherDimensionMapper;
import cn.wilmar.voucher.service.IVoucherDimensionAttrService;
import cn.wilmar.voucher.service.IVoucherDimensionDetailService;
import cn.wilmar.voucher.service.IVoucherDimensionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VoucherDimensionServiceImpl extends ServiceImpl<VoucherDimensionMapper, VoucherDimension> implements IVoucherDimensionService {
    /**
     * 凭证维度属性Service
     */
    private final IVoucherDimensionAttrService voucherDimensionAttrService;
    /**
     * 凭证明细Service
     */
    private final IVoucherDimensionDetailService voucherDimensionDetailService;

    @Autowired
    public VoucherDimensionServiceImpl(IVoucherDimensionAttrService voucherDimensionAttrService, IVoucherDimensionDetailService voucherDimensionDetailService) {
        this.voucherDimensionAttrService = voucherDimensionAttrService;
        this.voucherDimensionDetailService = voucherDimensionDetailService;
    }

    /**
     * @see #add(VoucherDimension)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(VoucherDimension voucherDimension) {
        this.checkUnique(voucherDimension);
        boolean success = this.saveOrUpdate(voucherDimension);
        List<VoucherDimensionAttr> voucherDimensionAttrList = voucherDimension.getVoucherDimensionAttrList();
        if (!CollectionUtils.isEmpty(voucherDimensionAttrList)) {
            voucherDimensionAttrList.forEach(voucherDimensionAttr -> voucherDimensionAttr.setDimensionId(voucherDimension.getId()));
            List<VoucherDimensionAttr> addList = voucherDimensionAttrList.stream().filter(item -> Objects.isNull(item.getId())).collect(Collectors.toList());
            voucherDimensionAttrService.saveBatch(addList);
            List<VoucherDimensionAttr> updateList = voucherDimensionAttrList.stream().filter(item -> Objects.nonNull(item.getId())).collect(Collectors.toList());
            voucherDimensionAttrService.updateBatchById(updateList);
            VoucherDimensionAttr query = new VoucherDimensionAttr();
            query.setDimensionId(voucherDimension.getId());
            List<VoucherDimensionAttr> voucherDimensionAttrListInDb = voucherDimensionAttrService.selectList(query);
            Set<String> attrNameList = voucherDimensionAttrList.stream().map(VoucherDimensionAttr::getAttrName).collect(Collectors.toSet());
            Set<Long> deleteIds = voucherDimensionAttrListInDb.stream().filter(item -> !attrNameList.contains(item.getAttrName())).map(VoucherDimensionAttr::getId).collect(Collectors.toSet());
            voucherDimensionAttrService.removeBatchByIds(deleteIds);
        } else {
            voucherDimensionAttrService.lambdaUpdate().eq(VoucherDimensionAttr::getDimensionId, voucherDimension.getId()).remove();
        }
        return success;
    }

    /**
     * @see #selectList(VoucherDimension)
     */
    @Slave
    @Override
    public List<VoucherDimension> selectList(VoucherDimension voucherDimension) {
        return this.baseMapper.selectByCondition(voucherDimension);
    }

    /**
     * @see #deleteByGroupId(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteByGroupId(Long groupId) {
        List<VoucherDimension> voucherDimensionList = this.lambdaQuery().eq(VoucherDimension::getGroupId, groupId).list();
        if (!CollectionUtils.isEmpty(voucherDimensionList)) {
            List<Long> ids = voucherDimensionList.stream().map(VoucherDimension::getId).toList();
            voucherDimensionAttrService.lambdaUpdate().in(VoucherDimensionAttr::getDimensionId, ids).remove();
            voucherDimensionDetailService.lambdaUpdate().in(VoucherDimensionDetail::getDimensionId, ids).remove();
        }
        return this.lambdaUpdate().eq(VoucherDimension::getGroupId, groupId).remove();
    }

    /**
     * @see #deleteById(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteById(Long id) {
        voucherDimensionAttrService.lambdaUpdate().eq(VoucherDimensionAttr::getDimensionId, id).remove();
        voucherDimensionDetailService.lambdaUpdate().eq(VoucherDimensionDetail::getDimensionId, id).remove();
        return removeById(id);
    }

    /**
     * @see #checkUnique(VoucherDimension)
     */
    @Slave
    @Override
    public void checkUnique(VoucherDimension voucherDimension) {
        VoucherDimension inDb = this.lambdaQuery()
                .eq(VoucherDimension::getDimensionCode, voucherDimension.getDimensionCode())
                .one();
        if (inDb != null && !inDb.getId().equals(voucherDimension.getId())) {
            throw new ServiceException("维度编码已存在");
        }
    }


    /**
     * @see #getValue(String)
     */
    @Slave
    @Override
    public List<CodeName> getValue(String dimensionCode) {
        VoucherDimension formDimension = this.lambdaQuery()
                .eq(VoucherDimension::getDimensionCode, dimensionCode)
                .one();
        if (Objects.isNull(formDimension)) {
            throw new ServiceException("维度编码不存在");
        }
        return this.getValueById(formDimension.getId());
    }

    /**
     * @see #getValueById(Long)
     */
    @Slave
    @Override
    public List<CodeName> getValueById(Long dimensionId) {
        List<CodeName> codeNameList = new ArrayList<>();
        VoucherDimensionDetail query = new VoucherDimensionDetail();
        query.setDimensionId(dimensionId);
        query.setEnabled(YesOrNoEnum.YES.getValue());
        List<VoucherDimensionDetail> voucherDimensionDetailList = voucherDimensionDetailService.selectList(query);
        voucherDimensionDetailList.forEach(item -> {
            /*List<VoucherDimensionDetailInfo> voucherDimensionDetailInfoList = item.getVoucherDimensionDetailInfoList();
            VoucherDimensionDetailInfo formCodeField = voucherDimensionDetailInfoList.stream()
                    .filter(field -> StringUtils.equals(field.getAttrName(), DimensionConstants.CODE))
                    .findFirst()
                    .orElse(null);
            VoucherDimensionDetailInfo formDescField = voucherDimensionDetailInfoList.stream()
                    .filter(field -> StringUtils.equals(field.getAttrName(), DimensionConstants.DESC))
                    .findFirst()
                    .orElse(null);
            if (Objects.isNull(formCodeField) || Objects.isNull(formDescField)) {
                throw new ServiceException("维度信息不完整");
            }*/
            CodeName dimensionCodeName = new CodeName();
            dimensionCodeName.setCode(item.getCode());
            dimensionCodeName.setName(item.getName());
            codeNameList.add(dimensionCodeName);
        });
        return codeNameList;
    }
}
