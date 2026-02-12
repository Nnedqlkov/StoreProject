public class Desk {
    private int deskNumber;
    private Cashier currentCashier;

    public Desk(int deskNumber) {
        this.deskNumber = deskNumber;
    }

    public void assignCashier(Cashier cashier) {
        this.currentCashier = cashier;
    }

    public void removeCashier() {
        this.currentCashier = null;
    }

    public int getDeskNumber() {
        return deskNumber;
    }

    public Cashier getCurrentCashier() {
        return currentCashier;
    }

    public boolean isOccupied() {
        return currentCashier != null;
    }
}
