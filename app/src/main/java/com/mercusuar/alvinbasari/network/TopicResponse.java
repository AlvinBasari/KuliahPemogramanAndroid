package com.mercusuar.alvinbasari.network;

import java.util.List;

public class TopicResponse extends ApiResponse {
    private List<Topic> data;

    public List<Topic> getData() {
        return data;
    }

    public void setData(List<Topic> data) {
        this.data = data;
    }
}
