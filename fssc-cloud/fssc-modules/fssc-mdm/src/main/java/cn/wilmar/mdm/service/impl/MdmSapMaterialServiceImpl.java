package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.mdm.domain.SapMaterialIdoc;
import cn.wilmar.mdm.service.*;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.domain.vo.MdmSapMaterialAttrVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service.impl
 * @ClassName: MdmSapMaterialServiceImpl
 * @Description: SAP物料主数据服务接口具体实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-20 9:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-20 9:40
 * @Comments: SAP物料主数据服务接口具体实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class MdmSapMaterialServiceImpl implements IMdmSapMaterialService {

    private final IMdmSapMaterialHeadService mdmSapMaterialHeadService;

    private final IMdmSapMaterialUnitService mdmSapMaterialUnitService;
    private final IMdmSapMaterialAttrService mdmSapMaterialAttrService;
    private final IMdmSapMaterialEvaluateService mdmSapMaterialEvaluateService;
    private final IMdmSapMaterialSalesService mdmSapMaterialSalesService;

    @Autowired
    public MdmSapMaterialServiceImpl(IMdmSapMaterialHeadService mdmSapMaterialHeadService, IMdmSapMaterialUnitService mdmSapMaterialUnitService, IMdmSapMaterialAttrService mdmSapMaterialAttrService, IMdmSapMaterialEvaluateService mdmSapMaterialEvaluateService, IMdmSapMaterialSalesService mdmSapMaterialSalesService) {
        this.mdmSapMaterialHeadService = mdmSapMaterialHeadService;
        this.mdmSapMaterialUnitService = mdmSapMaterialUnitService;
        this.mdmSapMaterialAttrService = mdmSapMaterialAttrService;
        this.mdmSapMaterialEvaluateService = mdmSapMaterialEvaluateService;
        this.mdmSapMaterialSalesService = mdmSapMaterialSalesService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveSapMaterialData(List<SapMaterialIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(list)) {
                List<MdmSapMaterialHead> headList = new ArrayList<>();
                List<MdmSapMaterialUnit> unitList = new ArrayList<>();
                List<MdmSapMaterialAttr> attrList = new ArrayList<>();
                List<MdmSapMaterialEvaluate> evaluateList = new ArrayList<>();
                List<MdmSapMaterialSales> sapMaterialSalesList = new ArrayList<>();
                for (SapMaterialIdoc input : list) {
                    List<MdmSapMaterialHead> idocList = input.getMatHead();
                    if (CollUtil.isNotEmpty(idocList)) {
                        idocList.forEach(bean -> {
                            //是否定量包装属性
                            bean.setZbzlx(getZbzlx(bean));
                            List<MdmSapMaterialDesc> matDescriptionLst = bean.getMatDescriptionLst();
                            if (!CollectionUtils.isEmpty(matDescriptionLst)) {
                                bean.setMaktx(matDescriptionLst.getFirst().getMaktx());
                            }
                            headList.add(bean);
                            String matnr = bean.getMatnr();
                            List<MdmSapMaterialUnit> idocUnitList = bean.getMatUnitLst();
                            if (CollUtil.isNotEmpty(idocUnitList)) {
                                idocUnitList.forEach(unit -> {
                                    unit.setMatnr(matnr);
                                    unitList.add(unit);
                                });
                            }
                            List<MdmSapMaterialAttrVO> matAttrList = bean.getMatAttrList();
                            if (CollUtil.isNotEmpty(matAttrList)) {
                                attrList.add(buildMdmSapMaterialAttrList(matnr, matAttrList));
                            }
                            List<MdmSapMaterialEvaluate> matEvaluateLst = bean.getMatEvaluateLst();
                            if (CollUtil.isNotEmpty(matEvaluateLst)) {
                                matEvaluateLst.forEach(evaluate -> {
                                    evaluate.setMaterialCode(matnr);
                                    evaluateList.add(evaluate);
                                });
                            }
                            List<MdmSapMaterialSales> matSalesLst = bean.getMatSalesLst();
                            if (CollUtil.isNotEmpty(matSalesLst)) {
                                matSalesLst.forEach(sales -> {
                                    sales.setMaterialCode(matnr);
                                    sales.setIsDel(CommonConstants.NORMAL);
                                    if (SapConstant.DELETE_X.equalsIgnoreCase(sales.getLoevm())) {
                                        sales.setIsDel(CommonConstants.DELETED);
                                    }
                                    sapMaterialSalesList.add(sales);
                                });
                            }
                        });
                    }
                }

                //删除信息
                if (CollUtil.isNotEmpty(headList) || CollUtil.isNotEmpty(unitList)) {
                    deleteSapMaterialData(list);
                }
                //保存信息
                if (CollUtil.isNotEmpty(headList)) {
                    mdmSapMaterialHeadService.saveOrUpdate(headList);
                }
                //保存计量单位信息
                if (CollUtil.isNotEmpty(unitList)) {
                    mdmSapMaterialUnitService.saveOrUpdate(unitList);
                }
                //保存物料管理属性
                if (CollUtil.isNotEmpty(attrList)) {
                    mdmSapMaterialAttrService.saveOrUpdateBatch(attrList);
                }
                //保存物料评估类
                if (CollUtil.isNotEmpty(evaluateList)) {
                    mdmSapMaterialEvaluateService.saveOrUpdateBatch(evaluateList);
                }
                //保存物料销售视图
                if (CollUtil.isNotEmpty(sapMaterialSalesList)) {
                    mdmSapMaterialSalesService.saveOrUpdateBatch(sapMaterialSalesList);
                }
            }
        } catch (Exception e) {
            log.error("接收SAP物料主数据失败", e);
            throw e;
        }
        return rs;
    }

    @Override
    public boolean deleteSapMaterialData(List<SapMaterialIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(list)) {
                List<String> matnrList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapMaterialHead> idocList = input.getMatHead();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapMaterialHead::getMatnr) :
                                    Stream.empty();
                        }).distinct().toList();

                //删除数据
                if (CollUtil.isNotEmpty(matnrList)) {
                    mdmSapMaterialHeadService.delete(matnrList);
                    mdmSapMaterialUnitService.delete(matnrList);
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return rs;
    }

    /**
     * 转换物料管理属性
     *
     * @param attrList IDOC推的物料管理属性
     * @param: materialCode 物料号
     * @return: java.util.List<cn.wilmar.mdm.api.domain.MdmSapMaterialAttr>
     * @author: zhanliangliang
     * @time: 2025/8/27 17:54
     */
    private MdmSapMaterialAttr buildMdmSapMaterialAttrList(String materialCode, List<MdmSapMaterialAttrVO> attrList) {
        MdmSapMaterialAttr attr = new MdmSapMaterialAttr();
        if (CollUtil.isNotEmpty(attrList)) {
            attrList.stream()
                    .filter(f -> StringUtils.isNotEmpty(f.getValue()))
                    .forEach(bean -> {
                        attr.setMaterialCode(materialCode);
                        attr.setBusinessLineCode(bean.getZywx());
                        switch (bean.getFieldname()) {
                            //管理类型代码
                            case "ZGLLX":
                                attr.setManagementTypeCode(bean.getValue());
                                attr.setManagementTypeTxt(bean.getVtext());
                                break;
                            //定制渠道代码
                            case "ZDZQD":
                                attr.setCustomChannelCode(bean.getValue());
                                attr.setCustomChannelTxt(bean.getVtext());
                                break;
                            //品类编码
                            case "ZPLBM":
                                attr.setBrandTypeCode(bean.getValue());
                                attr.setBrandTypeTxt(bean.getVtext());
                                break;
                            //品牌定位编码
                            case "ZPPDW":
                                attr.setBrandPositionCode(bean.getValue());
                                attr.setBrandPositionTxt(bean.getVtext());
                                break;
                            //Kellogg产品定位编码
                            case "ZCPDW":
                                attr.setKelloggProductPositionCode(bean.getValue());
                                attr.setKelloggProductPositionTxt(bean.getVtext());
                                break;
                            //归属项目组编码
                            case "ZGSXMZ":
                                attr.setProjectTeamCode(bean.getValue());
                                attr.setProjectTeamTxt(bean.getVtext());
                                break;
                            //品种
                            case "ZDYXPZ":
                                attr.setVarietyCode(bean.getValue());
                                attr.setVarietyTxt(bean.getVtext());
                                break;
                            default:
                                break;
                        }
                    });
        }
        return attr;
    }

    /**
     * @MethodName: getZbzlx
     * @Description: 获取是否定量包装单位
     * @Author: yangmingrui
     * @Date: 2025/6/16 21:27
     * @param: bean
     * @return: java.lang.String
     */
    private String getZbzlx(MdmSapMaterialHead bean) {
        return Optional.ofNullable(bean.getMatClassificationLst())
                .filter(CollUtil::isNotEmpty)
                .flatMap(list -> list.stream()
                        .filter(item -> "ZBZLX".equalsIgnoreCase(item.getFieldName()))
                        .findFirst())
                .map(MdmSapMaterialClassification::getValue)
                .orElse(StringUtils.EMPTY);
    }
}
