package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.StacFormRvKunnrNoDetail;
import cn.wilmar.acrc.domain.dto.StacRvMergeFilter;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_rv_kunnr_no_detail(SAP推送的RV单信息-客户无明细)】的数据库操作Service
* @createDate 2024-05-14 14:59:13
*/
public interface IStacFormRvKunnrNoDetailService extends IService<StacFormRvKunnrNoDetail> {

    /**
     * 保存客户无明细的数据
     * @param: rvDetailList
     */
    void saveNoDetailData(List<StacFormRvDetail> rvDetailList);

    /**
     * 查询需要款项合并信息
     * @param: filter
     * @param: inProcRvInfo
     * @return:
     */
    List<StacFormRvDetail> queryNoDetailData(StacRvMergeFilter filter, List<StacFormRvDetail> inProcRvInfo);
}
