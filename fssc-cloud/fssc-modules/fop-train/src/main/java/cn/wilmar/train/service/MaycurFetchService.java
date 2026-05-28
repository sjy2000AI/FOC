package cn.wilmar.train.service;

import cn.wilmar.train.domain.MaycurFlightOrder;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MaycurFetchService extends IService<MaycurFlightOrder> {

    void getDataNew(int startIndex, int endIndex, String appCodes, String startTime, String endTime);

}
