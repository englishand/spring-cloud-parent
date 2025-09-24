import org.example.entity.ProductMessage;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 集合中predicate函数使用测试
 */
public class PredicateTest {

    public static void main(String[] args) {
        List<ProductMessage> list = getProductMessages();

        List<Predicate<ProductMessage>> predicates = new ArrayList<>();
        predicates.add(i -> i.getRoleCode().equals("steadfast"));
        predicates.add(i -> StringUtils.hasText(i.getRoleName())&& i.getRoleName().contains("时"));

        Predicate<ProductMessage> predicate = predicates.stream()
                .reduce(Predicate::and).orElse(e -> true);

        predicates.add(i -> i.getId().equals("11111"));

        list.stream().filter(predicate).forEach(System.out::println);
    }

    private static List<ProductMessage> getProductMessages() {
        List<ProductMessage> list = new ArrayList<>();
        ProductMessage productMessage = new ProductMessage();
        productMessage.setId("11111");
        productMessage.setRoleCode("steadfast");
        productMessage.setRoleName("测试时啊手动阀");
        list.add(productMessage);
        ProductMessage productMessage2 = new ProductMessage();
        productMessage2.setId("22222");
        productMessage2.setRoleCode("steadfast");
        productMessage2.setRoleName("时间啊时间");
        list.add(productMessage2);
        System.out.println("测试");
        return list;
    }
}
