package cn.wilmar.work.service.impl;

import cn.wilmar.work.domain.WorkSuggestCourseware;
import cn.wilmar.work.domain.WorkSuggestJobStdFile;
import cn.wilmar.work.domain.vo.SuggestOptionItemVo;
import cn.wilmar.work.mapper.WorkSuggestCoursewareMapper;
import cn.wilmar.work.mapper.WorkSuggestJobStdFileMapper;
import cn.wilmar.work.service.IWorkSuggestOptionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkSuggestOptionServiceImpl implements IWorkSuggestOptionService {

    private final WorkSuggestJobStdFileMapper jobStdFileMapper;
    private final WorkSuggestCoursewareMapper coursewareMapper;

    public WorkSuggestOptionServiceImpl(WorkSuggestJobStdFileMapper jobStdFileMapper,
                                        WorkSuggestCoursewareMapper coursewareMapper) {
        this.jobStdFileMapper = jobStdFileMapper;
        this.coursewareMapper = coursewareMapper;
    }

    @Override
    public List<SuggestOptionItemVo> listJobStdFileOptions() {
        List<WorkSuggestJobStdFile> rows = jobStdFileMapper.selectList(
                new LambdaQueryWrapper<WorkSuggestJobStdFile>()
                        .eq(WorkSuggestJobStdFile::getStatus, "0")
                        .orderByAsc(WorkSuggestJobStdFile::getItemName));
        return rows.stream()
                .map(r -> {
                    String name = r.getItemName();
                    return new SuggestOptionItemVo(name, name);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SuggestOptionItemVo> listCoursewareOptions() {
        List<WorkSuggestCourseware> rows = coursewareMapper.selectList(
                new LambdaQueryWrapper<WorkSuggestCourseware>()
                        .eq(WorkSuggestCourseware::getStatus, "0")
                        .orderByAsc(WorkSuggestCourseware::getItemName));
        return rows.stream()
                .map(r -> {
                    String name = r.getItemName();
                    return new SuggestOptionItemVo(name, name);
                })
                .collect(Collectors.toList());
    }
}
