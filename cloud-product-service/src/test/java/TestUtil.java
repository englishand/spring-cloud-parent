import org.springframework.util.StringUtils;

public class TestUtil {

    public static void main(String[] args) {
        String a = "a  b";
        System.out.println(StringUtils.hasText(a));


        if (true){
            System.out.println(1);
            if (true){
                System.out.println(2);
                return;
            }
            System.out.println(3);
        }
    }
}
