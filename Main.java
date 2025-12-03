public class Main {
    public interface TicketMachineState {
        void selectTicket(TicketMachine machine);
        void insertMoney(TicketMachine machine, double amount);
        void dispenseTicket(TicketMachine machine);
        void cancelTransaction(TicketMachine machine);
        void reset(TicketMachine machine);
    }

    public static class TicketMachine {
        private TicketMachineState currentState;
        private double currentBalance;
        private final double ticketPrice = 5.0; // Билет бағасы

        public final TicketMachineState IDLE_STATE = new IdleState();
        public final TicketMachineState WAITING_FOR_MONEY_STATE = new WaitingForMoneyState();
        public final TicketMachineState MONEY_RECEIVED_STATE = new MoneyReceivedState();
        public final TicketMachineState TICKET_DISPENSED_STATE = new TicketDispensedState();
        public final TicketMachineState TRANSACTION_CANCELED_STATE = new TransactionCanceledState();

        public TicketMachine() {
            currentState = IDLE_STATE; // Бастапқы состояние
            currentBalance = 0.0;
            System.out.println("Автомат іске қосылды. Билет бағасы: " + ticketPrice + " у.е.");
        }

        public void setState(TicketMachineState newState) {
            this.currentState = newState;
        }

        public TicketMachineState getCurrentState() {
            return currentState;
        }

        public double getCurrentBalance() {
            return currentBalance;
        }

        public double getTicketPrice() {
            return ticketPrice;
        }

        public void addBalance(double amount) {
            this.currentBalance += amount;
        }

        public void resetBalance() {
            this.currentBalance = 0.0;
        }

        public void selectTicket() {
            currentState.selectTicket(this);
        }

        public void insertMoney(double amount) {
            currentState.insertMoney(this, amount);
        }

        public void dispenseTicket() {
            currentState.dispenseTicket(this);
        }

        public void cancelTransaction() {
            currentState.cancelTransaction(this);
        }
    }

    static class IdleState implements TicketMachineState {
        @Override
        public void selectTicket(TicketMachine machine) {
            System.out.println("✅ Билет таңдалды. WaitingForMoney состояниесіне өту.");
            machine.setState(machine.WAITING_FOR_MONEY_STATE);
            System.out.println("   Мархабат, " + machine.getTicketPrice() + " у.е. салыңыз.");
        }

        @Override
        public void insertMoney(TicketMachine machine, double amount) {
            System.out.println(" Билет таңдалмайынша ақша салу мүмкін емес.");
        }

        @Override
        public void dispenseTicket(TicketMachine machine) {
            System.out.println(" Билет беру мүмкін емес.");
        }

        @Override
        public void cancelTransaction(TicketMachine machine) {
            System.out.println(" Тоқтату мүмкін емес. Транзакция әлі басталған жоқ.");
        }

        @Override
        public void reset(TicketMachine machine) {
            System.out.println("Жүйе бастапқы Idle состояниесінде тұр.");
        }
    }

    static class WaitingForMoneyState implements TicketMachineState {
        @Override
        public void selectTicket(TicketMachine machine) {
            System.out.println("ℹ Билет таңдалған. Төлем күтілуде.");
        }

        @Override
        public void insertMoney(TicketMachine machine, double amount) {
            machine.addBalance(amount);
            System.out.printf(" Салынды: %.2f у.е. Ағымдағы баланс: %.2f у.е.\n", amount, machine.getCurrentBalance());

            if (machine.getCurrentBalance() >= machine.getTicketPrice()) {
                System.out.println(" Қажетті сома жеткілікті. MoneyReceived состояниесіне өту.");
                machine.setState(machine.MONEY_RECEIVED_STATE);
                machine.dispenseTicket(); // Автоматты түрде билетті беру
            } else {
                System.out.printf("   Қаражат жеткіліксіз. Тағы %.2f у.е. салыңыз.\n", (machine.getTicketPrice() - machine.getCurrentBalance()));
            }
        }

        @Override
        public void dispenseTicket(TicketMachine machine) {
            System.out.println(" Билет беру мүмкін емес. Толық төлем күтілуде.");
        }

        @Override
        public void cancelTransaction(TicketMachine machine) {
            double refund = machine.getCurrentBalance();
            System.out.printf(" Транзакция тоқтатылды. Қайтару: %.2f у.е.\n", refund);
            machine.resetBalance();
            machine.setState(machine.TRANSACTION_CANCELED_STATE);
            machine.getCurrentState().reset(machine);
        }

        @Override
        public void reset(TicketMachine machine) { /* reset арқылы тікелей шақырылмайды */ }
    }

    static class MoneyReceivedState implements TicketMachineState {
        @Override
        public void selectTicket(TicketMachine machine) {
            System.out.println("ℹ Билет таңдалған. Билет беру күтілуде.");
        }

        @Override
        public void insertMoney(TicketMachine machine, double amount) {
            machine.addBalance(amount);
            System.out.printf("ℹ Қосымша ақша салынды: %.2f у.е. Жалпы баланс: %.2f у.е.\n", amount, machine.getCurrentBalance());
        }

        @Override
        public void dispenseTicket(TicketMachine machine) {
            double change = machine.getCurrentBalance() - machine.getTicketPrice();
            System.out.println(" Билет берілуде.");
            machine.resetBalance();

            if (change > 0) {
                System.out.printf("   Қайтарылатын ақша: %.2f у.е.\n", change);
            }

            System.out.println(" Билет берілді. TicketDispensed состояниесіне өту.");
            machine.setState(machine.TICKET_DISPENSED_STATE);
            machine.getCurrentState().reset(machine);
        }

        @Override
        public void cancelTransaction(TicketMachine machine) {
            double refund = machine.getCurrentBalance();
            System.out.printf(" Тоқтату. Барлық соманы қайтару: %.2f у.е.\n", refund);
            machine.resetBalance();
            machine.setState(machine.TRANSACTION_CANCELED_STATE);
            machine.getCurrentState().reset(machine);
        }

        @Override
        public void reset(TicketMachine machine) { /* reset арқылы тікелей шақырылмайды */ }
    }

    // --- Нақты класс состояния: TicketDispensed (Билет берілді) ---
    static class TicketDispensedState implements TicketMachineState {
        @Override
        public void selectTicket(TicketMachine machine) {
            System.out.println(" Жүйенің сброс күту керек.");
        }
        @Override
        public void insertMoney(TicketMachine machine, double amount) {
            System.out.println(" Жүйенің сброс күту керек.");
        }
        @Override
        public void dispenseTicket(TicketMachine machine) {
            System.out.println(" Билет екі рет берілмейді.");
        }
        @Override
        public void cancelTransaction(TicketMachine machine) {
            System.out.println(" Транзакция аяқталды, тоқтату мүмкін емес.");
        }
        @Override
        public void reset(TicketMachine machine) {
            System.out.println("🔄 Билет беру аяқталды. Idle состояниесіне сброс.");
            machine.setState(machine.IDLE_STATE);
        }
    }

    static class TransactionCanceledState implements TicketMachineState {
        @Override
        public void selectTicket(TicketMachine machine) {
            System.out.println(" Тоқтатуды/қайтаруды аяқтауды күтіңіз.");
        }
        @Override
        public void insertMoney(TicketMachine machine, double amount) {
            System.out.println(" Тоқтатуды/қайтаруды аяқтауды күтіңіз.");
        }
        @Override
        public void dispenseTicket(TicketMachine machine) {
            System.out.println(" Тоқтатылған транзакция бойынша билет беру мүмкін емес.");
        }
        @Override
        public void cancelTransaction(TicketMachine machine) {
            System.out.println(" Транзакция қазірдің өзінде тоқтатылған.");
        }
        @Override
        public void reset(TicketMachine machine) {
            System.out.println(" Транзакция тоқтатылды. Idle состояниесіне сброс.");
            machine.setState(machine.IDLE_STATE);
        }
    }

    public static void main(String[] args) {
        TicketMachine machine = new TicketMachine();

        System.out.println("\n--- Сценарий 1: Сәтті сатып алу, қайтарылатын ақшамен ---");
        machine.selectTicket();
        machine.insertMoney(3.0);
        machine.insertMoney(4.0);

        System.out.println("\n--- Сценарий 2: Транзакцияны тоқтату ---");
        machine.selectTicket();
        machine.insertMoney(2.0);
        machine.cancelTransaction();
    }
}