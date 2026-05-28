package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.domain.DiffFormBillMrtl;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import com.ruoyi.common.core.domain.TableColumn;
import com.ruoyi.common.core.domain.ValidateList;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description: 票折自动分摊物料接口
 * @Author: xinpu
 * @Date: 2025-01-06 18:57
 * @Version: v1.0
 **/
public interface IHandleBillAutoMrtlService {
    /**
     * @Description 自动分摊物料
     * @param businessId 业务ID
     * @return boolean
     * @Author xinpu
     * @Date 2025-01-06 18:58
     */
    boolean handleAutoMrtl(@NotBlank String businessId);

    /**
     * @Description 恢复默认分摊或自动分摊
     * @param businessId 业务单号
     * @return boolean
     * @Author xinpu
     * @Date 2025-01-22 14:38
     */
    boolean resetMrtlShareData(String businessId);

    /**
     * @Description 已分摊页签取消分摊
     * @param businessId 业务单号
     * @param data 待取消分摊数据
     * @return boolean
     * @Author xinpu
     * @Date 2025-02-10 13:09
     */
    boolean resetMrtlShareItemData(String businessId, ValidateList<DiffFormBillMrtl> data);


    /**
     * @Description 根据ids删除物料分摊拆分行
     * @param ids 行项目id集合
     * @return java.lang.Boolean
     * @Author xinpu
     * @Date 2025-01-21 16:06
     */
    boolean deleteMrtlSplitDataByIds(Long[] ids);

    /**
     * @Description 保存或更新物料分摊数据
     * @param businessId 业务单号
     * @param items 物料分摊数据
     * @return java.lang.Boolean
     * @Author xinpu
     * @Date 2025-01-21 16:07
     */
    boolean saveOrUpdateMrtlShareData(String businessId, List<DiffFormBillMrtl> items);

    /**
     * @Description 查询物料分摊数据
     * @param businessId 业务单号
     * @param dataType 数据类型;1-已分摊，0-待分摊
     * @return java.util.List<cn.wilmar.acrc.domain.DiffFormBillMrtl>
     * @Author xinpu
     * @Date 2025-01-21 16:07
     */
    List<DiffFormBillMrtl> getMrtlShareList(String businessId, int dataType);

    /**
     * @Description 导出物料分摊数据
     * @param response 响应对象
     * @param businessId 业务单号
     * @param: dataType 数据类型;1-已分摊，0-待分摊
     * @param: cols 过滤列信息
     * @Author xinpu
     * @Date 2025-01-21 16:08
     */
    void exportMrtlShareData(HttpServletResponse response, String businessId, int dataType, List<TableColumn> cols);

    /**
     * @Description 物料分摊提交前校验
     * @param businessId 业务单号
     * @return java.lang.Boolean
     * @Author xinpu
     * @Date 2025-02-14 12:49
     */
    boolean checkMrtlDataForSubmit(String businessId);

    /**
     * @Description 转换借贷项数据
     * @param businessId 业务ID
     * @return boolean
     * @Author xinpu
     * @Date 2025-01-22 14:38
     */
    boolean convertLoandData(String businessId);
}