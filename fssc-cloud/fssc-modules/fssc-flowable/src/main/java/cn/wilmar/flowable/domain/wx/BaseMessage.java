package cn.wilmar.flowable.domain.wx;

import lombok.Data;
import java.io.Serializable;

@Data
public class BaseMessage implements Serializable {
    private static final long serialVersionUID = 5063374783759519418L;
    private String touser;
    private String msgtype;
    private String agentid;

}
