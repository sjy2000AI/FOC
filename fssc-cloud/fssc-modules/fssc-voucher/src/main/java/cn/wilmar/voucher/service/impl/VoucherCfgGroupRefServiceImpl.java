package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.domain.VoucherCfgGroupRef;
import cn.wilmar.voucher.domain.VoucherCfgRefContent;
import cn.wilmar.voucher.domain.VoucherCfgRefHeader;
import cn.wilmar.voucher.dto.VoucherCfgRefContentInfo;
import cn.wilmar.voucher.dto.VoucherCfgRefHeaderInfo;
import cn.wilmar.voucher.mapper.VoucherCfgGroupRefMapper;
import cn.wilmar.voucher.service.IVoucherCfgGroupRefService;
import cn.wilmar.voucher.service.IVoucherCfgRefContentService;
import cn.wilmar.voucher.service.IVoucherCfgRefHeaderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

@Service
public class VoucherCfgGroupRefServiceImpl extends ServiceImpl<VoucherCfgGroupRefMapper, VoucherCfgGroupRef> implements IVoucherCfgGroupRefService {
    /**
     * 凭证映射配置表头字段Service
     */
    private final IVoucherCfgRefHeaderService voucherCfgRefHeaderService;
    /**
     * 凭证映射配置表头字段Service
     */
    private final IVoucherCfgRefContentService voucherCfgRefContentService;

    @Autowired
    public VoucherCfgGroupRefServiceImpl(IVoucherCfgRefHeaderService voucherCfgRefHeaderService, IVoucherCfgRefContentService voucherCfgRefContentService) {
        this.voucherCfgRefHeaderService = voucherCfgRefHeaderService;
        this.voucherCfgRefContentService = voucherCfgRefContentService;
    }

    /**
     * @see #selectList(VoucherCfgGroupRef)
     */
    @Slave
    @Override
    public List<VoucherCfgGroupRef> selectList(VoucherCfgGroupRef voucherCfgGroupRef) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(voucherCfgGroupRef.getId()), VoucherCfgGroupRef::getId, voucherCfgGroupRef.getId())
                .eq(Objects.nonNull(voucherCfgGroupRef.getGroupId()), VoucherCfgGroupRef::getGroupId, voucherCfgGroupRef.getGroupId())
                .like(StringUtils.isNotBlank(voucherCfgGroupRef.getRefName()), VoucherCfgGroupRef::getRefName, voucherCfgGroupRef.getRefName())
                .eq(Objects.nonNull(voucherCfgGroupRef.getConditionEnabled()), VoucherCfgGroupRef::getConditionEnabled, voucherCfgGroupRef.getConditionEnabled())
                .eq(Objects.nonNull(voucherCfgGroupRef.getPriorityEnabled()), VoucherCfgGroupRef::getPriorityEnabled, voucherCfgGroupRef.getPriorityEnabled())
                .list();
    }

    /**
     * @see #add(VoucherCfgGroupRef)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(VoucherCfgGroupRef voucherCfgGroupRef) {
        boolean success = this.saveOrUpdate(voucherCfgGroupRef);
        VoucherCfgRefHeader voucherCfgRefHeader = voucherCfgGroupRef.getVoucherCfgRefHeader();
        if (Objects.nonNull(voucherCfgRefHeader)) {
            voucherCfgRefHeader.setRefId(voucherCfgGroupRef.getId());
            voucherCfgRefHeader.getVoucherCfgRefHeaderInfo().setIsCondition(voucherCfgGroupRef.getConditionEnabled());
            voucherCfgRefHeader.getVoucherCfgRefHeaderInfo().setIsPriority(voucherCfgGroupRef.getPriorityEnabled());
            voucherCfgRefHeaderService.add(voucherCfgRefHeader);
        }
        return success;
    }


    /**
     * @see #delete(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean delete(List<Long> ids) {
        voucherCfgRefHeaderService.lambdaUpdate().in(VoucherCfgRefHeader::getRefId, ids).remove();
        voucherCfgRefContentService.lambdaUpdate().in(VoucherCfgRefContent::getRefId, ids).remove();
        return this.removeBatchByIds(ids);
    }


    /**
     * @see #deleteByGroupId(Long)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteByGroupId(Long groupId) {
        List<Long> ids = this.lambdaQuery()
                .eq(VoucherCfgGroupRef::getGroupId, groupId)
                .list()
                .stream()
                .map(VoucherCfgGroupRef::getId)
                .toList();
        if (!CollectionUtils.isEmpty(ids)) {
            voucherCfgRefHeaderService.lambdaUpdate().in(VoucherCfgRefHeader::getRefId, ids).remove();
            voucherCfgRefContentService.lambdaUpdate().in(VoucherCfgRefContent::getRefId, ids).remove();
        }
        return this.lambdaUpdate().eq(VoucherCfgGroupRef::getGroupId, groupId).remove();
    }

    /**
     * @see #selectById(Long)
     */
    @Slave
    @Override
    public VoucherCfgGroupRef selectById(Long id) {
        VoucherCfgGroupRef voucherCfgGroupRef = this.getById(id);
        VoucherCfgRefHeader voucherCfgRefHeader = voucherCfgRefHeaderService
                .lambdaQuery()
                .eq(VoucherCfgRefHeader::getRefId, id)
                .one();
        voucherCfgRefHeader.setVoucherCfgRefHeaderInfo(JSONUtil.toBean(voucherCfgRefHeader.getRefHeader(), VoucherCfgRefHeaderInfo.class));
        VoucherCfgRefContent query = new VoucherCfgRefContent();
        query.setRefId(id);
        List<VoucherCfgRefContent> voucherCfgRefContentList = voucherCfgRefContentService.selectList(query);
        if (!CollectionUtils.isEmpty(voucherCfgRefContentList)) {
            voucherCfgRefContentList.forEach(item -> item.setVoucherCfgRefContentInfo(JSONUtil.toBean(item.getRefContent(), VoucherCfgRefContentInfo.class)));
        }
        voucherCfgGroupRef.setVoucherCfgRefHeader(voucherCfgRefHeader);
        voucherCfgGroupRef.setVoucherCfgRefContentList(voucherCfgRefContentList);
        return voucherCfgGroupRef;
    }
}
