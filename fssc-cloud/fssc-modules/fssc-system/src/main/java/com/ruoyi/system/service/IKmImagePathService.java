package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.vo.EsbResponseVO;
import com.ruoyi.system.domain.KmImagePath;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.vo.KmImagePathVO;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【km_image_path(影像地址信息)】的数据库操作Service
* @createDate 2025-04-25 09:43:02
*/
public interface IKmImagePathService extends IService<KmImagePath> {

    /**
     * @MethodName: checkData
     * @Description: 校验数据
     * @Author: yangmingrui
     * @Date: 2025/4/25 9:56
     * @param: input
     * @return: java.lang.String
     */
    String checkData(List<KmImagePath> input);

    /**
     * @MethodName: setMarkDeleInfo
     * @Description: 设置标记删除信息
     * @Author: yangmingrui
     * @Date: 2025/4/25 10:04
     * @param: input
     */
    void setMarkDeleInfo(List<KmImagePath> input);

    /**
     * @MethodName: receiveImageInfo
     * @Description: 接收影像信息
     * @Author: yangmingrui
     * @Date: 2025/4/25 13:34
     * @param: input
     * @return: com.ruoyi.system.api.domain.vo.EsbResponseVO
     */
    EsbResponseVO receiveImageInfo(List<KmImagePathVO> input);

}
