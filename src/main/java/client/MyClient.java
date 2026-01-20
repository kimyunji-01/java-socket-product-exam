package client;

import com.google.gson.Gson;
import dto.RequestDTO;
import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class MyClient {
    public static void main(String[] args) {

        try {
            // 1. Socket 연결 완료
            Socket socket = new Socket("localhost", 20000);

            // 2. 키보드 입력 버퍼
            InputStream keyStream = System.in;
            InputStreamReader keyReader = new InputStreamReader(keyStream);
            BufferedReader keyBuf = new BufferedReader(keyReader);


            // 3. BW 버퍼
            OutputStream out = socket.getOutputStream();
            OutputStreamWriter ow = new OutputStreamWriter(out);
            BufferedWriter bw = new BufferedWriter(ow);

            // 4. BR 버퍼
            InputStream in = socket.getInputStream();
            InputStreamReader ir = new InputStreamReader(in);
            BufferedReader br = new BufferedReader(ir);

            Gson gson = new Gson();
            while(true){
                // 요청
                String keyboardData = keyBuf.readLine();

                if ("exit".equals(keyboardData)) {
                    bw.write("exit\n");
                    bw.flush();
                    break;
                }
                String[] parts = keyboardData.split(" ");
                String method = parts[0]; //“요청 방식(get)을 method라는 이름의 변수에 담아라”
                int id = Integer.parseInt(parts[1]); //문자열로 들어온 id를 숫자(int)로 바꿔서 id라는 변수에 저장해라

                Map<String,Integer> querystring = new HashMap<>();
                querystring.put("id",id); //사용자가 입력한 id

                RequestDTO req = new RequestDTO();

                //req안에 method/querystring/body넣기
                req.setMethod(method);
                req.setQuerystring(querystring);
                req.setBody(null);

                // {"method":"get","querystring":{"id":1}}
                String json = gson.toJson(req); // json을 담은 이유는 서버로 전달되는 데이터는 문자열 이니까

                bw.write(json);
                bw.write("\n");
                bw.flush();

                // 응답
                String line = br.readLine();

                System.out.println(line);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }


    }
}