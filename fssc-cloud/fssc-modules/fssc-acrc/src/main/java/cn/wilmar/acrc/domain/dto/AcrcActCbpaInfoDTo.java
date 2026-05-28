package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class AcrcActCbpaInfoDTo {
    // ACT清单
    private List<AcrcActInfoDTO> actList;
    // CBPA清单
    private List<AcrcCbpaInfoDTO> cbpaList;

}
