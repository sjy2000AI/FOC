package cn.wilmar.work.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskTotalVo {
    private String name;
    private List deptList;
    private String startDate;
    private String endDate;
    private String documentTypeDesc;
}
