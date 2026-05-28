package cn.wilmar.train.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.train.domain.Certificates;
import cn.wilmar.train.domain.CertificateStats;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.date.DateUtil;
import com.ruoyi.common.datascope.annotation.FopDataScope;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import cn.wilmar.train.domain.Certificate;
import cn.wilmar.train.mapper.CertificateMapper;
import cn.wilmar.train.service.ICertificateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 岗位资质Service业务层处理
 *
 * @author kongjie
 * @date 2024-03-05
 */
@Service
public class CertificateServiceImpl extends ServiceImpl<CertificateMapper, Certificate> implements ICertificateService
{
    @Autowired
    private CertificateMapper certificateMapper;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    private static final Logger log = LoggerFactory.getLogger(CertificateServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 岗位资质主键
     * @return 岗位资质
     */
    @Override
    public Certificate selectCertificateById(String id) {
        return certificateMapper.selectCertificateById(id);
    }

    /**
     * 查询列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质
     */
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u",model="train")
    public List<Certificate> selectCertificateList(Certificate certificate) {
        Long numStart = certificate.getNumStart();
        Long numEnd = certificate.getNumEnd();
        String searchStr = null;
        if (numStart != null && numEnd != null){
            searchStr = " effective_left > " + numStart + " and effective_left < " + numEnd+" ";
        }
        else if(numStart == null && numEnd != null){
            searchStr = " effective_left < " + numEnd+" ";
        } else if (numStart != null && numEnd == null) {
            searchStr = "  effective_left > " + numStart+" ";
        }
        certificate.setSearchStr(searchStr);
        List<Certificate> certificateList = certificateMapper.selectCertificateList(certificate,fopSystemSchema);
        for(Certificate item : certificateList){
            String certificateLevel = item.getCertificateLevel();
            if (ObjectUtil.isEmpty(certificateLevel)) {
                item.setCertificateLevel(null);
            }
            if (!ObjectUtil.isEmpty(item.getEffectiveStart())) {
                updateLeft(item);
            }
            fullfillUsers(item);
        }
        return certificateList;
    }

    /**
     * 查询列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质
     */
    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u",model="train")
    public List<Certificate> selectCertificateListNew(Certificate certificate) {
        Long numStart = certificate.getNumStart();
        Long numEnd = certificate.getNumEnd();
        String searchStr = null;
        if (numStart != null && numEnd != null){
            searchStr = " effective_left > " + numStart + " and effective_left < " + numEnd+" ";
        }
        else if(numStart == null && numEnd != null){
            searchStr = " effective_left < " + numEnd+" ";
        } else if (numStart != null && numEnd == null) {
            searchStr = "  effective_left > " + numStart+" ";
        }
        certificate.setSearchStr(searchStr);
        List<Certificate> certificateList = certificateMapper.selectCertificateListNew(certificate,fopSystemSchema);
        for(Certificate item : certificateList){
            if (!ObjectUtil.isEmpty(item.getEffectiveStart())) {
                updateLeft(item);
            }
            fullfillUsers(item);
        }
        return certificateList;
    }
    /**
     * 新增
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    @Override
    public boolean insertCertificate(Certificate certificate) {
        String userName = certificate.getUserName();
        List<Certificate> certificateList = certificateMapper.getDataByUserName(userName,certificate.getCertificateName());
        for (Certificate certificate1 : certificateList) {
            if (certificate.getIsPassed().equals("1")) {
                LambdaUpdateWrapper<Certificate> wrapper = new LambdaUpdateWrapper<>();
                wrapper.set(Certificate::getIsSend,1);
                wrapper.set(Certificate::getIsEmailSend,1);
                wrapper.eq(Certificate::getId,certificate1.getId());
                certificateMapper.update(null,wrapper);
            }
        }
        certificate.setCreateTime(DateUtils.getNowDate());
        R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(certificate.getUserName(), SecurityConstants.INNER);
        certificate.setUserId(wuxSysUser.getData().getUserId());
        certificate.setDeptId(wuxSysUser.getData().getDeptId());
//        updateLeft(certificate);
        return super.saveOrUpdate(certificate);
    }

    /**
     * 修改
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    @Override
    public int updateCertificate(Certificate certificate)
    {
        certificate.setUpdateTime(DateUtils.getNowDate());
        if(!ObjectUtil.isEmpty(certificate.getEffectiveStart())){
            updateLeft(certificate);
        }else{
            certificate.setEffectiveLeft(null);
        }
        return certificateMapper.updateCertificate(certificate);
    }

    /**
     * 修改
     *
     * @param certificate 成绩
     * @return 结果
     */
    @Override
    public int updateCertificateNew(Certificate certificate)
    {
        R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(certificate.getUserName(), SecurityConstants.INNER);
        if (wuxSysUser == null  || wuxSysUser.getData() == null) {
            throw new ServiceException("未查询到用户信息，用户名：" + certificate.getUserName());
        }
        certificate.setUserId(wuxSysUser.getData().getUserId());
        certificate.setDeptId(wuxSysUser.getData().getDeptId());
        certificate.setUpdateTime(DateUtils.getNowDate());
        if(!ObjectUtil.isEmpty(certificate.getEffectiveStart())){
            updateLeft(certificate);
        }else{
            certificate.setEffectiveLeft(null);
        }
        return certificateMapper.updateCertificate(certificate);
    }
    /**
     * 批量删除
     *
     * @param ids 需要删除的岗位资质主键
     * @return 结果
     */
    @Override
    public boolean deleteCertificateByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 岗位资质主键
     * @return 结果
     */
    @Override
    public boolean deleteCertificateById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importCertificate(List<Certificate> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for (Certificate certificate : dataList) {
                String userName = certificate.getUserName();
                List<Certificate> certificateList = certificateMapper.getDataByUserName(userName,certificate.getCertificateName());
                for (Certificate certificate1 : certificateList) {
                    if (certificate.getIsPassed().equals("1")) {
                        LambdaUpdateWrapper<Certificate> wrapper = new LambdaUpdateWrapper<>();
                        wrapper.set(Certificate::getIsSend,1);
                        wrapper.set(Certificate::getIsEmailSend,1);
                        wrapper.eq(Certificate::getId,certificate1.getId());
                        certificateMapper.update(null,wrapper);
                    }
                }
                certificate.setCreateTime(DateUtils.getNowDate());
                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(certificate.getUserName(), SecurityConstants.INNER);
                certificate.setUserId(wuxSysUser.getData().getUserId());
                certificate.setDeptId(wuxSysUser.getData().getDeptId());
//                updateLeft(certificate);
                super.saveOrUpdate(certificate);
            }
            return "excel导入成功！";
        }catch(Exception e){
            log.error("问题",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public Certificate updateLeft(Certificate certificate) {
        //计算有效剩余天数
        Date effectiveEnd = certificate.getEffectiveEnd();  //有效截止
        Long days = DateUtil.getDateSpanDayNow(effectiveEnd);
        certificate.setEffectiveLeft(days);
        certificateMapper.updateLeft(certificate.getId(),days);
        return certificate;
    }

    public Certificates updateLefts(Certificates certificate) {
        //计算有效剩余天数
        Date effectiveEnd = certificate.getEffectiveEnd();  //有效截止
        long days = DateUtil.getDateSpanDayNow(effectiveEnd);
        certificate.setEffectiveLeft(days);
        certificateMapper.updateLeft(certificate.getId(),days);
        return certificate;
    }

    @Override
    public Certificate fullfillUsers(Certificate certificate) {
        FopSysUser user =
                remoteFopSystemService.findByNickNameDe(certificate.getUserName(), SecurityConstants.INNER).getData();
        certificate.setUserCode(user.getUserCode());
        certificate.setName(user.getNickName());
        certificate.setCompany(user.getMyCompany());
        certificate.setDepartment(user.getMyDept());
        certificate.setTeam(user.getMyTeam());
        certificate.setPost(user.getMyPost());
        return certificate;
    }
    public Certificates fullfillUser(Certificates certificate) {
        FopSysUser user =
                remoteFopSystemService.findByNickNameDe(certificate.getUserName(), SecurityConstants.INNER).getData();
        certificate.setUserCode(user.getUserCode());
        certificate.setName(user.getNickName());
        certificate.setCompany(user.getMyCompany());
        certificate.setDepartment(user.getMyDept());
        certificate.setTeam(user.getMyTeam());
        certificate.setPost(user.getMyPost());
        return certificate;
    }


    @Override
    public int sendDatas(String item){
        updateDataList();
        String sendDate = LocalDate.now().getYear() +""+ LocalDate.now().getMonthValue();
        List<Certificate> certificateList = new ArrayList<>();
        if ("sys".equals(item)) {
            certificateList =certificateMapper.getUnData(sendDate);
        }else {
            certificateList =certificateMapper.getUnDataEmail(sendDate);
        }
        int i = 0;
        for(Certificate certificate : certificateList){
            String postType = certificate.getPostType();
            String certificateType=certificate.getCertificateType();
            String certificateName=certificate.getCertificateName();
            String certificateLevel=certificate.getCertificateLevel();
            Date examDate = certificate.getExamDate();
            Date effectiveStart =certificate.getEffectiveStart();
            Date effectiveEnd =certificate.getEffectiveEnd();
            //1=主岗,0=兼岗,2=垮岗
            if ("1".equals(postType)){
                certificate.setPostType("主岗");
            }
            if ("2".equals(postType)){
                certificate.setPostType("垮岗");
            }
            if ("0".equals(postType)){
                certificate.setPostType("兼岗");
            }
            if ("1".equals(certificateType)){
                certificate.setCertificateType("岗位资质");
            }
            if ("2".equals(certificateType)){
                certificate.setCertificateType("职业证书");
            }
            if ("1".equals(certificateLevel)){
                certificate.setCertificateLevel("初级");
            }
            if ("2".equals(certificateLevel)){
                certificate.setCertificateLevel("中级");
            }
            if ("3".equals(certificateLevel)){
                certificate.setCertificateLevel("高级");
            }
            if ("1".equals(certificateName)){
                certificate.setCertificateName("单证管理岗");
            }
            if ("2".equals(certificateName)){
                certificate.setCertificateName("对账岗");
            }
            if ("4".equals(certificateName)){
                certificate.setCertificateName("非对账岗");
            }
            if ("5".equals(certificateName)){
                certificate.setCertificateName("费用审核岗-差旅");
            }
            if ("6".equals(certificateName)){
                certificate.setCertificateName("费用审核岗-日常");
            }
            if ("7".equals(certificateName)){
                certificate.setCertificateName("费用审核岗-营销A");
            }
            if ("8".equals(certificateName)){
                certificate.setCertificateName("费用审核岗-营销B");
            } if ("9".equals(certificateName)){
                certificate.setCertificateName("费用审核岗-运费&采购");
            } if ("10".equals(certificateName)){
                certificate.setCertificateName("内贸订单岗");
            }if ("12".equals(certificateName)){
                certificate.setCertificateName("外贸订单岗");
            }if ("13".equals(certificateName)){
                certificate.setCertificateName("支付岗");
            }if ("14".equals(certificateName)){
                certificate.setCertificateName("主数据审核岗");
            }
            SimpleDateFormat simpleDateFormat1 = new SimpleDateFormat("yyyy-MM-dd");
            String format1 = simpleDateFormat1.format(effectiveStart);
            certificate.setEffectiveStartd(format1);
            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd");
            String format2 = simpleDateFormat2.format(effectiveEnd);
            certificate.setEffectiveEndd(format2);
            remoteFopSystemService.sendDatas(JSONObject.toJSONString(certificate),certificate.getCertificateName(),item,SecurityConstants.INNER);
            if ("sys".equals(item)) {
                certificateMapper.updateSend(certificate.getId(),sendDate);
            }else {
                certificateMapper.updateEmailSend(certificate.getId(),sendDate);
            }
            i++;
        }
        return i;
    }

    @Override
    @FopDataScope(deptAlias = "d", userAlias = "u",model="train")
    public List<Certificates> selectCertificateLists(Certificates certificate) {
        Long numStart = certificate.getNumStart();
        Long numEnd = certificate.getNumEnd();
        String searchStr = null;
        if (numStart != null && numEnd != null){
            searchStr = " effective_left > " + numStart + " and effective_left < " + numEnd+" ";
        }
        else if(numStart == null && numEnd != null){
            searchStr = " effective_left < " + numEnd+" ";
        } else if (numStart != null && numEnd == null) {
            searchStr = "  effective_left > " + numStart+" ";
        }
        certificate.setSearchStr(searchStr);
        List<Certificates> certificateList = certificateMapper.selectCertificateLists(certificate,fopSystemSchema);
        for(Certificates item : certificateList){
            if (!ObjectUtil.isEmpty(item.getEffectiveStart())) {
                updateLefts(item);
            }
            fullfillUser(item);
        }
        return certificateList;
    }

    @Override
    public void updateDataList() {
        List<Certificate> list = list();
        for (Certificate certificate : list) {
            if (!ObjectUtil.isEmpty(certificate.getEffectiveStart())) {
                updateLeft(certificate);
            }
        }
    }

    @Override
    public CertificateStats getCertificateStats() {
        return certificateMapper.selectCertificateStats();
    }

    public List<Certificate>getAll(){
        LambdaQueryWrapper<Certificate> wrapper =new LambdaQueryWrapper<>();
        wrapper.eq(Certificate::getIsDeleted,0);
        return super.list(wrapper);
    }

}
