package mg.ituprom16.utils;

import java.util.HashMap;

public class ModelAndView {
    private String url;
    private HashMap<String, Object> data;

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public HashMap<String, Object> getData() {
        return this.data;
    }

    public void setData(HashMap<String, Object> data) {
        this.data = data;
    }

    public ModelAndView(String url) {
        this.url = url;
        this.data = new HashMap<>();
    }

    public void addObject(String key, Object valueObject) {
        this.data.put(key, valueObject);
    }

    public Object getObject(String keyString) {
        return this.data.get(keyString);
    }
}
