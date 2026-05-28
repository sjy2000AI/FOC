package cn.wilmar.work.controller;

import cn.wilmar.work.domain.EpmpendingEpmInfo;
import cn.wilmar.work.domain.EpmpendingFlow;
import cn.wilmar.work.domain.Epmpendinginfo;
import cn.wilmar.work.mapper.EpmpendingEpmFileMapper;
import cn.wilmar.work.service.impl.EpmpendingEpmFileServiceImpl;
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
@RequestMapping("/epmpendingEpmFile")
public class EpmpendingEpmFileController extends BaseController
{
    @Autowired
    private EpmpendingEpmFileServiceImpl epmpendingEpmFileService;
    @Autowired
    private EpmpendingEpmFileMapper epmpendingEpmFileMapper;

    @ApiOperation("获取epm下载链接")
    @GetMapping("/foc/{documentNumber}/{pushTimes}")
    public R getFocFileByDocumentNumber(@PathVariable("documentNumber") String documentNumber,@PathVariable("pushTimes") Integer pushTimes)
    {
        List<EpmpendingEpmInfo> list = epmpendingEpmFileService.getFiles(documentNumber,pushTimes);
        return R.ok(list);
    }

    @ApiOperation("获取epm下载数量")
    @GetMapping("/number/{documentNumber}/{pushTimes}")
    public R getUrlNumber(@PathVariable("documentNumber") String documentNumber,@PathVariable("pushTimes") Integer pushTimes){
        int result = epmpendingEpmFileMapper.checkName(documentNumber,pushTimes);
        log.info(String.valueOf(result));
        return  R.ok(result);
    }

}
