package cn.wilmar.mdm.controller;

import cn.wilmar.mdm.service.IMdmSapSaleOfficeService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户的销售办事处
 * @date 2025/8/30 16:24
 */
@RestController
@RequestMapping("/saleOffice")
public class MdmSapSaleOfficeController extends BaseController {
    private final IMdmSapSaleOfficeService mdmSapSaleOfficeService;

    @Autowired
    public MdmSapSaleOfficeController(IMdmSapSaleOfficeService mdmSapSaleOfficeService) {
        this.mdmSapSaleOfficeService = mdmSapSaleOfficeService;
    }

    /**
     * 根据销售办事处编码获取销售办事处名称
     *
     * @param saleOffice 销售办事处编码
     * @return R<String>
     */
    @ApiOperation(value = "根据销售办事处编码获取销售办事处名称")
    @GetMapping("/name/{saleOffice}")
    public R<String> getSaleOfficeTxt(@PathVariable("saleOffice") String saleOffice) {
        return R.ok(mdmSapSaleOfficeService.getSaleOfficeTxt(saleOffice));
    }
}
