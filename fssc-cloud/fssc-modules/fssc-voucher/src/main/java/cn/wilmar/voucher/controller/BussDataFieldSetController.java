package cn.wilmar.voucher.controller;

import cn.wilmar.voucher.constants.BussDataFieldConstants;
import cn.wilmar.voucher.domain.BussDataFieldSet;
import cn.wilmar.voucher.service.IBussDataFieldSetService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 业务数据字段
 *
 * @author puwd
 */
@RestController
@RequestMapping("/bussDataFieldSet")
public class BussDataFieldSetController extends BaseController {
    /**
     * 业务数据字段Service
     */
    private final IBussDataFieldSetService bussDataFieldSetService;

    @Autowired
    public BussDataFieldSetController(IBussDataFieldSetService bussDataFieldSetService) {
        this.bussDataFieldSetService = bussDataFieldSetService;
    }

    /**
     * 查询业务数据字段
     */
    @GetMapping("/pages")
    public TableDataInfo pages(BussDataFieldSet bussDataFieldSet) {
        startPage();
        List<BussDataFieldSet> list = bussDataFieldSetService.selectList(bussDataFieldSet);
        return getDataTable(list);
    }

    /**
     * 查询业务数据字段
     */
    @GetMapping("/list")
    public R<List<BussDataFieldSet>> list(BussDataFieldSet bussDataFieldSet) {
        return R.ok(bussDataFieldSetService.selectList(bussDataFieldSet));
    }


    /**
     * 新增业务数据字段
     */
    @Log(title = "新增业务数据字段", businessType = BusinessType.INSERT)
    @PostMapping
    public R<BussDataFieldSet> add(@RequestBody BussDataFieldSet bussDataFieldSet) {
        BussDataFieldSet bussDataFieldSetInDb = bussDataFieldSetService.selectByFieldId(bussDataFieldSet.getFieldId(), bussDataFieldSet.getFieldPosition());
        if (Objects.nonNull(bussDataFieldSetInDb)) {
            return R.fail("字段ID已存在");
        }
        bussDataFieldSetService.save(bussDataFieldSet);
        return R.ok(bussDataFieldSet);
    }

    /**
     * 修改业务数据字段
     */
    @Log(title = "修改业务数据字段", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<BussDataFieldSet> edit(@RequestBody BussDataFieldSet bussDataFieldSet) {
        BussDataFieldSet bussDataFieldSetInDb = bussDataFieldSetService.selectByFieldId(bussDataFieldSet.getFieldId(), bussDataFieldSet.getFieldPosition());
        if (Objects.nonNull(bussDataFieldSetInDb) && !bussDataFieldSetInDb.getId().equals(bussDataFieldSet.getId())) {
            return R.fail("字段ID已存在");
        }
        bussDataFieldSetService.updateById(bussDataFieldSet);
        return R.ok(bussDataFieldSet);
    }

    /**
     * 删除业务数据字段
     */
    @Log(title = "删除业务数据字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Boolean> remove(@PathVariable Long id) {
        return R.ok(bussDataFieldSetService.removeById(id));
    }

    /**
     * 业务数据模板报文
     */
    @Log(title = "业务数据模板报文", businessType = BusinessType.OTHER)
    @GetMapping("/template")
    public R<Map<String, Object>> template() {
        Map<String, Object> result = new HashMap<>();
        List<BussDataFieldSet> bussDataFieldSetList = bussDataFieldSetService.lambdaQuery()
                .list();
        if (CollectionUtils.isEmpty(bussDataFieldSetList)) {
            return R.ok(result);
        }
        result.put(BussDataFieldConstants.CREATOR_FIELD_ID, BussDataFieldConstants.CREATOR_DESC);
        result.put(BussDataFieldConstants.BUSINESS_NAME_FIELD_ID, BussDataFieldConstants.BUSINESS_NAME_DESC);
        result.put(BussDataFieldConstants.BUSINESS_APPLICATION_DATE_FIELD_ID, BussDataFieldConstants.BUSINESS_APPLICATION_DATE_DESC);
        result.put(BussDataFieldConstants.BUSINESS_ID_FIELD_ID, BussDataFieldConstants.BUSINESS_ID_DESC);
        result.put(BussDataFieldConstants.VOUCHER_TYPE_FIELD_ID, BussDataFieldConstants.VOUCHER_TYPE_DESC);
        result.put(BussDataFieldConstants.FORM_CODE_FIELD_ID, BussDataFieldConstants.FORM_CODE_DESC);
        result.put(BussDataFieldConstants.SOURCE_SYS_FIELD_ID, BussDataFieldConstants.SOURCE_SYS_DESC);
        result.put(BussDataFieldConstants.ACCOUNTING_SYS_FIELD_ID, BussDataFieldConstants.ACCOUNTING_SYS_DESC);
        result.put(BussDataFieldConstants.UUID, BussDataFieldConstants.UUID_DESC);
        Map<String, List<BussDataFieldSet>> fieldPositionMap = bussDataFieldSetList.stream()
                .collect(Collectors.groupingBy(BussDataFieldSet::getFieldPosition));
        Map<String, Object> detail = new HashMap<>();
        fieldPositionMap.forEach((k, v) -> {
            Map<String, Object> map = new HashMap<>();
            v.forEach(field -> map.put(field.getFieldId(), field.getFieldName()));
            if (k.equals(BussDataFieldConstants.HEAD_POSITION)) {
                detail.put(k, map);
            } else {
                detail.put(k, List.of(map));
            }
        });
        result.put(BussDataFieldConstants.DETAIL_FIELD_ID, detail);
        return R.ok(result);
    }
}
