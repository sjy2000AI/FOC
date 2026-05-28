package cn.wilmar.train.service;

import cn.wilmar.train.domain.MaycurCarOrder;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MaycurFetchCarService extends IService<MaycurCarOrder> {

    void getDataNew(int startIndex, int endIndex, String appCodes, String startTime, String endTime);

//    void getData(int pageIndex, int pageSizeForThisThread, String appCodes, String startTime, String endTime);
}
