package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.enums.UploadEntryEnum;

/**
 * 利润目标达成上传 - 入口启用配置。
 * 判断某上传入口是否对当前环境开放；D7 可对接配置中心或表。
 */
public interface IUploadEntryConfigService {

    /**
     * 该上传入口是否已启用
     */
    boolean isEnabled(UploadEntryEnum entry);
}
