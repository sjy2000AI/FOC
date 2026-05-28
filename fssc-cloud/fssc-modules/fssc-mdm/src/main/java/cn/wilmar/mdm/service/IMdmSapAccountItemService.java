package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.domain.dto.GeneralLedgerAccountDTO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IMdmSapAccountItemService extends IService<MdmSapAccountItem> {
    /**
     * 获取科目
     *
     * @param dateFrom 开始时间
     * @param dateTo   结束日期
     * @return List
     */
    List<GeneralLedgerAccountDTO.AccountItem> getAccountItemFromSap(String dateFrom, String dateTo);

    /**
     * 保存或更新
     *
     * @param sapAccountItemList 科目
     * @return boolean
     */
    boolean saveOrUpdate(List<MdmSapAccountItem> sapAccountItemList);

    /**
     * 获取所有科目
     *
     * @return List
     */
    List<MdmSapAccountItem> getAllAccountItem();

    /**
     * 根据公司代码查询总账科目信息
     *
     * @param companyCode 公司代码
     * @return 总账科目信息列表
     */
    List<MdmSapAccountItem> selectByCompanyCode(String companyCode);

    /**
     * 根据总账科目编码或者名称模糊查询
     *
     * @param filter 过滤值
     * @return: java.util.List<cn.wilmar.mdm.api.domain.MdmSapAccountItem>
     * @author: zhanliangliang
     * @time: 2026/1/25 18:41
     */
    List<MdmSapAccountItem> getFilteredAccountItem(String filter);
}
