package com.tomato.live.dto;

public class SupportChatResponse {

    private String intent;
    private String answer;
    private String orderCode;
    private String orderStatus;

    public SupportChatResponse(
            String intent,
            String answer,
            String orderCode,
            String orderStatus
    ) {
        this.intent = intent;
        this.answer = answer;
        this.orderCode = orderCode;
        this.orderStatus = orderStatus;
    }

    public String getIntent() {
        return intent;
    }

    public String getAnswer() {
        return answer;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public String getOrderStatus() {
        return orderStatus;
    }
}