package dto;

import lombok.Setter; // 이미 하던 세팅용
import lombok.Getter; //getMethod(), getQuerystring(), getBody() 자동 생성

import java.util.Map;

@Getter
@Setter
public class RequestDTO {
    private String method;
    private Map<String, Integer> querystring;
    private Object body;

}
