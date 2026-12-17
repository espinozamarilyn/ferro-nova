
package com.ferreteria.apiferreteria.generic;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseGeneric {

    private String type = "error";

    private List<String> listMessage = new ArrayList<>();

    public void success() {
        this.type = "success";
    }

    public void error() {
        this.type = "error";
    }

    public void warning() {
        this.type = "warning";
    }

    public void addMessage(String message) {
        this.listMessage.add(message);
    }
}
