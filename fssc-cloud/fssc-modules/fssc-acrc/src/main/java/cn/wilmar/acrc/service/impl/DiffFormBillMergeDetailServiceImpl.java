package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.DiffFormBillMergeDetail;
import cn.wilmar.acrc.service.IDiffFormBillMergeDetailService;
import cn.wilmar.acrc.mapper.DiffFormBillMergeDetailMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【diff_form_bill_merge_detail(票折合并数据明细表)】的数据库操作Service实现
* @createDate 2025-03-18 21:32:30
*/
@Service
public class DiffFormBillMergeDetailServiceImpl extends ServiceImpl<DiffFormBillMergeDetailMapper, DiffFormBillMergeDetail>
    implements IDiffFormBillMergeDetailService {

    private final DiffFormBillMergeDetailMapper diffFormBillMergeDetailMapper;

    @Autowired
    public DiffFormBillMergeDetailServiceImpl(DiffFormBillMergeDetailMapper diffFormBillMergeDetailMapper){
        this.diffFormBillMergeDetailMapper = diffFormBillMergeDetailMapper;
    }

    @Override
    public List<DiffFormBillMergeDetail> searchByBatchNoFromMaster(String batchNo) {
        return diffFormBillMergeDetailMapper.selectList(
                new LambdaQueryWrapper<DiffFormBillMergeDetail>()
                        .eq(StringUtils.isNotEmpty(batchNo), DiffFormBillMergeDetail::getBatchNo, batchNo)
        );
    }
}




