package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormMatchUpdate;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 无法匹配流程-对账平台推送变更数据表【diff_form_match_update】的数据库操作Service
 * @Author: xinpu
 * @Date: 2024-01-03 17:34
 * @Version: v1.0
 **/
public interface IDiffFormMatchUpdateService extends IService<DiffFormMatchUpdate> {
    /**
     * @Description 根据业务单号查询待更新数据数量
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormMatchUpdate>
     * @Author xinpu
     * @Date 2024-01-09 16:34
     */
    Long countUpdateDataByBusinessId(String businessId);

    /**
     * @Description 确认待变更数据，加入未匹配流程。
     * @param businessId 业务单号
     * @return int
     * @Author xinpu
     * @Date 2024-01-10 11:04
     */
    boolean confirmUpdateData(String businessId);

}
