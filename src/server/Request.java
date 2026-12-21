package server;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Request implements Serializable {
    private String action;            
    private Map<String, Object> body;   

    public Request(String action) {
        this.action = action;
        this.body = new HashMap<>();    
    }

     public void put(String key, Object value) {
        body.put(key, value);
    }

    public Object get(String key) {
        return body.get(key);
    }

    public String getAction() {
        return action;
    }
}