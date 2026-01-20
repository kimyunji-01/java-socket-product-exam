package dto;

public class ResponseDTO<T> {
    private String msg;
    private T body;

    public ResponseDTO(String msg, T body){
    this.msg = msg;
    this.body = body;
    }
}
