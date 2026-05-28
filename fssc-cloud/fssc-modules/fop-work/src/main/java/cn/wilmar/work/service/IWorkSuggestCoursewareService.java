package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkSuggestCourseware;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IWorkSuggestCoursewareService extends IService<WorkSuggestCourseware> {

    List<WorkSuggestCourseware> selectWorkSuggestCoursewareList(WorkSuggestCourseware query);

    WorkSuggestCourseware selectWorkSuggestCoursewareById(String id);

    boolean insertWorkSuggestCourseware(WorkSuggestCourseware entity);

    boolean updateWorkSuggestCourseware(WorkSuggestCourseware entity);

    boolean deleteWorkSuggestCoursewareByIds(String[] ids);

    String importWorkSuggestCourseware(List<WorkSuggestCourseware> dataList, boolean updateSupport, String operName);
}
