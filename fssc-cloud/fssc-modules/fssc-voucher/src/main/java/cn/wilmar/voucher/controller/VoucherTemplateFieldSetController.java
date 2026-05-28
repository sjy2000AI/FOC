package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.domain.BussDataFieldSet;
import cn.wilmar.voucher.domain.VoucherTemplateFieldSet;
import cn.wilmar.voucher.service.IBussDataFieldSetService;
import cn.wilmar.voucher.service.IVoucherTemplateFieldSetService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 凭证模板字段库
 *
 * @author puwd
 */
@RestController
@RequestMapping("/voucherTemplateFieldSet")
public class VoucherTemplateFieldSetController extends BaseController {
    /**
     * 凭证模板字段库Service
     */
    private final IVoucherTemplateFieldSetService voucherTemplateFieldSetService;
    /**
     * 业务数据字段Service
     */
    private final IBussDataFieldSetService bussDataFieldSetService;

    @Autowired
    public VoucherTemplateFieldSetController(IVoucherTemplateFieldSetService voucherTemplateFieldSetService, IBussDataFieldSetService bussDataFieldSetService) {
        this.voucherTemplateFieldSetService = voucherTemplateFieldSetService;
        this.bussDataFieldSetService = bussDataFieldSetService;
    }

    /**
     * 查询凭证模板字段库列表
     */
    @GetMapping("/pages")
    public TableDataInfo pages(VoucherTemplateFieldSet voucherTemplateFieldSet) {
        startPage();
        List<VoucherTemplateFieldSet> list = voucherTemplateFieldSetService.selectList(voucherTemplateFieldSet);
        return getDataTable(list);
    }

    /**
     * 查询凭证模板字段库列表
     */
    @GetMapping("/list")
    public R<List<VoucherTemplateFieldSet>> list(VoucherTemplateFieldSet voucherTemplateFieldSet) {
        return R.ok(voucherTemplateFieldSetService.selectList(voucherTemplateFieldSet));
    }

    /**
     * 新增凭证模板字段库
     */
    @Log(title = "新增凭证模板字段库", businessType = BusinessType.INSERT)
    @PostMapping
    public R<VoucherTemplateFieldSet> add(@RequestBody VoucherTemplateFieldSet voucherTemplateFieldSet) {
        VoucherTemplateFieldSet voucherTemplateFieldSetInDb = voucherTemplateFieldSetService.selectByFieldId(voucherTemplateFieldSet.getFieldId(), voucherTemplateFieldSet.getFieldPosition());
        if (Objects.nonNull(voucherTemplateFieldSetInDb)) {
            return R.fail("字段ID已存在");
        }
        voucherTemplateFieldSetService.save(voucherTemplateFieldSet);
        return R.ok(voucherTemplateFieldSet);
    }

    /**
     * 修改凭证模板字段库
     */
    @Log(title = "修改凭证模板字段库", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<VoucherTemplateFieldSet> edit(@RequestBody VoucherTemplateFieldSet voucherTemplateFieldSet) {
        VoucherTemplateFieldSet voucherTemplateFieldSetInDb = voucherTemplateFieldSetService.selectByFieldId(voucherTemplateFieldSet.getFieldId(), voucherTemplateFieldSet.getFieldPosition());
        if (Objects.nonNull(voucherTemplateFieldSetInDb) && !voucherTemplateFieldSetInDb.getId().equals(voucherTemplateFieldSet.getId())) {
            return R.fail("字段ID已存在");
        }
        voucherTemplateFieldSetService.updateById(voucherTemplateFieldSet);
        return R.ok(voucherTemplateFieldSet);
    }

    /**
     * 删除凭证模板字段库
     */
    @Log(title = "删除凭证模板字段库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(voucherTemplateFieldSetService.removeById(id));
    }

    /**
     * 查询凭证模板/业务字段库
     */
    @GetMapping("/getAllField")
    public R<Map> getAllField() {
        Map map = new HashMap();
        VoucherTemplateFieldSet voucherTemplateFieldSet = new VoucherTemplateFieldSet();
        List<VoucherTemplateFieldSet> voucherTemplateFieldSetList = voucherTemplateFieldSetService.selectList(voucherTemplateFieldSet);
        Map<Integer, List<VoucherTemplateFieldSet>> templateFieldPositionMap = voucherTemplateFieldSetList.stream().collect(Collectors.groupingBy(VoucherTemplateFieldSet::getFieldPosition));
        BussDataFieldSet bussDataFieldSet = new BussDataFieldSet();
        List<BussDataFieldSet> bussDataFieldSetList = bussDataFieldSetService.selectList(bussDataFieldSet);
        Map<String, List<BussDataFieldSet>> bussDataFieldPositionMap = bussDataFieldSetList.stream().collect(Collectors.groupingBy(BussDataFieldSet::getFieldPosition));
        map.put("template", templateFieldPositionMap);
        map.put("business", bussDataFieldPositionMap);
        return R.ok(map);
    }
}
