package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.VoucherDimensionDetail;
import cn.wilmar.voucher.dto.VoucherDimensionDetailInfo;
import cn.wilmar.voucher.enums.YesOrNoEnum;
import cn.wilmar.voucher.mapper.VoucherDimensionDetailMapper;
import cn.wilmar.voucher.service.IVoucherDimensionDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.datasource.annotation.Slave;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
public class VoucherDimensionDetailServiceImpl extends ServiceImpl<VoucherDimensionDetailMapper, VoucherDimensionDetail> implements IVoucherDimensionDetailService {
    /**
     * @see #add(VoucherDimensionDetail)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(VoucherDimensionDetail voucherDimensionDetail) {
        this.check(voucherDimensionDetail);
        if (!CollectionUtils.isEmpty(voucherDimensionDetail.getVoucherDimensionDetailInfoList())) {
            voucherDimensionDetail.setAttrValue(JSONUtil.toJsonStr(voucherDimensionDetail.getVoucherDimensionDetailInfoList()));
        }
        return this.saveOrUpdate(voucherDimensionDetail);
    }

    /**
     * @see #batchAdd(List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<String> batchAdd(List<VoucherDimensionDetail> voucherDimensionDetailList) {
        List<String> result = new ArrayList<>();
        // 检查列表内元素之间是否有重复的code, accountingSys组合
        Set<String> uniqueKeys = new HashSet<>();
        String msgTemplate = "行号:%s,错误原因:%s";
        for (int i = 0; i < voucherDimensionDetailList.size(); i++) {
            VoucherDimensionDetail item = voucherDimensionDetailList.get(i);
            if (StringUtils.isBlank(item.getCode())
                    || StringUtils.isBlank(item.getName())
                    || Objects.isNull(item.getEnabled())
                    || StringUtils.isBlank(item.getAccountingSys())) {
                result.add(String.format(msgTemplate, i + 1, "请填写必填项"));
            }
            if (!CollectionUtils.isEmpty(item.getVoucherDimensionDetailInfoList())) {
                int finalI = i;
                item.getVoucherDimensionDetailInfoList().forEach(detailInfo -> {
                    if (Objects.equals(detailInfo.getRequired(), YesOrNoEnum.YES.getValue().toString()) && StringUtils.isBlank(detailInfo.getFieldValue())) {
                        result.add(String.format(msgTemplate, finalI + 1, "请填写属性:" + detailInfo.getAttrName()));
                    }
                });
            }
            // 检查当前批次内的重复
            String key = item.getCode() + CommonConstants.DOLLAR + item.getAccountingSys();
            if (!uniqueKeys.add(key)) {
                result.add(String.format(msgTemplate, i + 1, "同一批次中存在重复（编码+核算系统）:") + item.getCode() + "," + item.getAccountingSys());
            }

            if (StringUtils.isNotBlank(item.getCode()) && StringUtils.isNotBlank(item.getAccountingSys())) {
                VoucherDimensionDetail voucherDimensionDetailInDb = this.lambdaQuery()
                        .eq(VoucherDimensionDetail::getCode, item.getCode())
                        .eq(VoucherDimensionDetail::getAccountingSys, item.getAccountingSys())
                        .one();
                if (Objects.nonNull(voucherDimensionDetailInDb) && !Objects.equals(voucherDimensionDetailInDb.getId(), item.getId())) {
                    result.add(String.format(msgTemplate, i + 1, "凭证维度明细数据库已存在（编码+核算系统）:") + item.getCode() + "," + item.getAccountingSys());
                }
            }

            if (Objects.isNull(item.getParentId()) && StringUtils.isNotBlank(item.getParentCode())) {
                VoucherDimensionDetail parent = this.lambdaQuery()
                        .eq(VoucherDimensionDetail::getDimensionId, item.getDimensionId())
                        .eq(VoucherDimensionDetail::getCode, item.getParentCode())
                        .eq(VoucherDimensionDetail::getAccountingSys, item.getAccountingSys())
                        .one();
                if (Objects.isNull(parent)) {
                    result.add(String.format(msgTemplate, i + 1, "上级编码信息未找到，请填写正确的上级编码: " + item.getParentCode()));
                } else {
                    item.setParentId(parent.getId());
                }
            }
            if (!CollectionUtils.isEmpty(item.getVoucherDimensionDetailInfoList())) {
                item.setAttrValue(JSONUtil.toJsonStr(item.getVoucherDimensionDetailInfoList()));
            }
        }
        if (CollectionUtils.isEmpty(result)) {
            this.saveBatch(voucherDimensionDetailList);
        }
        return result;
    }

    /**
     * @see #selectListTree(VoucherDimensionDetail)
     */
    @Slave
    @Override
    public List<VoucherDimensionDetail> selectListTree(VoucherDimensionDetail voucherDimensionDetail) {
        List<VoucherDimensionDetail> voucherDimensionDetailList;
        if (StringUtils.isNotBlank(voucherDimensionDetail.getSearchValue())) {
            voucherDimensionDetailList = this.lambdaQuery()
                    .eq(Objects.nonNull(voucherDimensionDetail.getDimensionId()), VoucherDimensionDetail::getDimensionId, voucherDimensionDetail.getDimensionId())
                    // 模糊查询
                    .and(detail -> detail.like(VoucherDimensionDetail::getCode, voucherDimensionDetail.getSearchValue())
                            .or()
                            .like(VoucherDimensionDetail::getName, voucherDimensionDetail.getSearchValue())
                            .or()
                            .like(VoucherDimensionDetail::getAccountingSys, voucherDimensionDetail.getSearchValue())
                            .or()
                            .like(VoucherDimensionDetail::getEnabled, voucherDimensionDetail.getSearchValue())
                    )
                    .list();
        } else {
            voucherDimensionDetailList = this.lambdaQuery()
                    .eq(Objects.nonNull(voucherDimensionDetail.getId()), VoucherDimensionDetail::getId, voucherDimensionDetail.getId())
                    .eq(Objects.nonNull(voucherDimensionDetail.getDimensionId()), VoucherDimensionDetail::getDimensionId, voucherDimensionDetail.getDimensionId())
                    .eq(Objects.nonNull(voucherDimensionDetail.getEnabled()), VoucherDimensionDetail::getEnabled, voucherDimensionDetail.getEnabled())
                    .eq(StringUtils.isNotBlank(voucherDimensionDetail.getAccountingSys()), VoucherDimensionDetail::getAccountingSys, voucherDimensionDetail.getAccountingSys())
                    .and(detail -> detail.eq(VoucherDimensionDetail::getParentId, 0).or().isNull(VoucherDimensionDetail::getParentId))
                    .list();
        }
        if (!CollectionUtils.isEmpty(voucherDimensionDetailList)) {
            voucherDimensionDetailList.forEach(item -> {
                item.setVoucherDimensionDetailInfoList(JSONUtil.toList(item.getAttrValue(), VoucherDimensionDetailInfo.class));
                item.setChildren(this.buildTree(item.getId()));
            });
        }
        return voucherDimensionDetailList;
    }

    /**
     * 构建树形结构
     *
     * @param parentId 父级ID
     * @return 树形结构列表
     */
    private List<VoucherDimensionDetail> buildTree(Long parentId) {
        // 查询直接子集
        List<VoucherDimensionDetail> directChildren = this.lambdaQuery()
                .eq(Objects.nonNull(parentId), VoucherDimensionDetail::getParentId, parentId)
                .isNull(Objects.isNull(parentId), VoucherDimensionDetail::getParentId)
                .list();

        if (!CollectionUtils.isEmpty(directChildren)) {
            for (VoucherDimensionDetail node : directChildren) {
                List<VoucherDimensionDetail> children = buildTree(node.getId());
                if (!CollectionUtils.isEmpty(children)) {
                    node.setChildren(children);
                }
            }
        }
        return directChildren;
    }

    /**
     * @see #selectList(VoucherDimensionDetail)
     */
    @Slave
    @Override
    public List<VoucherDimensionDetail> selectList(VoucherDimensionDetail voucherDimensionDetail) {
        List<VoucherDimensionDetail> voucherDimensionDetailList = this.lambdaQuery()
                .eq(Objects.nonNull(voucherDimensionDetail.getId()), VoucherDimensionDetail::getId, voucherDimensionDetail.getId())
                .eq(Objects.nonNull(voucherDimensionDetail.getDimensionId()), VoucherDimensionDetail::getDimensionId, voucherDimensionDetail.getDimensionId())
                .eq(Objects.nonNull(voucherDimensionDetail.getEnabled()), VoucherDimensionDetail::getEnabled, voucherDimensionDetail.getEnabled())
                .eq(StringUtils.isNotBlank(voucherDimensionDetail.getAccountingSys()), VoucherDimensionDetail::getAccountingSys, voucherDimensionDetail.getAccountingSys())
                .eq(Objects.nonNull(voucherDimensionDetail.getParentId()), VoucherDimensionDetail::getParentId, voucherDimensionDetail.getParentId())
                .list();
        if (!CollectionUtils.isEmpty(voucherDimensionDetailList)) {
            voucherDimensionDetailList.forEach(item -> {
                VoucherDimensionDetail parent = this.getBaseMapper().selectById(item.getParentId());
                if (Objects.nonNull(parent)) {
                    item.setParentCode(parent.getCode());
                }
                item.setVoucherDimensionDetailInfoList(JSONUtil.toList(item.getAttrValue(), VoucherDimensionDetailInfo.class));
            });
        }
        return voucherDimensionDetailList;
    }

    /**
     * @see #selectList(VoucherDimensionDetail)
     */
    @Slave
    @Override
    public Long countList(VoucherDimensionDetail voucherDimensionDetail) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(voucherDimensionDetail.getId()), VoucherDimensionDetail::getId, voucherDimensionDetail.getId())
                .eq(Objects.nonNull(voucherDimensionDetail.getDimensionId()), VoucherDimensionDetail::getDimensionId, voucherDimensionDetail.getDimensionId())
                .eq(Objects.nonNull(voucherDimensionDetail.getEnabled()), VoucherDimensionDetail::getEnabled, voucherDimensionDetail.getEnabled())
                .eq(StringUtils.isNotBlank(voucherDimensionDetail.getAccountingSys()), VoucherDimensionDetail::getAccountingSys, voucherDimensionDetail.getAccountingSys())
                .eq(Objects.nonNull(voucherDimensionDetail.getParentId()), VoucherDimensionDetail::getParentId, voucherDimensionDetail.getParentId())
                .count();
    }

    /**
     * 校验必填项和唯一性
     *
     * @param voucherDimensionDetail 维度明细
     */
    private void check(VoucherDimensionDetail voucherDimensionDetail) {
        if (StringUtils.isBlank(voucherDimensionDetail.getCode())
                || StringUtils.isBlank(voucherDimensionDetail.getName())
                || Objects.isNull(voucherDimensionDetail.getEnabled())
                || StringUtils.isBlank(voucherDimensionDetail.getAccountingSys())) {
            throw new ServiceException("请填写必填项");
        }
        if (!CollectionUtils.isEmpty(voucherDimensionDetail.getVoucherDimensionDetailInfoList())) {
            voucherDimensionDetail.getVoucherDimensionDetailInfoList().forEach(item -> {
                if (Objects.equals(item.getRequired(), YesOrNoEnum.YES.getValue().toString()) && StringUtils.isBlank(item.getFieldValue())) {
                    throw new ServiceException("请填写必填项");
                }
            });
        }
        VoucherDimensionDetail voucherDimensionDetailInDb = this.lambdaQuery()
                //.eq(StringUtils.isNotBlank(voucherDimensionDetail.getCode()), VoucherDimensionDetail::getCode, voucherDimensionDetail.getCode())
                .apply(StringUtils.isNotBlank(voucherDimensionDetail.getCode()), "LOWER(code) = LOWER({0})", voucherDimensionDetail.getCode())
                .eq(StringUtils.isNotBlank(voucherDimensionDetail.getAccountingSys()), VoucherDimensionDetail::getAccountingSys, voucherDimensionDetail.getAccountingSys())
                .one();
        if (Objects.nonNull(voucherDimensionDetailInDb) && !Objects.equals(voucherDimensionDetailInDb.getId(), voucherDimensionDetail.getId())) {
            throw new ServiceException("凭证维度明细重复");
        }
    }
}
