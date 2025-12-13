package com.mwu.one.demo.restTemplateVSWebClient.restTemplate;
public class ApiResponse {
    // 与后端返回的 JSON 结构对应，例如：{"code":0,"message":"ok","data":{...}}
    private Object data;

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}