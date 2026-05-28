package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkSuggestJobStdFile;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IWorkSuggestJobStdFileService extends IService<WorkSuggestJobStdFile> {

    List<WorkSuggestJobStdFile> selectWorkSuggestJobStdFileList(WorkSuggestJobStdFile query);

    WorkSuggestJobStdFile selectWorkSuggestJobStdFileById(String id);

    boolean insertWorkSuggestJobStdFile(WorkSuggestJobStdFile entity);

    boolean updateWorkSuggestJobStdFile(WorkSuggestJobStdFile entity);

    boolean deleteWorkSuggestJobStdFileByIds(String[] ids);

    String importWorkSuggestJobStdFile(List<WorkSuggestJobStdFile> dataList, boolean updateSupport, String operName);
}
