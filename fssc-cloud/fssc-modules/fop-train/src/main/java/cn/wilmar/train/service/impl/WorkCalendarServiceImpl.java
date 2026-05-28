package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.WorkCalendar;
import cn.wilmar.train.mapper.WorkCalendarMapper;
import cn.wilmar.train.service.IWorkCalendarService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class WorkCalendarServiceImpl extends ServiceImpl<WorkCalendarMapper, WorkCalendar> implements IWorkCalendarService{
}
