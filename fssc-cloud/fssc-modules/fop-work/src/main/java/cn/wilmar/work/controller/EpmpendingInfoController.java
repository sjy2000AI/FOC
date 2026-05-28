package cn.wilmar.work.controller;

import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.domain.Epmpendinginfo;
import cn.wilmar.work.service.impl.EpmpendingFlowServiceImpl;
import cn.wilmar.work.service.impl.EpmpendingInfoServiceImpl;
import cn.wilmar.work.service.user.FocUserService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 任务池Controller
 *
 * @author kongjie
 * @date 2023-12-26
 */
@Slf4j
@RestController
@RequestMapping("/epmpendinginfo")
public class EpmpendingInfoController extends BaseController
{
    @Autowired
    private EpmpendingInfoServiceImpl epmpendinginfoService;

    @Autowired
    private FocUserService focUserService;

    @Autowired
    private EpmpendingFlowServiceImpl epmpendingFlowService;
    @ApiOperation("获取foc下载链接")
    @GetMapping("/foc/{documentNumber}")
    public R getFocFileByDocumentNumber(@PathVariable("documentNumber") String documentNumber)
    {
        List<Epmpendinginfo> list = epmpendinginfoService.getFiles(documentNumber);
        return R.ok(list);
    }

    @GetMapping("delFile/{id}")
    public R<?> delFile(@PathVariable String id) {
        epmpendinginfoService.delFile(id);
        return R.ok();
    }

    @PostMapping("/fileSave/{documentNumber}/{pushTimes}")
    public R<?> fileSave (@RequestBody List<Epmpendinginfo> epmpendinginfos,
                          @PathVariable("documentNumber") String documentNumber,
                          @PathVariable("pushTimes") Integer pushTimes) {
        EpmpendingFlow epmpendingFlow = epmpendingFlowService.getByDocumentNumber(documentNumber, pushTimes);
        // 判断当前用户是否是提交人
        boolean isCurrentUser = false;
        String currentUsrCode = focUserService.getCurrentUsrCode();
        if (StringUtils.isNotEmpty(currentUsrCode) && currentUsrCode.equals(epmpendingFlow.getOwnerId())){
            isCurrentUser = true;
        }else if (StringUtils.isEmpty(currentUsrCode)){
            isCurrentUser = true;
        }
        if(isCurrentUser){
            epmpendinginfoService.addFile(epmpendinginfos);
            return R.ok("上传成功,附件成功上传");
        }else {
            return R.fail("单据已被转办，不可上传附件");
        }
    }

}
