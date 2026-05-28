package cn.wilmar.train.controller;

import cn.wilmar.train.domain.TrainUserinfo;
import cn.wilmar.train.service.TrainUserinfoService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.CustomException;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
@Slf4j
@Api("userinfo")
@RestController
@RequestMapping("/trainUserinfo")
public class TrainUserinfoController {

    @Autowired
    private TrainUserinfoService trainUserinfoService;

    @Value("${spring.sqlserver.url}")
    private String url;

    @Value("${spring.sqlserver.user}")
    private String user;

    @Value("${spring.sqlserver.pwd}")
    private String pwd;

    @GetMapping("getData3")
    public void getData3() {
        LambdaUpdateWrapper<TrainUserinfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(TrainUserinfo::getIsDeleted,"1");
        trainUserinfoService.update(wrapper);
        int pageSize = 10;
        int totalPages = getTotalPages(pageSize);
        for (int currentPage = 1; currentPage <= totalPages; currentPage++) {
            int offset = (currentPage - 1) * pageSize;
            List<TrainUserinfo> records = getRecords(offset, pageSize);
            for (TrainUserinfo record : records) {
                try {
                    record.setIsDeleted("0");
                    trainUserinfoService.save(record);
                } catch (Exception e) {
                    log.error("TrainUserinfoController数据有误："+ record);
                    throw new CustomException("TrainUserinfoController数据有误："+ record);
                }
            }
        }
    }

    private  int getTotalPages(int pageSize) {
        int totalRecords = getTotalRecords();
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    private int getTotalRecords() {
        int totalRecords = 0;
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT COUNT(*) AS TotalRecords FROM zktime.dbo.USERINFO";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalRecords = rs.getInt("TotalRecords");
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return totalRecords;
    }

    private  List<TrainUserinfo> getRecords(int offset, int pageSize) {
        List<TrainUserinfo> records = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            String query = "SELECT USERID, BADGENUMBER, SSN, NAME, GENDER, TITLE, PAGER, BIRTHDAY, HIREDDAY, STREET, CITY, STATE, ZIP, OPHONE, FPHONE," +
                    " VERIFICATIONMETHOD, DEFAULTDEPTID, SECURITYFLAGS, ATT, INLATE, OUTEARLY, OVERTIME, SEP, HOLIDAY, MINZU, PASSWORD, LUNCHDURATION, " +
                    "MVerifyPass, PHOTO, Notes, privilege, InheritDeptSch, InheritDeptSchClass, AutoSchPlan, MinAutoSchInterval, RegisterOT, InheritDeptRule," +
                    " EMPRIVILEGE, CardNo, FaceGroup, AccGroup, UseAccGroupTZ, VerifyCode, Expires, ValidCount, ValidTimeBegin, ValidTimeEnd, TimeZone1, " +
                    "TimeZone2, TimeZone3, IDCardNo, IDCardValidTime, EMail, IDCardName, IDCardBirth, IDCardSN, IDCardDN, IDCardAddr, IDCardNewAddr, " +
                    "IDCardISSUER, IDCardGender, IDCardNation, IDCardReserve, IDCardNotice, IDCard_MainCard, IDCard_ViceCard, FSelected " +
                    "FROM zktime.dbo.USERINFO " +
                    "ORDER BY HIREDDAY " +
                    "OFFSET ? ROWS " +
                    "FETCH NEXT ? ROWS ONLY";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, offset);
                stmt.setInt(2, pageSize);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        int userid = rs.getInt("USERID");
                        String badgenumber = rs.getString("BADGENUMBER");
                        String ssn = rs.getString("SSN");
                        String name = rs.getString("NAME");
                        String gender = rs.getString("GENDER");
                        String title = rs.getString("TITLE");
                        String pager = rs.getString("PAGER");
                        Timestamp birthday = rs.getTimestamp("BIRTHDAY");
                        Timestamp hiredday = rs.getTimestamp("HIREDDAY");
                        String street = rs.getString("STREET");
                        String city = rs.getString("CITY");
                        String state = rs.getString("STATE");
                        String zip = rs.getString("ZIP");
                        String ophone = rs.getString("OPHONE");
                        String fphone = rs.getString("FPHONE");
                        String verificationmethod = rs.getString("VERIFICATIONMETHOD");
                        int defaultdeptid = rs.getInt("DEFAULTDEPTID");
                        int securityflags = rs.getInt("SECURITYFLAGS");
                        int att = rs.getInt("ATT");
                        int inlate = rs.getInt("INLATE");
                        int outearly = rs.getInt("OUTEARLY");
                        int overtime = rs.getInt("OVERTIME");
                        int sep = rs.getInt("SEP");
                        int holiday = rs.getInt("HOLIDAY");
                        String minzu = rs.getString("MINZU");
                        String password = rs.getString("PASSWORD");
                        int lunchduration = rs.getInt("LUNCHDURATION");
                        String mverifypass = rs.getString("MVerifyPass");
                        String photo = rs.getString("PHOTO");
                        String notes = rs.getString("Notes");
                        int privilege = rs.getInt("privilege");
                        int inheritDeptSch = rs.getInt("InheritDeptSch");
                        int inheritDeptSchClass = rs.getInt("InheritDeptSchClass");
                        int autoschplan = rs.getInt("AutoSchPlan");
                        int minautoschinterval = rs.getInt("MinAutoSchInterval");
                        int registerot = rs.getInt("RegisterOT");
                        int inheritDeptRule = rs.getInt("InheritDeptRule");
                        int emprivilege = rs.getInt("EMPRIVILEGE");
                        String cardNo = rs.getString("CardNo");
                        int faceGroup = rs.getInt("FaceGroup");
                        int accGroup = rs.getInt("AccGroup");
                        int useAccGroupTz = rs.getInt("UseAccGroupTZ");
                        int verifyCode = rs.getInt("VerifyCode");
                        int expires = rs.getInt("Expires");
                        int validCount = rs.getInt("ValidCount");
                        Timestamp validTimeBegin = rs.getTimestamp("ValidTimeBegin");
                        Timestamp validTimeEnd = rs.getTimestamp("ValidTimeEnd");
                        int timezone1 = rs.getInt("TimeZone1");
                        int timezone2 = rs.getInt("TimeZone2");
                        int timezone3 = rs.getInt("TimeZone3");
                        String idCardNo = rs.getString("IDCardNo");
                        String idCardValidTime = rs.getString("IDCardValidTime");
                        String email = rs.getString("EMail");
                        String idCardName = rs.getString("IDCardName");
                        String idCardBirth = rs.getString("IDCardBirth");
                        String idCardSn = rs.getString("IDCardSN");
                        String idCardDn = rs.getString("IDCardDN");
                        String idCardAddr = rs.getString("IDCardAddr");
                        String idCardNewAddr = rs.getString("IDCardNewAddr");
                        String idCardIssuer = rs.getString("IDCardISSUER");
                        int idCardGender = rs.getInt("IDCardGender");
                        int idCardNation = rs.getInt("IDCardNation");
                        String idCardReserve = rs.getString("IDCardReserve");
                        String idCardNotice = rs.getString("IDCardNotice");
                        String idCardMaincard = rs.getString("IDCard_MainCard");
                        String idCardVicecard = rs.getString("IDCard_ViceCard");
                        String fselected = rs.getString("FSelected");
                        TrainUserinfo record = new TrainUserinfo();
                        record.setUserid(userid);
                        record.setBadgenumber(badgenumber);
                        record.setSsn(ssn);
                        record.setName(name);
                        record.setGender(gender);
                        record.setTitle(title);
                        record.setPager(pager);
                        record.setBirthday(birthday);
                        record.setHiredday(hiredday);
                        record.setStreet(street);
                        record.setCity(city);
                        record.setState(state);
                        record.setZip(zip);
                        record.setOphone(ophone);
                        record.setFphone(fphone);
                        record.setVerificationmethod(verificationmethod);
                        record.setDefaultdeptid(defaultdeptid);
                        record.setSecurityflags(securityflags);
                        record.setAtt(att);
                        record.setInlate(inlate);
                        record.setOutearly(outearly);
                        record.setOvertime(overtime);
                        record.setSep(sep);
                        record.setHoliday(holiday);
                        record.setMinzu(minzu);
                        record.setPassword(password);
                        record.setLunchduration(lunchduration);
                        record.setMverifypass(mverifypass);
                        record.setPhoto(photo);
                        record.setNotes(notes);
                        record.setPrivilege(privilege);
                        record.setInheritDeptSch(inheritDeptSch);
                        record.setInheritDeptSchClass(inheritDeptSchClass);
                        record.setAutoschplan(autoschplan);
                        record.setMinautoschinterval(minautoschinterval);
                        record.setRegisterot(registerot);
                        record.setInheritDeptRule(inheritDeptRule);
                        record.setEmprivilege(emprivilege);
                        record.setCardNo(cardNo);
                        record.setFaceGroup(faceGroup);
                        record.setAccGroup(accGroup);
                        record.setVerifyCode(verifyCode);
                        record.setExpires(expires);
                        record.setValidCount(validCount);
                        record.setValidTimeBegin(validTimeBegin);
                        record.setValidTimeEnd(validTimeEnd);
                        record.setTimezone1(timezone1);
                        record.setTimezone2(timezone2);
                        record.setTimezone3(timezone3);
                        record.setIdCardNo(idCardNo);
                        record.setEmail(email);
                        record.setIdCardName(idCardName);
                        record.setIdCardBirth(idCardBirth);
                        record.setIdCardDn(idCardDn);
                        record.setIdCardAddr(idCardAddr);
                        record.setIdCardNewAddr(idCardNewAddr);
                        record.setIdCardGender(idCardGender);
                        record.setIdCardNation(idCardNation);
                        record.setIdCardReserve(idCardReserve);
                        record.setIdCardNotice(idCardNotice);
                        record.setIdCardMaincard(idCardMaincard);
                        record.setIdCardVicecard(idCardVicecard);
                        record.setFselected(fselected);
                        records.add(record);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("错误：",e);
        }
        return records;
    }

    /**
     * 删除
     */
    public R<?> remove(@PathVariable String Ids)
    {
        String[] ids = Ids.split(",");
        Long[] array = Arrays.stream(ids).map(Long::parseLong).toArray(Long[]::new);
        trainUserinfoService.sendAll(array);
        return R.ok();
    }



}
