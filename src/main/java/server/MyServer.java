package server;

import com.google.gson.Gson;
import server.Product;
import dto.ResponseDTO;
import dto.RequestDTO;
import server.ProductService;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class MyServer {
    public static void main(String[] args) {
        try {
            //1.20000번 포트로 대기중...
            ServerSocket ss = new ServerSocket(20000);
            System.out.println("[server] waiting 20000...");
            Socket socket = ss.accept(); //여기서 클라이언트랑 연결될때까지 대기중
            System.out.println("[server] connected!");

            //2.새로운 소켓에 버퍼달기 (BR,BW 서버 입장에선 요청을 읽고 써야하니까)
            InputStream in = socket.getInputStream();
            InputStreamReader ir = new InputStreamReader(in);
            BufferedReader br = new BufferedReader(ir);

            OutputStream out = socket.getOutputStream();
            OutputStreamWriter ow = new OutputStreamWriter(out);
            BufferedWriter bw = new BufferedWriter(ow);

            Gson gson = new Gson();

            ProductService productService = new ProductService(); //요청 올 때마다 만들지 말고 서버 시작할 때 한 번만 만들려고

            while (true) {
                //1.클라이언트로부터 받은 메세지
                String line = br.readLine(); // 엔터키까지 읽기 json 문자열 수신
                if (line == null) break;

                //2.파싱 (json string => Object)
                RequestDTO req = gson.fromJson(line, RequestDTO.class); //json 문자열 line을 RequestDTO 객체로 복원한다
                // => JSON → RequestDTO 객체

                //2-1. 파싱 검증 단계
                System.out.println("[server] method=" + req.getMethod());
                System.out.println("[server] id=" + req.getQuerystring().get("id"));

                try {


                    //3. 서비스 호출 (상품상세면 상품상세)
                    Integer id = req.getQuerystring().get("id"); //id를 꺼내는 줄
                    Product product = productService.findById(id);
                    if (product == null) throw new RuntimeException("id를 찾을 수 없습니다.");
                    ResponseDTO<Product> res = new ResponseDTO<>("ok", product);

                    //4.응답
                    String resJson = gson.toJson(res);
                    bw.write(resJson);
                    bw.write("\n");
                    bw.flush();
                } catch (Exception e) {
                    ResponseDTO<Object> res = new ResponseDTO<>(e.getMessage(), null);
                    String resJson = gson.toJson(res);
                    bw.write(resJson);
                    bw.write("\n");
                    bw.flush();
                }

            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}