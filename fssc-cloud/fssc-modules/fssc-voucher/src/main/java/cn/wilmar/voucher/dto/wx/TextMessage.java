package cn.wilmar.voucher.dto.wx;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TextMessage extends BaseMessage {

    private Map<String, String> text = new HashMap<>();

    public TextMessage() {
        this.setMsgtype("text");
    }

    public void setContent(String content) {
        this.text.put("content", content);
    }

}
