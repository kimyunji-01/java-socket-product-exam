package server;

public class ProductService {

    public Product findById(int id) { //findById(int id) : id를 받아서 상품을 찾아주는 메서드
        ProductRepository repo = new ProductRepository();
        Product p = repo.findById(id);
        return p;
    }
}