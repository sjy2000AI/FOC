package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.RvDetailAttachInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_rv_detail(单据中rv单信息)】的数据库操作Mapper
* @createDate 2024-02-02 11:13:55
* @Entity cn.wilmar.acrc.domain.StacFormRvDetail
*/
public interface StacFormRvDetailMapper extends BaseMapper<StacFormRvDetail> {

    /**
     * 更新赊销客户应收清账申请子流程中rv单信息中原rv单id
     * @param: rvDetailList
     * @return:
     */
    int updateRvRriginalId(List<StacFormRvDetail> rvDetailList);

    /**
     * 按主流程业务单号，rv单凭证号，凭证行项目号，记账年份更新子流程信息
     * @param: rvDetailList
     * @return:
     */
    int updateSubProcBusid(List<StacFormRvDetail> rvDetailList);

    /**
     * 按rv单主键id，更新rv单附件信息
     * @param: list
     */
    void updateRvDetailAttchInfo(List<RvDetailAttachInfo> list);

    /**
     * 按rv单主键id，更新rv单备注信息
     * @param: list
     * @return:
     */
    int updateRvDetailRemarks(List<StacFormRvDetail> list);

    /**
     * 按业务单号，rv单号，批量更新凭证行项目号
     * @param: list
     * @return:
     */
    int batchUpdateBelnr(List<StacFormRvDetail> list);
}




