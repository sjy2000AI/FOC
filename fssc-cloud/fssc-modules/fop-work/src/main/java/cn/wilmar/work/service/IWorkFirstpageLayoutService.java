package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.WorkFirstpageLayout;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 首页个人配置Service接口
 * 
 * @author lujunda
 * @date 2026-04-15
 */
public interface IWorkFirstpageLayoutService extends IService<WorkFirstpageLayout>
{
    /**
     * 保存用户首页布局配置（根据id判断新增或修改）
     *
     * @param workFirstpageLayout 首页个人配置
     * @return 结果
     */
    boolean saveUserLayout(WorkFirstpageLayout workFirstpageLayout);

    /**
     * 根据用户编码查询首页布局配置（若有多条取第一条）
     *
     * @param userCode 用户编码
     * @return 首页个人配置
     */
    public WorkFirstpageLayout selectByUserCode(String userCode);
}
