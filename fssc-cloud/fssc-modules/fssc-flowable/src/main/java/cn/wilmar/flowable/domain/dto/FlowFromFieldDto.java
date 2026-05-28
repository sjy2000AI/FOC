package cn.wilmar.flowable.domain.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author Tony
 * @date 2021/3/31 23:20
 */
@Data
public class FlowFromFieldDto implements Serializable {

    private Object fields;
}
