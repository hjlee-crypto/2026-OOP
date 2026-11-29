package domain.customer;

public class Customer {
    private final int id;
    private final String name;
    private MembershipGrade grade = MembershipGrade.NORMAL;
    private int points;
    private long totalPurchaseAmount;

    public Customer(int id, String name) {
        if (id <= 0 || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("고객 ID 또는 이름이 잘못되었습니다.");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public MembershipGrade getGrade() { return grade; }
    public int getPoints() { return points; }
    public long getTotalPurchaseAmount() { return totalPurchaseAmount; }

    public boolean addPoints(int amount) {
        if (amount <= 0 || amount > Integer.MAX_VALUE - points) return false;
        points += amount;
        return true;
    }

    public boolean usePoints(int amount) {
        if (amount <= 0 || amount > points) return false;
        points -= amount;
        return true;
    }

    public boolean addPurchaseAmount(int amount) {
        if (amount <= 0 || amount > Long.MAX_VALUE - totalPurchaseAmount) return false;
        totalPurchaseAmount += amount;
        updateGrade();
        return true;
    }

    public boolean removePurchaseAmount(int amount) {
        if (amount <= 0 || amount > totalPurchaseAmount) return false;
        totalPurchaseAmount -= amount;
        updateGrade();
        return true;
    }

    private void updateGrade() {
        grade = MembershipGrade.fromPurchaseAmount(totalPurchaseAmount);
    }

    @Override
    public String toString() {
        return id + " / " + name + " / " + grade + " / " + points + "P / 구매실적 " + totalPurchaseAmount + "원";
    }
}
