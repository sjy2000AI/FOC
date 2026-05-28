package cn.wilmar.voucher.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.domain.BussDataBase;
import cn.wilmar.voucher.domain.BussDataDetail;
import cn.wilmar.voucher.mapper.BussDataBaseMapper;
import cn.wilmar.voucher.service.IBussDataBaseService;
import cn.wilmar.voucher.service.IBussDataDetailService;
import cn.wilmar.voucher.service.IVoucherDataInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
public class BussDataBaseServiceImpl extends ServiceImpl<BussDataBaseMapper, BussDataBase> implements IBussDataBaseService {
    /**
     * 业务数据详情服务
     */
    private final IBussDataDetailService bussDataDetailService;
    /**
     * 凭证数据信息服务
     */
    private final IVoucherDataInfoService voucherDataInfoService;
    /**
     * 事务模板
     */
    private final TransactionTemplate transactionTemplate;

    @Autowired
    public BussDataBaseServiceImpl(IBussDataDetailService bussDataDetailService, IVoucherDataInfoService voucherDataInfoService, TransactionTemplate transactionTemplate) {
        this.bussDataDetailService = bussDataDetailService;
        this.voucherDataInfoService = voucherDataInfoService;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * @see #receive(BussDataBase)
     */
    @Override
    public Boolean receive(BussDataBase bussDataBase) {
        // 保存业务数据与生成凭证数据事务分开，保证业务数据一定能接收成功，凭证数据生成失败不回滚业务数据
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionTemplate.execute(status -> {
            BussDataBase bussDataBaseInDb = this.getByUuid(bussDataBase.getUuid());
            if (Objects.isNull(bussDataBaseInDb)) {
                this.save(bussDataBase);
                BussDataDetail bussDataDetail = new BussDataDetail();
                bussDataDetail.setBaseId(bussDataBase.getId());
                bussDataDetail.setContent(JSONUtil.toJsonStr(bussDataBase.getDetail()));
                bussDataDetailService.save(bussDataDetail);
                bussDataBase.setBussDataDetail(bussDataDetail);
            } else {
                bussDataBase.setId(bussDataBaseInDb.getId());
                this.updateById(bussDataBase);

                BussDataDetail bussDataDetail = new BussDataDetail();
                bussDataDetail.setBaseId(bussDataBaseInDb.getId());
                bussDataDetail.setContent(JSONUtil.toJsonStr(bussDataBase.getDetail()));
                bussDataDetailService.saveOrUpdate(bussDataDetail);
                bussDataBase.setBussDataDetail(bussDataDetail);
            }
            return null;
        });
        return voucherDataInfoService.create(bussDataBase);
    }

    /**
     * @see #covertToMap(String)
     */
    @Override
    public Map<String, Object> covertToMap(String content) {
        Map<String, Object> bussData = JSONUtil.toBean(content, Map.class);
        // 展平处理
        Map<String, Object> flatBussData = new HashMap<>();
        if (Objects.nonNull(bussData)) {
            this.flattenMap("", bussData, flatBussData);
        }
        return flatBussData;
    }

    /**
     * @see #getByBusinessId(String)
     */
    @Slave
    @Override
    public List<BussDataBase> getByBusinessId(String businessId) {
        List<BussDataBase> bussDataBaseList = this.lambdaQuery().eq(BussDataBase::getBusinessId, businessId).list();
        if (!CollectionUtils.isEmpty(bussDataBaseList)) {
            bussDataBaseList.forEach(bussDataBase -> bussDataBase.setBussDataDetail(bussDataDetailService.getById(bussDataBase.getId())));
        }
        return bussDataBaseList;
    }

    /**
     * @see #getByUuid(String)
     */
    @Slave
    @Override
    public BussDataBase getByUuid(String uuid) {
        BussDataBase bussDataBase = this.lambdaQuery().eq(BussDataBase::getUuid, uuid).one();
        if (Objects.nonNull(bussDataBase)) {
            bussDataBase.setBussDataDetail(bussDataDetailService.getById(bussDataBase.getId()));
        }
        return bussDataBase;
    }

    /**
     * 递归展平嵌套Map结构
     * {
     * "head$createTime" = "",
     * "head$deliveryTime" = "",
     * "payee$payeeNo" = [],
     * "invoice$header" = []
     * }
     */
    private void flattenMap(String prefix, Map<String, Object> nestedMap, Map<String, Object> flatMap) {
        for (Map.Entry<String, Object> entry : nestedMap.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + CommonConstants.DOLLAR + entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                // 递归处理嵌套Map
                flattenMap(key, (Map<String, Object>) value, flatMap);
            } else if (value instanceof List<?> list) {
                // 处理List结构
                if (!list.isEmpty() && list.getFirst() instanceof Map) {
                    // 如果List中的元素是Map，则提取所有同名字段的值
                    Map<String, Object> item = (Map<String, Object>) list.getFirst();
                    for (Map.Entry<String, Object> itemEntry : item.entrySet()) {
                        String itemKey = key + CommonConstants.DOLLAR + itemEntry.getKey();
                        // 收集所有同名字段的值
                        List<Object> values = new ArrayList<>();
                        for (Object obj : list) {
                            if (obj instanceof Map) {
                                Map<String, Object> mapObj = (Map<String, Object>) obj;
                                if (mapObj.containsKey(itemEntry.getKey())) {
                                    values.add(mapObj.get(itemEntry.getKey()));
                                }
                            }
                        }
                        flatMap.put(itemKey, values);
                    }
                } else {
                    // 否则直接存储List
                    flatMap.put(key, value);
                }
            } else {
                // 处理普通值
                flatMap.put(key, value);
            }
        }
    }
}
