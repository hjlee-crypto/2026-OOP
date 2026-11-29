package check;
import domain.customer.*;

public class CustomerCheck {
    private static int count;
    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name); count++;
    }
    public static void main(String[] args) {
        Customer a = new Customer(1, "고객 A"), b = new Customer(2, "고객 B");
        CustomerRepository repo = new CustomerRepository();
        repo.add(a); repo.add(b);
        check("등록 및 검색", repo.size()==2 && repo.findById(1)==a && repo.findById(99)==null);
        boolean rejected=false;
        try { repo.add(new Customer(1,"중복")); } catch (IllegalArgumentException e) { rejected=true; }
        check("중복 ID 거부", rejected && repo.size()==2);
        rejected=false;
        try { repo.findAll().clear(); } catch (UnsupportedOperationException e) { rejected=true; }
        check("목록 보호", rejected && repo.size()==2);
        check("독립 포인트", a.addPoints(100) && b.getPoints()==0);
        check("잘못된 포인트 변경", !a.addPoints(-1) && !a.usePoints(101) && !a.usePoints(0) && a.getPoints()==100);
        rejected=false;
        try { new Customer(0," "); } catch (IllegalArgumentException e) { rejected=true; }
        check("잘못된 고객 생성", rejected);
        System.out.println("CustomerCheck: " + count + " passed");
    }
}
