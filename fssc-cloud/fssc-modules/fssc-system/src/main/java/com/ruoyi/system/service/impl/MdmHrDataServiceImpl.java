package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.api.domain.SysDept;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.domain.vo.mdm.MdmHrEmplVO;
import com.ruoyi.system.domain.vo.mdm.MdmHrOrgVO;
import com.ruoyi.system.enums.mdm.UserRank;
import com.ruoyi.system.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC分发的HR主数据实现类
 * @date 2024/3/13 13:30
 */
@Slf4j
@Service
public class MdmHrDataServiceImpl implements IMdmHrDataService {

    private final IMdmHrEmplBasicService mdmHrEmplBasicService;
    private final IMdmHrEmplCommService mdmHrEmplCommService;
    private final IMdmHrEmplOrgService mdmHrEmplOrgService;
    private final IMdmHrEmplIdentityService mdmHrEmplIdentityService;
    private final IMdmHrEmplRankService mdmHrEmplRankService;
    private final IMdmHrEmplStatusService mdmHrEmplStatusService;
    private final IMdmHrOrgAttrService mdmHrOrgAttrService;
    private final IMdmHrOrgBasicService mdmHrOrgBasicService;
    private final IMdmHrOrgRelationService mdmHrOrgRelationService;
    private final ISysHrUserService sysHrUserService;

    @Autowired
    public MdmHrDataServiceImpl(IMdmHrEmplBasicService mdmHrEmplBasicService,
                                IMdmHrEmplCommService mdmHrEmplCommService,
                                IMdmHrEmplOrgService mdmHrEmplOrgService,
                                IMdmHrEmplIdentityService mdmHrEmplIdentityService,
                                IMdmHrEmplRankService mdmHrEmplRankService,
                                IMdmHrEmplStatusService mdmHrEmplStatusService,
                                IMdmHrOrgAttrService mdmHrOrgAttrService,
                                IMdmHrOrgBasicService mdmHrOrgBasicService,
                                IMdmHrOrgRelationService mdmHrOrgRelationService, ISysHrUserService sysHrUserService) {
        this.mdmHrEmplBasicService = mdmHrEmplBasicService;
        this.mdmHrEmplCommService = mdmHrEmplCommService;
        this.mdmHrEmplOrgService = mdmHrEmplOrgService;
        this.mdmHrEmplIdentityService = mdmHrEmplIdentityService;
        this.mdmHrEmplRankService = mdmHrEmplRankService;
        this.mdmHrEmplStatusService = mdmHrEmplStatusService;
        this.mdmHrOrgAttrService = mdmHrOrgAttrService;
        this.mdmHrOrgBasicService = mdmHrOrgBasicService;
        this.mdmHrOrgRelationService = mdmHrOrgRelationService;
        this.sysHrUserService = sysHrUserService;
    }

    @Override
    public boolean receiveHrEmplData(List<MdmHrEmplVO> mdmHrEmplVOS) {
        //HR员工基本信息
        List<MdmHrEmplBasic> emplBasicList = new ArrayList<>();
        //HR员工通讯信息
        List<MdmHrEmplComm> emplCommList = new ArrayList<>();
        //HR员工身份信息
        List<MdmHrEmplIdentity> emplIdentityList = new ArrayList<>();
        //HR员工入离调转信息
        List<MdmHrEmplStatus> emplStatusList = new ArrayList<>();
        //HR员工对应的组织信息
        List<MdmHrEmplOrg> emplOrgList = new ArrayList<>();
        //HR员工职级信息
        List<MdmHrEmplRank> emplRankList = new ArrayList<>();
        mdmHrEmplVOS.forEach(mdmHrEmplVO -> {
            IdocInfo idocInfo = mdmHrEmplVO.getIdocInfo();
            String serial = idocInfo.getSerial();
            List<MdmHrEmplBasic> originBasicList = mdmHrEmplVO.getMdmHrEmplBasicList();
            if (CollUtil.isNotEmpty(originBasicList)) {
                List<String> userIds = originBasicList.stream().map(MdmHrEmplBasic::getPernr).distinct().toList();
                //如果是先产生的数据，但是IDOC后推过来，需要通过serial字段进行判断，这种的数据要丢弃
                List<MdmHrEmplBasic> serialList = mdmHrEmplBasicService.getSerialByUserIds(userIds, serial);
                //找到后推送却先保存的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplBasic::getPernr)
                        .toList();
                //剔除掉先修改后保存的数据
                List<MdmHrEmplBasic> filterList = originBasicList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplBasicList.addAll(filterList);
                }
            }
            List<MdmHrEmplComm> originCommList = mdmHrEmplVO.getMdmHrEmplCommList();
            if (CollUtil.isNotEmpty(originCommList)) {
                List<String> userIds = originCommList.stream().map(MdmHrEmplComm::getPernr).distinct().toList();
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrEmplComm> serialList = mdmHrEmplCommService.getSerialByUserIds(userIds, serial);
                //找到后发先至的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplComm::getPernr)
                        .toList();
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrEmplComm> filterList = originCommList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplCommList.addAll(filterList);
                }
            }
            List<MdmHrEmplIdentity> originIdentityList = mdmHrEmplVO.getMdmHrEmplIdentityList();
            if (CollUtil.isNotEmpty(originIdentityList)) {
                List<String> userIds = originIdentityList.stream().map(MdmHrEmplIdentity::getPernr).distinct().toList();
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrEmplIdentity> serialList = mdmHrEmplIdentityService.getSerialByUserIds(userIds, serial);
                //找到后发先至的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplIdentity::getPernr)
                        .toList();
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrEmplIdentity> filterList = originIdentityList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplIdentityList.addAll(filterList);
                }
            }
            List<MdmHrEmplStatus> originStatusList = mdmHrEmplVO.getMdmHrEmplStatusList();
            if (CollUtil.isNotEmpty(originStatusList)) {
                List<String> userIds = originStatusList.stream().map(MdmHrEmplStatus::getPernr).distinct().toList();
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrEmplStatus> serialList = mdmHrEmplStatusService.getSerialByUserIds(userIds, serial);
                //找到后发先至的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplStatus::getPernr)
                        .toList();
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrEmplStatus> filterList = originStatusList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplStatusList.addAll(filterList);
                }
            }
            List<MdmHrEmplOrg> originOrgList = mdmHrEmplVO.getMdmHrEmplOrgList();
            if (CollUtil.isNotEmpty(originOrgList)) {
                List<String> userIds = originOrgList.stream().map(MdmHrEmplOrg::getPernr).distinct().toList();
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrEmplOrg> serialList = mdmHrEmplOrgService.getSerialByUserIds(userIds, serial);
                //找到后发先至的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplOrg::getPernr)
                        .toList();
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrEmplOrg> filterList = originOrgList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplOrgList.addAll(filterList);
                }
            }
            List<MdmHrEmplRank> originRankList = mdmHrEmplVO.getMdmHrEmplRankList();
            //这段代码的主要目的是处理先发后至的数据，通过序列号的大小来确定数据的顺序，并保存最新的修改数据。
            if (CollUtil.isNotEmpty(originRankList)) {
                List<String> userIds = originRankList.stream().map(MdmHrEmplRank::getPernr).distinct().toList();
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrEmplRank> serialList = mdmHrEmplRankService.getSerialByUserIds(userIds, serial);
                //找到后发先至的数据
                List<String> filterUserIds = serialList.stream()
                        .map(MdmHrEmplRank::getPernr)
                        .toList();
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrEmplRank> filterList = originRankList.stream()
                        .filter(f -> !filterUserIds.contains(f.getPernr()))
                        .toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    emplRankList.addAll(filterList);
                }
            }

        });
        if (CollUtil.isNotEmpty(emplBasicList)) {
            List<String> userIds = emplBasicList.stream().map(MdmHrEmplBasic::getPernr).distinct().toList();
            mdmHrEmplBasicService.deleteByUserIds(userIds);
            mdmHrEmplBasicService.saveBatch(emplBasicList);
        }
        if (CollUtil.isNotEmpty(emplCommList)) {
            List<String> userIds = emplCommList.stream().map(MdmHrEmplComm::getPernr).distinct().toList();
            mdmHrEmplCommService.deleteByUserIds(userIds);
            mdmHrEmplCommService.saveBatch(emplCommList);
        }
        if (CollUtil.isNotEmpty(emplIdentityList)) {
            List<String> userIds = emplIdentityList.stream().map(MdmHrEmplIdentity::getPernr).distinct().toList();
            mdmHrEmplIdentityService.deleteByUserIds(userIds);
            mdmHrEmplIdentityService.saveBatch(emplIdentityList);
        }
        if (CollUtil.isNotEmpty(emplStatusList)) {
            List<String> userIds = emplStatusList.stream().map(MdmHrEmplStatus::getPernr).distinct().toList();
            mdmHrEmplStatusService.deleteByUserIds(userIds);
            mdmHrEmplStatusService.saveBatch(emplStatusList);
        }
        if (CollUtil.isNotEmpty(emplOrgList)) {
            List<String> userIds = emplOrgList.stream().map(MdmHrEmplOrg::getPernr).distinct().toList();
            mdmHrEmplOrgService.deleteByUserIds(userIds);
            mdmHrEmplOrgService.saveBatch(emplOrgList);
        }
        if (CollUtil.isNotEmpty(emplRankList)) {
            List<String> userIds = emplRankList.stream().map(MdmHrEmplRank::getPernr).distinct().toList();
            mdmHrEmplRankService.deleteByUserIds(userIds);
            mdmHrEmplRankService.saveBatch(emplRankList);
        }

        return true;
    }

    @Override
    public boolean receiveHrOrgData(List<MdmHrOrgVO> mdmHrOrgVOS) {
        List<MdmHrOrgBasic> orgBasicList = new ArrayList<>();
        List<MdmHrOrgAttr> orgAttrList = new ArrayList<>();
        List<MdmHrOrgRelation> orgRelationList = new ArrayList<>();
        mdmHrOrgVOS.forEach(mdmHrOrgVO -> {
            IdocInfo idocInfo = mdmHrOrgVO.getIdocInfo();
            String serial = idocInfo.getSerial();
            List<MdmHrOrgBasic> originBasicList = mdmHrOrgVO.getMdmHrOrgBasicList();
            if (CollUtil.isNotEmpty(originBasicList)) {
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrOrgBasic> serialList = mdmHrOrgBasicService.getSerial(originBasicList, serial);
                //找到后发先至的数据
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrOrgBasic> filterList = originBasicList.stream()
                        .filter(f1 -> serialList.stream().noneMatch(f2 ->
                                ObjectUtil.equals(f1.getObjid(), f2.getObjid()) &&
                                        ObjectUtil.equals(f1.getOtype(), f2.getOtype()) &&
                                        DateUtil.compare(f1.getBegda(), f2.getBegda()) == 0 &&
                                        DateUtil.compare(f1.getEndda(), f2.getEndda()) == 0
                        )).toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    orgBasicList.addAll(filterList);
                }
            }
            List<MdmHrOrgAttr> originAttrList = mdmHrOrgVO.getMdmHrOrgAttrList();
            if (CollUtil.isNotEmpty(originAttrList)) {
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrOrgAttr> serialList = mdmHrOrgAttrService.getSerial(originAttrList, serial);
                //找到后发先至的数据
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrOrgAttr> filterList = originAttrList.stream()
                        .filter(f1 -> serialList.stream().noneMatch(f2 ->
                                ObjectUtil.equals(f1.getObjid(), f2.getObjid()) &&
                                        ObjectUtil.equals(f1.getOtype(), f2.getOtype()) &&
                                        DateUtil.compare(f1.getBegda(), f2.getBegda()) == 0 &&
                                        DateUtil.compare(f1.getEndda(), f2.getEndda()) == 0
                        )).toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    orgAttrList.addAll(filterList);
                }
            }
            List<MdmHrOrgRelation> originRelationList = mdmHrOrgVO.getMdmHrOrgRelationList();
            if (CollUtil.isNotEmpty(originRelationList)) {
                //解决先发后至的数据，通过idoc的serial的大小来判断顺序，数据库存的是后发先至的数据
                List<MdmHrOrgRelation> serialList = mdmHrOrgRelationService.getSerial(originRelationList, serial);
                //找到后发先至的数据
                //剔除掉后发先至的数据对应的员工号，这部分数据忽略掉不需要保存，因为数据已经保存的是最新修改的数据
                List<MdmHrOrgRelation> filterList = originRelationList.stream()
                        .filter(f1 -> serialList.stream().noneMatch(f2 ->
                                ObjectUtil.equals(f1.getObjid(), f2.getObjid()) &&
                                        ObjectUtil.equals(f1.getOtype(), f2.getOtype()) &&
                                        DateUtil.compare(f1.getBegda(), f2.getBegda()) == 0 &&
                                        DateUtil.compare(f1.getEndda(), f2.getEndda()) == 0
                        )).toList();
                if (CollUtil.isNotEmpty(filterList)) {
                    filterList.forEach(f -> f.setSerial(serial));
                    orgRelationList.addAll(filterList);
                }
            }
        });
        if (CollUtil.isNotEmpty(orgBasicList)) {
            mdmHrOrgBasicService.saveOrUpdate(orgBasicList);
        }
        if (CollUtil.isNotEmpty(orgAttrList)) {
            mdmHrOrgAttrService.saveOrUpdate(orgAttrList);
        }
        if (CollUtil.isNotEmpty(orgRelationList)) {
            mdmHrOrgRelationService.saveOrUpdate(orgRelationList);
        }
        return true;
    }

    @Override
    public List<SysHrUser> getUpdatedHrUserData(Date someday) {
        Set<String> userList = new LinkedHashSet<>();
        //先根据someday去SAP HR IDOC信息表中查询变更日期等于someday的数据，以及someday在有效期的数据
        List<MdmHrEmplBasic> basicUsers = mdmHrEmplBasicService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(basicUsers)) {
            userList.addAll(basicUsers.stream().map(MdmHrEmplBasic::getPernr).toList());
        }
        List<MdmHrEmplComm> commUsers = mdmHrEmplCommService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(commUsers)) {
            userList.addAll(commUsers.stream().map(MdmHrEmplComm::getPernr).toList());
        }
        List<MdmHrEmplRank> rankUsers = mdmHrEmplRankService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(rankUsers)) {
            userList.addAll(rankUsers.stream().map(MdmHrEmplRank::getPernr).toList());
        }
        List<MdmHrEmplOrg> orgUsers = mdmHrEmplOrgService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(orgUsers)) {
            userList.addAll(orgUsers.stream().map(MdmHrEmplOrg::getPernr).toList());
        }
        List<MdmHrEmplStatus> statusUsers = mdmHrEmplStatusService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(statusUsers)) {
            userList.addAll(statusUsers.stream().map(MdmHrEmplStatus::getPernr).toList());
        }
        List<MdmHrEmplIdentity> identityUsers = mdmHrEmplIdentityService.getBySomeday(someday);
        if (CollUtil.isNotEmpty(identityUsers)) {
            userList.addAll(identityUsers.stream().map(MdmHrEmplIdentity::getPernr).toList());
        }
        if (userList.isEmpty()) {
            return ListUtil.empty();
        }
        //在根据员工工号去SAP HR IDOC信息表中查询someday在有效期的数据 将员工信息组装成SysHrUser返回
        List<SysHrUser> hrUsers = userList.stream().distinct().map(s -> {
            SysHrUser sysHrUser = new SysHrUser();
            sysHrUser.setUserId(s);
            //默认离职状态，后续如果有查询到valid的用户，会改成在职状态
            sysHrUser.setHrStatus(Integer.valueOf(UserConstants.USER_DISABLE));
            //默认未删除
            sysHrUser.setIsDeleted(Integer.valueOf(UserConstants.NORMAL));
            sysHrUser.setDatasource(UserConstants.USER_SOURCE_HR);
            return sysHrUser;
        }).toList();
        //员工入离调转信息
        List<MdmHrEmplStatus> userStatusData = mdmHrEmplStatusService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userStatusData)) {
            userStatusData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            //员工状态 3表示在职
                            if (UserConstants.SAP_USER_ENABLE_FLAG.equals(s.getStat2())) {
                                targetUser.setHrStatus(Integer.valueOf(UserConstants.NORMAL));
                            }
                        }
                );
            });
        }
        //员工基本信息
        List<MdmHrEmplBasic> userBasicData = mdmHrEmplBasicService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userBasicData)) {
            userBasicData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            //员工姓名
                            targetUser.setUserName(s.getNachn());
                            //性别
                            targetUser.setSex(s.getGesch());
                        }
                );
            });
        }
        //员工组织信息
        List<MdmHrEmplOrg> userOrgData = mdmHrEmplOrgService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userOrgData)) {
            userOrgData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            //公司代码
                            targetUser.setBukrs(s.getBukrs());
                            //HR部门
                            targetUser.setDeptId(s.getOrgeh());
                            //成本中心
                            targetUser.setCostCenter(s.getKostl());
                            //职位-主岗
                            targetUser.setMainJob(s.getPlans());
                        }
                );
            });
        }
        //员工身份信息
        List<MdmHrEmplIdentity> userIdentityData = mdmHrEmplIdentityService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userIdentityData)) {
            userIdentityData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            String type = s.getIctyp();
                            if (UserConstants.SAP_USER_IDENTITY_CODE.equals(type)) {//身份证
                                targetUser.setIdentityCode(s.getIcnum());
                            } else if (UserConstants.SAP_USER_PASSPORT.equals(type)) {//护照
                                targetUser.setIdentityCode(s.getZhrhzh());
                            } else if (UserConstants.SAP_USER_IDENTITY_TAIWAN.equals(type)) {
                                targetUser.setIdentityCode(s.getZhrtwid());
                            }
                        }
                );
            });
        }
        //员工职级信息
        List<MdmHrEmplRank> userRankData = mdmHrEmplRankService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userRankData)) {
            userRankData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            //员工职级
                            targetUser.setEmpLevel(s.getPersk());
                            //员工职级描述
                            targetUser.setEmpLevelTxt(UserRank.getRankDesc(s.getPersk()));
                        }
                );
            });
        }
        //员工通讯信息
        List<MdmHrEmplComm> userCommData = mdmHrEmplCommService.getValidUserByHrUserId(userList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(userCommData)) {
            userCommData.forEach(s -> {
                Optional<SysHrUser> targetUserOptional = hrUsers.stream()
                        .filter(user -> user.getUserId().equals(s.getPernr()))
                        .findFirst();
                targetUserOptional.ifPresent(
                        targetUser -> {
                            if (UserConstants.SAP_USER_COMM_PHONE.equals(s.getUsrty())) {
                                //手机号
                                targetUser.setPhone(s.getUsrid());
                            } else if (UserConstants.SAP_USER_COMM_EMAIL.equals(s.getUsrty())) {
                                //邮箱
                                targetUser.setEmail(s.getUsridLong());
                            }
                        }
                );
            });
        }
        return hrUsers;
    }

    @Override
    public List<SysDept> getUpdatedHrOrgData(Date someday) {
        Set<String> orgList = new LinkedHashSet<>();
        //1.查询需要更新的组织基础信息 变更时间=someday 并且 开始生效时间=someday
        List<MdmHrOrgBasic> basicOrgData = mdmHrOrgBasicService.getUpdatedData(someday);
        if (CollUtil.isNotEmpty(basicOrgData)) {
            orgList.addAll(basicOrgData.stream().map(MdmHrOrgBasic::getObjid).toList());
        }
        //2.查询有效期内的组织关联信息 变更时间=someday 并且 开始生效时间=someday
        List<MdmHrOrgRelation> relationOrgData = mdmHrOrgRelationService.getUpdatedData(someday);
        if (CollUtil.isNotEmpty(relationOrgData)) {
            orgList.addAll(relationOrgData.stream().map(MdmHrOrgRelation::getObjid).toList());
        }
        //3.查询有效期内的组织属性信息 变更时间=someday 并且 开始生效时间=someday
        List<MdmHrOrgAttr> attrOrgData = mdmHrOrgAttrService.getUpdatedData(someday);
        if (CollUtil.isNotEmpty(attrOrgData)) {
            orgList.addAll(attrOrgData.stream().map(MdmHrOrgAttr::getObjid).toList());
        }
        if (CollUtil.isEmpty(orgList)) {
            return ListUtil.empty();
        }
        List<SysDept> sysDeptList = orgList
                .stream()
                .distinct()
                .map(s -> {
                    SysDept sysDept = new SysDept();
                    sysDept.setDeptId(s);
                    //默认status=1标识停用
                    sysDept.setStatus(UserConstants.DEPT_DISABLE);
                    sysDept.setDelFlag(UserConstants.NORMAL);
                    sysDept.setDatasource(UserConstants.USER_SOURCE_HR);
                    return sysDept;
                }).toList();
        //查询有效期内的组织基本信息数据
        List<MdmHrOrgBasic> orgBasicList = mdmHrOrgBasicService.getValidOrgByOrgIds(orgList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(orgBasicList)) {
            //将sysDeptList和orgBasicList按照deptId=objid进行关联
            sysDeptList.forEach(sysDept -> {
                Optional<MdmHrOrgBasic> targetOrgOptional = orgBasicList.stream()
                        .filter(org -> Objects.equals(sysDept.getDeptId().toString(), org.getObjid()))
                        .findFirst();
                targetOrgOptional.ifPresent(targetOrg -> {
                    sysDept.setStatus(UserConstants.DEPT_NORMAL);
                    //组织名称
                    sysDept.setDeptName(targetOrg.getStext());
                });
            });
        }
        //查询有效期内的组织关系数据 取relat=003组织上下级关系  rsign=A 表示的是组织的上级
        List<MdmHrOrgRelation> orgRelationList = mdmHrOrgRelationService.getValidOrgByOrgIds(orgList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(orgRelationList)) {
            sysDeptList.forEach(sysDept -> {
                Optional<MdmHrOrgRelation> targetOrgOptional = orgRelationList.stream()
                        .filter(org -> Objects.equals(sysDept.getDeptId(), org.getObjid()))
                        .findFirst();
                targetOrgOptional.ifPresent(
                        targetOrg ->
                                sysDept.setParentId(targetOrg.getSobid())//上级组织
                );
            });
        }
        //根据ORGID查询有效的组织负责人
        List<MdmHrOrgRelation> orgDirectorList = mdmHrOrgRelationService.getValidOrgLeaderByOrgIds(orgList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(orgDirectorList)) {
            Map<String, String> orgDirectorMap = new HashMap<>();
            //组织负责人赋值,先根据组织查询有效的组织负责人
            List<String> rankList = orgDirectorList.stream().map(MdmHrOrgRelation::getObjid).toList();
            //根据OBJID在ZSGHR0001中找主岗下的员工
            List<SysHrUser> users = sysHrUserService.getUserByMainJob(rankList);
            if (CollUtil.isNotEmpty(users)) {
                orgDirectorList.forEach(orgDirector -> {
                    //根据职级ID去user表的主岗去查
                    Optional<SysHrUser> syshrUser = users.stream()
                            .filter(f -> f.getMainJob().equals(orgDirector.getObjid()))
                            .findFirst();
                    //把组织ID和组织负责人做为key/value组装到map中  这里的sobid才是组织ID
                    syshrUser.ifPresent(targetUser -> orgDirectorMap.put(orgDirector.getSobid(), targetUser.getUserId()));
                });
            }
            sysDeptList.forEach(sysDept -> sysDept.setLeader(orgDirectorMap.get(sysDept.getDeptId())));

        }
        //查询有效期内的组织属性数据
        List<MdmHrOrgAttr> orgAttrList = mdmHrOrgAttrService.getValidOrgByOrgIds(orgList.stream().toList(), someday);
        if (CollUtil.isNotEmpty(orgAttrList)) {
            sysDeptList.forEach(sysDept -> {
                Optional<MdmHrOrgAttr> targetOrgOptional = orgAttrList.stream()
                        .filter(org -> ObjectUtil.equals(org.getObjid(), sysDept.getDeptId()))
                        .findFirst();
                targetOrgOptional.ifPresent(targetOrg -> {
                    //部门层级赋值
                    sysDept.setDeptLevel(targetOrg.getZhrzzcjid());
                    //部门层级描述赋值
                    sysDept.setDeptLevelTxt(targetOrg.getZhrzzcjms());
                });
            });
        }
        return sysDeptList;
    }
}
