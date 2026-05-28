package cn.wilmar.flowable.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "mule")
@Component
@Data
public class MuleProperties {

    private String sourceSysId;

    private OA oa = new OA();

    @Data
    public class OA {
        private String targetSysId;
        private Header userApi = new Header();
        private Header createFlowApi = new Header();
        private Header submitFlowApi = new Header();
        private Header todoApi = new Header();
        private Header flowCatalogApi = new Header();
        private Header revokeWorkflowApi = new Header();
        private Header nodeInfoApi = new Header();
        private Header cancelWorkflowApi = new Header();
        private Header previewWorkflowApi = new Header();
        private Header editFormFieldsApi = new Header();
        private Header currentApproverApi = new Header();
        private Header forwardApi = new Header();
    }

    @Data
    public class Header {
        private String url;
        private String serviceName;
    }

}
