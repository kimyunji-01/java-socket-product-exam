package server;

public class ProductService {

    public Product findById(int id) { //findById(int id) : id를 받아서 상품을 찾아주는 메서드
        if (id == 1){
            return new Product(1,"바나나",1000,10);
        } else if (id==2) {
            return new Product(2,"사과",2000,5);

        }else{
            throw new RuntimeException("id를 찾을 수 없습니다.");
        }

    }
}