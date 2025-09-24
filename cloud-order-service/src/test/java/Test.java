import java.util.Optional;

public class Test {

    public static class User{
        private String name;
    }

    public static void main(String[] args) {
        Integer a = 11;
        Optional<Integer> b = Optional.of(a);
        Optional<Integer> c = b.filter(integer -> integer > 10);

        c.ifPresent(System.out::println);



        if (c.isPresent()) {
            System.out.println(c.get());
        }else {
            System.out.println("123");
        }

        User user = new User();
        User u = Optional.ofNullable(user).orElse(new User());
    }
}
