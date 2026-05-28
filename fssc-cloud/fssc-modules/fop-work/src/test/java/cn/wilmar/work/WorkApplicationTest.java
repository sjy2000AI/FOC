package cn.wilmar.work;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.api.fop.work.domain.vo.DocumentCommitVO;
import cn.wilmar.work.controller.EpmpendingController;
import cn.wilmar.work.controller.JsonLogController;
import cn.wilmar.work.domain.DocumentAuditResultCheckpointPathvalue;
import cn.wilmar.work.domain.DocumentAuditResultOcr;
import cn.wilmar.work.domain.ExcptionTurnoverNode;
import cn.wilmar.work.domain.vo.JsonLogClearVO;
import cn.wilmar.work.domain.vo.RepushDocumentVO;
import cn.wilmar.work.jobhandler.WorkDataFixJob;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointPathvalueService;
import cn.wilmar.work.service.IDocumentAuditResultOcrService;
import cn.wilmar.work.service.impl.ExcptionTurnoverNodeServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteFopLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SpringBootTest
public class WorkApplicationTest {

    @Autowired
    private EpmpendingController epmpendingController;

    @Autowired
    private RemoteFileService remoteFileService;

    @Autowired
    private IDocumentAuditResultOcrService documentAuditResultOcrService;

    @Autowired
    private JsonLogController jsonLogController;

    @Autowired
    private IDocumentAuditResultCheckpointPathvalueService documentAuditResultCheckpointPathvalueService;

    @Autowired
    private ExcptionTurnoverNodeServiceImpl excptionTurnoverNodeService;

    @Autowired
    private WorkDataFixJob workDataFixJob;

    @Autowired
    private RemoteFopLogService remoteFopLogService;

    @Test
    public void test01(){
        List<DocumentAuditResultOcr> documentAuditResultOcrs = documentAuditResultOcrService.selectDocumentAuditResultOcrList(new DocumentAuditResultOcr());
    }

    @Test
    public void test2(){
        R<FileInfoVO> cvmFileUrl = remoteFileService.getCvmFileUrl("ocr/KM2406C01000010M/output.json", SecurityConstants.INNER);
    }

    @Test
    public void test03(){
        DocumentCommitVO documentCommitVO = new DocumentCommitVO();
        documentCommitVO.setDocumentNumber("SD202406AR090000016");
        documentCommitVO.setPushTimes(0);
        documentCommitVO.setIsPass(true);
        documentCommitVO.setOpinion("测试通过");
        epmpendingController.remoteCommit(documentCommitVO);
    }

    /**
     * 测试
     * @author kongjie
     */
    @Test
    public void test04() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        RepushDocumentVO repushDocumentVO = new RepushDocumentVO();
        repushDocumentVO.setStartDate(sdf.parse("2024-06-01 00:00:00"));
        repushDocumentVO.setEndDate(sdf.parse("2024-06-10 00:00:00"));
        R r = epmpendingController.repushDocumentResult(repushDocumentVO);
    }

    @Test
    public void test05() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        JsonLogClearVO jsonLogClearVO = new JsonLogClearVO();
        jsonLogClearVO.setClearMode(1);
        jsonLogClearVO.setStartId("1752155169208414209");
        jsonLogClearVO.setEndId("1752966769570607106");
        jsonLogClearVO.setStartDate(sdf.parse("2024-01-30 00:00:00"));
        jsonLogClearVO.setEndDate(sdf.parse("2024-02-01 23:59:59"));
        R r = jsonLogController.clearData(jsonLogClearVO);
    }

    @Test
    public void test06() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Date startDate = sdf.parse("2024-03-26 17:31:18");
        Date endDate = sdf.parse("2024-03-26 17:31:20");
        int i = documentAuditResultCheckpointPathvalueService.clearDataByDateRange(startDate, endDate);
    }

    @Test
    public void test07() throws ParseException {
        Date begin = DateUtil.beginOfDay(DateUtil.offset(new Date(), DateField.MONTH,-2));
        Date end = DateUtil.endOfDay(DateUtil.offset(new Date(), DateField.MONTH,-2));
    }

    @Test
    public void test08(){
        List<String> list1 = new ArrayList<>();
        List<String> list2 = new ArrayList<>();
        list2.add("1");
        list2.add("2");
        list1.addAll(list2);
    }

    @Test
    public void test09() throws Exception{
        String sortKey = "010020";
    }

    @Test
    public void test10() throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 1.捞出打开时间为空的单子
        Date startDate = sdf.parse("2024-08-01 00:00:00");
        Date endDate = sdf.parse("2024-08-31 23:59:59");
        List<ExcptionTurnoverNode> exceptionList = excptionTurnoverNodeService.innerFetchExceptionScene9(startDate, endDate);
        exceptionList.forEach(System.out::println);
    }

    @Test
    public void test11() throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        LambdaQueryWrapper<DocumentAuditResultCheckpointPathvalue> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(DocumentAuditResultCheckpointPathvalue::getCreateTime, sdf.parse("2024-09-01 00:00:00"));
        long count = documentAuditResultCheckpointPathvalueService.count(wrapper);
    }

}
