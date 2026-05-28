package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.domain.vo.mdm.SapMaterialIdoc;
import com.ruoyi.system.service.IMdmSapMaterialHeadService;
import com.ruoyi.system.service.IMdmSapMaterialService;
import com.ruoyi.system.service.IMdmSapMaterialUnitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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

    @Autowired
    IMdmSapMaterialHeadService mdmSapMaterialHeadService;

    @Autowired
    IMdmSapMaterialUnitService mdmSapMaterialUnitService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveSapMaterialData(List<SapMaterialIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if(CollUtil.isNotEmpty(list)){
                List<MdmSapMaterialHead> headList = new ArrayList<>();
                List<MdmSapMaterialUnit> unitList = new ArrayList<>();
                for (SapMaterialIdoc input : list){
                    List<MdmSapMaterialHead> idocList = input.getMatHead();
                    if(CollUtil.isNotEmpty(idocList)){
                        idocList.forEach(bean -> {
                            headList.add(bean);
                            String matnr = bean.getMatnr();
                            List<MdmSapMaterialUnit> idocUnitList = bean.getMatUnitLst();
                            if (CollUtil.isNotEmpty(idocUnitList)) {
                                idocUnitList.forEach(unit -> {
                                    unit.setMatnr(matnr);
                                    unitList.add(unit);
                                });
                            }
                        });
                    }
                }

                //删除信息
                if (CollUtil.isNotEmpty(headList) || CollUtil.isNotEmpty(unitList)){
                    deleteSapMaterialData(list);
                }
                //保存信息
                if(CollUtil.isNotEmpty(headList)){
                    mdmSapMaterialHeadService.saveOrUpdate(headList);
                }
                //保存计量单位信息
                if(CollUtil.isNotEmpty(unitList)) {
                    mdmSapMaterialUnitService.saveOrUpdate(unitList);
                }
            }
        } catch (Exception e) {
            log.error("接收SAP物料主数据失败", e);
            throw e;
        }return rs;
    }

    @Override
    public boolean deleteSapMaterialData(List<SapMaterialIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if(CollUtil.isNotEmpty(list)){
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
}
