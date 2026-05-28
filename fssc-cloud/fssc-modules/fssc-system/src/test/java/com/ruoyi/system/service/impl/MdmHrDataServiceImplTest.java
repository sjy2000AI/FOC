package com.ruoyi.system.service.impl;

import cn.hutool.core.date.DateUtil;
import com.ruoyi.common.core.domain.idoc.IdocInfo;
import com.ruoyi.system.domain.MdmHrOrgBasic;
import com.ruoyi.system.domain.vo.mdm.MdmHrOrgVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: HR主数据接收测试类
 * @date 2024/3/21 15:29
 */
@SpringBootTest
class MdmHrDataServiceImplTest {

    @Autowired
    private MdmHrDataServiceImpl mdmHrDataService;

    @Test
    void getUpdatedHrOrgData() throws ParseException {
        Date someday = DateUtil.parseDateTime("2024-06-21 17:40:00");
        mdmHrDataService.getUpdatedHrOrgData(someday);
    }

    @Test
    void receiveHrEmplData() {
    }

    @Test
    void receiveHrOrgData() {
        MdmHrOrgVO mdmHrOrgVO = new MdmHrOrgVO();
        IdocInfo idocInfo = new IdocInfo();
        idocInfo.setSerial("20240403085356381");
        mdmHrOrgVO.setIdocInfo(idocInfo);
        List<MdmHrOrgBasic> mdmHrOrgBasicList = new ArrayList<>();

        MdmHrOrgBasic mdmHrOrgBasic = new MdmHrOrgBasic();
        mdmHrOrgBasic.setObjid("20011002");
        mdmHrOrgBasic.setOtype("O");
        Calendar calendarBeg = Calendar.getInstance();
        calendarBeg.set(2012, 5, 1);
        Calendar calendarEnd = Calendar.getInstance();
        calendarEnd.set(9999, 5, 1);
        mdmHrOrgBasic.setBegda(calendarBeg.getTime());
        mdmHrOrgBasic.setEndda(calendarEnd.getTime());
        mdmHrOrgBasic.setAedtm(DateUtil.yesterday());
        mdmHrOrgBasic.setStext("集团财务部-test");
        mdmHrOrgBasicList.add(mdmHrOrgBasic);

        MdmHrOrgBasic mdmHrOrgBasic1 = new MdmHrOrgBasic();
        mdmHrOrgBasic1.setObjid("20011003");
        mdmHrOrgBasic1.setOtype("O");
        mdmHrOrgBasic1.setBegda(calendarBeg.getTime());
        mdmHrOrgBasic1.setEndda(calendarEnd.getTime());
        mdmHrOrgBasic1.setAedtm(DateUtil.yesterday());
        mdmHrOrgBasic1.setStext("秘书-test");
        mdmHrOrgBasicList.add(mdmHrOrgBasic1);
        mdmHrOrgVO.setMdmHrOrgBasicList(mdmHrOrgBasicList);

        boolean result = mdmHrDataService.receiveHrOrgData(List.of(mdmHrOrgVO));
        Assertions.assertTrue(result);
    }

    @Test
    void getUpdatedHrUserData() {
        Date someday = DateUtil.parseDateTime("2024-06-26 10:08:00");
        mdmHrDataService.getUpdatedHrUserData(someday);
    }

}
