package cn.wilmar.flowable.domain.wx;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TextCardMessage extends BaseMessage {

    private Map<String, String> textcard = new HashMap<>();

    public TextCardMessage(){
        this.setMsgtype("textcard");
    }

    public void setTitle(String title) {
        this.textcard.put("title", title);
    }

    public void setDescription(String description) {
        this.textcard.put("description", description);
    }

    public void setUrl(String url) {
        this.textcard.put("url", url);
    }

    public void setBtnTxt(String btntxt) {
        this.textcard.put("btntxt", btntxt);
    }

    public Map<String, String> getTextcard() {
        return textcard;
    }

    public void setTextcard(Map<String, String> textcard) {
        this.textcard = textcard;
    }
}
