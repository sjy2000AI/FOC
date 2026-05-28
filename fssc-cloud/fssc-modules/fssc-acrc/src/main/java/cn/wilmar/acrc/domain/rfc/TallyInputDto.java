package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: ZDF理货入参
 * @Author: xinpu
 * @Date: 2024-02-20 12:56
 * @Version: v1.0
 **/
@Data
public class TallyInputDto implements Serializable {
    @Alias("IT_GR")
    private List<TallyItGrDto> itGr;
}