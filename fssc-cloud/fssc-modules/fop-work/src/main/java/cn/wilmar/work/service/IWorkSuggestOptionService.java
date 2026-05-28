package cn.wilmar.work.service;

import cn.wilmar.work.domain.vo.SuggestOptionItemVo;

import java.util.List;

public interface IWorkSuggestOptionService {

    List<SuggestOptionItemVo> listJobStdFileOptions();

    List<SuggestOptionItemVo> listCoursewareOptions();
}
