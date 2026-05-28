package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgAccountBasic;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_account_basic(对账平台基本配置表)】的数据库操作Service
 * @createDate 2024-09-09 16:38:25
 */
public interface ICfgAccountBasicService extends IService<CfgAccountBasic> {
    /**
     * @Description 查询对账提单类型清单
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-09-09 16:43
     */
    List<String> getAccountBillType();

    /**
     * @Description 刷新对账提单类型缓存
     * @param types 提单类型清单
     * @Author xinpu
     * @Date 2024-09-10 14:54
     */
    void refreshAccountBillTypeCache(List<String> types);
}
