package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgConfirmationContact;
import cn.wilmar.acrc.domain.dto.ConfirmationContactTemplate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【cfg_confirmation_contact(询证对接人配置表)】的数据库操作Service
* @createDate 2025-04-21 14:28:19
*/
public interface ICfgConfirmationContactService extends IService<CfgConfirmationContact> {

    /**
     * @MethodName: queryAllCfg
     * @Description: 查询所有询证对接人信息
     * @Author: yangmingrui
     * @Date: 2025/4/21 14:44
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgConfirmationContact>
     */
    List<CfgConfirmationContact> queryAllCfg();

    /**
     * @MethodName: getTemplateDemoData
     * @Description: 获取下载模板示例数据
     * @Author: yangmingrui
     * @Date: 2025/4/21 16:11
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.ConfirmationContactTemplate>
     */
    List<ConfirmationContactTemplate> getTemplateDemoData();

    /**
     * @MethodName: checkData
     * @Description: 校验数据
     * @Author: yangmingrui
     * @Date: 22025-4-21 17:40:19
     * @param: input 传入数据
     * @param: isImport 是否是导入
     * @return: java.lang.String
     */
    String checkData(List<CfgConfirmationContact> input, boolean isImport);

}
