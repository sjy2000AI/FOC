package cn.wilmar.work.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.work.domain.PositionDesc;
import cn.wilmar.work.domain.PositionPermit;
import cn.wilmar.work.domain.vo.EasyPost;
import cn.wilmar.work.domain.vo.TypePost;
import cn.wilmar.work.mapper.PositionDescMapper;
import cn.wilmar.work.mapper.PositionPermitMapper;
import cn.wilmar.work.service.IPositionDescService;
import cn.wilmar.work.service.IPositionPermitService;
import cn.wilmar.work.service.IPositionUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysDept;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 岗位权限Service业务层处理
 *
 * @author kongjie
 * @date 2023-11-21
 */
@Service
public class PositionPermitServiceImpl extends ServiceImpl<PositionPermitMapper, PositionPermit> implements IPositionPermitService
{
    @Autowired
    private PositionPermitMapper positionPermitMapper;

    @Autowired
    private PositionDescMapper positionDescMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    @Autowired
    private IPositionDescService iPositionDescService;

    @Autowired
    private IPositionUserService positionUserService;

    /**
     * 查询岗位权限
     *
     * @param id 岗位权限主键
     * @return 岗位权限
     */
    @Slave
    @Override
    public PositionPermit selectPositionPermitById(String id)
    {
        return positionPermitMapper.selectPositionPermitById(id);
    }

    /**
     * 查询岗位权限列表
     *
     * @param positionPermit 岗位权限
     * @return 岗位权限
     */
    @Slave
    @Override
    public List<PositionPermit> selectPositionPermitList(PositionPermit positionPermit)
    {
        List<Long> deptIdList = new ArrayList<>();
        if (positionPermit.getDeptId() != null) {
            deptIdList.add(positionPermit.getDeptId());
            FopSysDept sysDept = new FopSysDept();
            sysDept.setParentId(positionPermit.getDeptId());
            List<FopSysDept> sysDeptList = remoteFopSystemService.listDept(sysDept, SecurityConstants.INNER).getData();
            if (CollUtil.isNotEmpty(sysDeptList)) {
                for (FopSysDept item : sysDeptList) {
                    deptIdList.add(item.getDeptId());
                }
            }
            String deptIdListStr = deptIdList.stream().map(Object::toString)
                    .collect(Collectors.joining(","));
            positionPermit.setDeptIdList(deptIdListStr);
        }

        List<PositionPermit> positionPermitList = positionPermitMapper.selectPositionPermitList(positionPermit);

        for(PositionPermit item : positionPermitList){
            //设置用户相关信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(item.getUserCode(), SecurityConstants.INNER).getData();
            if(user != null){
                item.setDeptName(user.getMyDept());
                item.setMyTeam(user.getMyTeam());
                item.setNickName(user.getNickName());
                item.setTel(user.getPhonenumber());
                //设置主、兼、跨岗
                List<TypePost> typePostList = positionPermitMapper.selectTypePostListByUserCode(item.getUserCode());
                //对typePostList进行组装
                List<EasyPost> zhuPostList = new ArrayList<>();
                List<EasyPost> kuaPostList = new ArrayList<>();
                List<EasyPost> jianPostList = new ArrayList<>();
                for (TypePost ty : typePostList){
                    if (ty != null && ty.getZhuName() != null){
                        String zhuName = ty.getZhuName();
                        String postName = "";
                        if (!ObjectUtils.isEmpty(zhuName)) {
                            PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, zhuName).one();
                            if (desc!=null) {
                                postName = desc.getPostName();
                            }
                        }
                        zhuPostList.add(new EasyPost(ty.getZhuId(), ty.getZhuName(),postName, ty.getZhuPostion(), ty.getZhuMaturity()));
                    }
                    if (ty != null && ty.getKuaName() != null){
                        String kuaName = ty.getKuaName();
                        String postName = "";
                        if (!ObjectUtils.isEmpty(kuaName)) {
                            PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, kuaName).one();
                            if (desc!=null) {
                                postName = desc.getPostName();
                            }
                        }
                        kuaPostList.add(new EasyPost(ty.getKuaId(), ty.getKuaName(), postName,ty.getKuaPostion(), ty.getKuaMaturity()));
                    }
                    if (ty != null && ty.getJianName() != null){
                        String jianName = ty.getJianName();
                        String postName = "";
                        if (!ObjectUtils.isEmpty(jianName)) {
                            PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, jianName).one();
                            if (desc!=null) {
                                postName = desc.getPostName();
                            }
                        }
                        jianPostList.add(new EasyPost(ty.getJianId(), ty.getJianName(),postName, ty.getJianPostion(), ty.getJianMaturity()));
                    }
                }
                item.setZhuList(zhuPostList);
                item.setKuaList(kuaPostList);
                item.setJianList(jianPostList);
            }
        }
        return positionPermitList;
    }

    @Override
    public PositionPermit getByUserCode(String id,String keyword) {
        PositionPermit item = getById(id);
        //设置用户相关信息
        FopSysUser user = remoteFopSystemService.getUserByUserCode(item.getUserCode(), SecurityConstants.INNER).getData();
        if(user != null){
            item.setDeptName(user.getMyDept());
            item.setMyTeam(user.getMyTeam());
            item.setNickName(user.getNickName());
            item.setTel(user.getPhonenumber());
            //设置主、兼、跨岗
            List<TypePost> typePostList = positionPermitMapper.selectTypePostListByUserCode(item.getUserCode());
            //对typePostList进行组装
            List<EasyPost> zhuPostList = new ArrayList<>();
            List<EasyPost> kuaPostList = new ArrayList<>();
            List<EasyPost> jianPostList = new ArrayList<>();
            for (TypePost ty : typePostList){
                if (ty != null && ty.getZhuName() != null){
                    String zhuName = ty.getZhuName();
                    String postName = "";
                    if (!ObjectUtils.isEmpty(zhuName)) {
                        PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, zhuName).one();
                        if (desc!=null) {
                            postName = desc.getPostName();
                        }
                    }
                    if (ObjectUtils.isEmpty(keyword) || "null".equals(keyword)) {
                        zhuPostList.add(new EasyPost(ty.getZhuId(), ty.getZhuName(),postName, ty.getZhuPostion(), ty.getZhuMaturity()));
                    }else {
                        String[] split = keyword.split(",");
                        for (String s : split) {
                            if (zhuName.contains(s)) {
                                zhuPostList.add(new EasyPost(ty.getZhuId(), ty.getZhuName(),postName, ty.getZhuPostion(), ty.getZhuMaturity()));
                            }
                        }

                    }
                }
                if (ty != null && ty.getKuaName() != null){
                    String kuaName = ty.getKuaName();
                    String postName = "";
                    if (!ObjectUtils.isEmpty(kuaName)) {
                        PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, kuaName).one();
                        if (desc!=null) {
                            postName = desc.getPostName();
                        }
                    }
                    if (ObjectUtils.isEmpty(keyword)|| "null".equals(keyword)) {
                        kuaPostList.add(new EasyPost(ty.getKuaId(), ty.getKuaName(), postName,ty.getKuaPostion(), ty.getKuaMaturity()));
                    }else {
                        String[] split = keyword.split(",");
                        for (String s : split) {
                            if (kuaName.contains(s)) {
                                kuaPostList.add(new EasyPost(ty.getKuaId(), ty.getKuaName(), postName,ty.getKuaPostion(), ty.getKuaMaturity()));
                            }
                        }
                    }
                }
                if (ty != null && ty.getJianName() != null){
                    String jianName = ty.getJianName();
                    String postName = "";
                    if (!ObjectUtils.isEmpty(jianName)) {
                        PositionDesc desc = iPositionDescService.lambdaQuery().eq(PositionDesc::getPostDesc, jianName).one();
                        if (desc!=null) {
                            postName = desc.getPostName();
                        }
                    }
                    if (ObjectUtils.isEmpty(keyword)|| "null".equals(keyword)) {
                        jianPostList.add(new EasyPost(ty.getJianId(), ty.getJianName(),postName, ty.getJianPostion(), ty.getJianMaturity()));
                    }else {
                        String[] split = keyword.split(",");
                        for (String s : split) {
                            if (jianName.contains(s)) {
                                jianPostList.add(new EasyPost(ty.getJianId(), ty.getJianName(),postName, ty.getJianPostion(), ty.getJianMaturity()));
                            }
                        }
                    }
                }
            }
            item.setZhuList(zhuPostList);
            item.setKuaList(kuaPostList);
            item.setJianList(jianPostList);
        }
        return item;
    }
    /**
     * 查询岗位权限导出列表
     *
     * @param positionPermit 岗位权限
     * @return 岗位权限
     */
    @Slave
    @Override
    public List<PositionPermit> selectPositionPermitListExport(PositionPermit positionPermit)
    {
        List<PositionPermit> positionPermitList = positionPermitMapper.selectPositionPermitListExport(positionPermit);
        for(PositionPermit item : positionPermitList){
            //设置用户相关信息
            FopSysUser user = remoteFopSystemService.getUserByUserCode(item.getUserCode(), SecurityConstants.INNER).getData();
            if(user != null){
                item.setDeptName(user.getMyDept());
                item.setMyTeam(user.getMyTeam());
                item.setNickName(user.getNickName());
                item.setTel(user.getPhonenumber());
            }
        }
        return positionPermitList;
    }

    /**
     * 新增岗位权限
     *
     * @param positionPermit 岗位权限
     * @return 结果
     */
    @Override
    public int insertPositionPermit(PositionPermit positionPermit)
    {
        positionPermit.setCreateTime(DateUtils.getNowDate());
        positionPermit.setCreateBy(SecurityContextHolder.getUserName());
        return positionPermitMapper.insertPositionPermit(positionPermit);
    }

    /**
     * 修改岗位权限
     *
     * @param positionPermit 岗位权限
     * @return 结果
     */
    @Override
    public int updatePositionPermit(PositionPermit positionPermit)
    {
        positionPermit.setUpdateTime(DateUtils.getNowDate());
        positionPermit.setUpdateBy(SecurityContextHolder.getUserName());
        return positionPermitMapper.updatePositionPermit(positionPermit);
    }

    /**
     * 批量删除岗位权限
     *
     * @param ids 需要删除的岗位权限主键
     * @return 结果
     */
    @Override
    public int deletePositionPermitByIds(String[] ids)
    {
        int result= positionPermitMapper.deletePositionPermitByIds(ids);
        positionUserService.updateDataList();
        return result;
    }

    /**
     * 删除岗位权限信息
     *
     * @param id 岗位权限主键
     * @return 结果
     */
    @Override
    public int deletePositionPermitById(String id)
    {
        return positionPermitMapper.deletePositionPermitById(id);
    }

    /**
     * 保存对应的主岗信息
     * @author KongJie
     */
    public int zhu_savePermit(PositionPermit positionPermit) {
        String userCode = positionPermit.getUserCode();

        // 处理主岗（postCode=1）
        processPositionType(userCode, "1", positionPermit.getZhuList(), positionPermit);
        // 处理跨岗（postCode=2）
        processPositionType(userCode, "2", positionPermit.getKuaList(), positionPermit);
        // 处理兼岗（postCode=3）
        processPositionType(userCode, "3", positionPermit.getJianList(), positionPermit);

        //处理同步
        positionUserService.updateDataList();

        return 1; // 可根据实际情况返回影响行数
    }


    private void processPositionType(String userCode, String postCode, List<EasyPost> inputList, PositionPermit source) {
        inputList = inputList != null ? inputList : Collections.emptyList();

        // 获取数据库现有记录
        List<PositionPermit> existingList = positionPermitMapper.selectByUserCodeAndPostCode(userCode, postCode);
        Map<String, PositionPermit> existingMap = existingList.stream()
                .collect(Collectors.toMap(PositionPermit::getPostDesc, p -> p));

        Map<String, EasyPost> inputMap = inputList.stream()
                .collect(Collectors.toMap(EasyPost::getPostDesc, p -> p));

        // 处理新增
        List<PositionPermit> toInsert = new ArrayList<>();
        for (EasyPost easyPost : inputList) {
            if (!existingMap.containsKey(easyPost.getPostDesc())) {
                toInsert.add(createPermit(source, easyPost, postCode));
            }
        }
        if (!toInsert.isEmpty()) {
            positionPermitMapper.insertBatch(toInsert);
        }

        // 处理删除
        List<String> toDeleteIds = existingList.stream()
                .filter(p -> !inputMap.containsKey(p.getPostDesc()))
                .map(PositionPermit::getPostDesc)
                .collect(Collectors.toList());
        if (!toDeleteIds.isEmpty()) {
            positionPermitMapper.deleteByUserCodeAndPostIds(userCode, postCode, toDeleteIds);
        }

        // 处理更新
        List<PositionPermit> toUpdate = new ArrayList<>();
        for (EasyPost easyPost : inputList) {
            PositionPermit existing = existingMap.get(easyPost.getPostDesc());
            if (existing != null && isUpdated(existing, easyPost)) {
                PositionPermit updated = createPermit(source, easyPost, postCode);
                updated.setId(existing.getId()); // 设置主键以执行更新
                toUpdate.add(updated);
            }
        }
        if (!toUpdate.isEmpty()) {
            updateBatchById(toUpdate);
        }
    }

    public int zhu_savePermitXiu(PositionPermit positionPermit) {
        String userCode = positionPermit.getUserCode();

        // 处理主岗（postCode=1）
        processPositionTypeXiu(userCode, "1", positionPermit.getZhuList(), positionPermit);
        // 处理跨岗（postCode=2）
        processPositionTypeXiu(userCode, "2", positionPermit.getKuaList(), positionPermit);
        // 处理兼岗（postCode=3）
        processPositionTypeXiu(userCode, "3", positionPermit.getJianList(), positionPermit);

        //处理同步
        positionUserService.updateDataList();

        return 1; // 可根据实际情况返回影响行数
    }

    private void processPositionTypeXiu(String userCode, String postCode, List<EasyPost> inputList,
                                      PositionPermit source) {
        inputList = inputList != null ? inputList : Collections.emptyList();

        // 获取数据库现有记录
        List<PositionPermit> existingList = positionPermitMapper.selectByUserCodeAndPostCode(userCode, postCode);
        Map<String, PositionPermit> existingMap = existingList.stream()
                .collect(Collectors.toMap(PositionPermit::getPostDesc, p -> p));

        // 处理更新
        List<PositionPermit> toUpdate = new ArrayList<>();
        for (EasyPost easyPost : inputList) {
            PositionPermit existing = existingMap.get(easyPost.getPostDesc());
            if (existing != null && isUpdated(existing, easyPost)) {
                PositionPermit updated = createPermit(source, easyPost, postCode);
                updated.setId(existing.getId());
                toUpdate.add(updated);
            }
        }
        if (!toUpdate.isEmpty()) {
            updateBatchById(toUpdate);
        }
    }

    private PositionPermit createPermit(PositionPermit source, EasyPost easyPost, String postCode) {
        PositionPermit permit = new PositionPermit();
        permit.setUserCode(source.getUserCode());
        permit.setNickName(source.getNickName());
        permit.setTel(source.getTel());
        permit.setDeptId(source.getDeptId());
        permit.setDeptName(source.getDeptName());
        permit.setMyTeam(source.getMyTeam());
        permit.setPostCode(postCode);
        permit.setPostId(easyPost.getPostId());
        permit.setPostDesc(easyPost.getPostDesc());
        permit.setPostPostion(easyPost.getPostPosition());
        permit.setPostMaturity(easyPost.getPostMaturity());
        permit.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        return permit;
    }

    private boolean isUpdated(PositionPermit existing, EasyPost input) {
        return !Objects.equals(existing.getPostDesc(), input.getPostDesc()) ||
                !Objects.equals(existing.getPostPostion(), input.getPostPosition()) ||
                !Objects.equals(existing.getPostMaturity(), input.getPostMaturity());
    }




    @Override
    public int zhu_delete(String usercode, String postcode, String[] ids) {
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        int result=positionPermitMapper.zhu_delete(usercode,postcode,ids,userName);
        positionUserService.updateDataList();
        return result;
    }

    @Override
    public int kua_delete(String usercode, String postcode, String[] ids) {
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        return positionPermitMapper.zhu_delete(usercode,postcode,ids,userName);
    }

    @Slave
    @Override
    public List<PositionPermit> listByPostDescs(List<String> nodeList) {
        LambdaQueryWrapper<PositionPermit> permitLambdaQueryWrapper = new LambdaQueryWrapper<>();
        permitLambdaQueryWrapper.in(PositionPermit::getPostDesc, nodeList);
        return super.list(permitLambdaQueryWrapper);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importPermit(List<PositionPermit> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(PositionPermit positionPermit :dataList){
                String postCode = positionPermit.getPostCode();
                String userCode =positionPermit.getUserCode();
                String postDesc=positionPermit.getPostDesc();
                if (!"1".equals(postCode) &&!"2".equals(postCode) &&!"3".equals(postCode)) {
                    throw new IllegalArgumentException("岗位类型必须为主岗、跨岗或兼岗" );
                }
                String postMaturity=positionPermit.getPostMaturity();
                if (!"成熟".equals(postMaturity) &&!"一般".equals(postMaturity)) {
                    throw new IllegalArgumentException("岗位成熟度必须为成熟或一般");
                }
                String postDao =positionPermit.getIsDao();
                R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUserCode(positionPermit.getUserCode(), SecurityConstants.INNER);
                if (wuxSysUser == null || wuxSysUser.getData() == null) {
                    throw new IllegalArgumentException("用户编码错误或不存在，用户代码为：" + positionPermit.getUserCode());
                }
                if("3".equals(postDao)){
                    if (positionPermit.getId() == null || "".equals(positionPermit.getId())) {
                        throw new ServiceException("没有唯一ID，禁止删除操作");
                    }
                    PositionPermit positionPermit1=positionPermitMapper.selectPositionPermitById(positionPermit.getId());
                    if (positionPermit1 == null) {
                        throw new ServiceException("存在已删除数据,请勿重复操作");
                    }
                    String usercode=positionPermit1.getUserCode();
                    String postcode=positionPermit1.getPostCode();
                    String postdesc=positionPermit1.getPostDesc();
                    if (postCode == null ||!postCode.equals(postcode) ||
                            userCode == null ||!userCode.equals(usercode) ||
                            postDesc == null ||!postDesc.equals(postdesc)) {
                        throw new ServiceException("删除信息不一致，禁止删除操作");
                    } else {
                        positionPermitMapper.deletePositionPermitById(positionPermit.getId());
                    }
                } else if ("1".equals(postDao)) {
                    int result =positionPermitMapper.checkName(userCode,postDesc);
                    if(result>0){
                        throw new ServiceException("已有岗位，禁止新增");
                    }
                    positionPermit.setDeptId(wuxSysUser.getData().getDeptId());
                    positionPermit.setMyTeam(wuxSysUser.getData().getMyTeam());
                    PositionDesc positionDesc =positionDescMapper.selectpermit(positionPermit.getPostDesc());
                    if (positionDesc == null) {
                        throw new ServiceException("岗位代码非法值，请修改岗位代码");
                    }
                    positionPermit.setPostId(positionDesc.getPostId());
                    positionPermit.setCreateBy(wuxSysUser.getData().getUserName());
                    positionPermit.setUpdateBy(wuxSysUser.getData().getUserName());
                    positionPermit.setPostPostion(positionDesc.getPostPosition());
                    positionPermitMapper.insertPositionPermit(positionPermit);
//                    super.save(positionPermit);
                } else if ("2".equals(postDao)) {
                    if("".equals(positionPermit.getId())||positionPermit.getId() == null){
                        throw new ServiceException("没有唯一ID，禁止修改操作");
                    }
                    PositionPermit positionPermit1=positionPermitMapper.selectPositionPermitById(positionPermit.getId());
                    if (positionPermit1 == null) {
                        throw new ServiceException("唯一ID错误，无法修改");
                    }
                    String usercode=positionPermit1.getUserCode();
                    String postcode=positionPermit1.getPostCode();
                    String postdesc=positionPermit1.getPostDesc();
                    if (postCode.equals(postcode)&&userCode.equals(usercode)&&postDesc.equals(postdesc)) {
                        positionPermit.setDeptId(wuxSysUser.getData().getDeptId());
                        positionPermit.setMyTeam(wuxSysUser.getData().getMyTeam());
                        PositionDesc positionDesc =positionDescMapper.selectpermit(positionPermit.getPostDesc());
                        if (positionDesc == null) {
                            throw new ServiceException("岗位代码非法值，请修改岗位代码");
                        }
                        positionPermit.setPostId(positionDesc.getPostId());
                        positionPermit.setUpdateBy(wuxSysUser.getData().getUserName());
                        positionPermit.setUpdateTime(DateUtils.getNowDate());
                        positionPermit.setPostPostion(positionDesc.getPostPosition());
                        positionPermitMapper.updatePositionPermit(positionPermit);
                    } else {
                        throw new ServiceException("修改信息不一致，禁止修改操作");
                    }
                }else {
                    throw new ServiceException("导入类型不合法，无法进行对应的业务操作");
                }
            }
            return "excel导入成功！";
        }catch(Exception e){
            log.error("问题",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            String errorMsg=e.getMessage();
            return "excel导入失败！异常信息："+errorMsg;
        }
    }

}
