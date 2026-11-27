import java.util.InputMismatchException;
import java.util.Scanner;

class InsufficientFundsException extends Exception {
    public InsufficientFundsException(double requestedAmount) {
        super("Requested amount " + requestedAmount
                + " is above the MWK 500,000 ceiling.");
    }
}

class BankAccount {
    private double balance;
    public static final double WITHDRAWAL_LIMIT = 500000.00;

    public BankAccount(double openingBalance) {
        balance = openingBalance;
    }

    public void deposit(double amount) {
        synchronized (this) {
            if (amount <= 0) {
                System.out.println("Deposit ignored: amount must be positive.");
                return;
            }
            balance += amount;
            System.out.println("Depositor deposited MWK " + amount
                    + ". Balance = MWK " + balance);
            notifyAll();
        }
    }

    public void withdraw(double amount)
            throws InsufficientFundsException {
        synchronized (this) {
            if (amount > WITHDRAWAL_LIMIT) {
                throw new InsufficientFundsException(amount);
            }
            while (amount > balance) {
                System.out.println("Withdrawer waiting: balance is too low.");
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            balance -= amount;
            System.out.println("Withdrawer withdrew MWK " + amount
                    + ". Balance = MWK " + balance);
        }
    }

    public double getBalance() {
        synchronized (this) {
            return balance;
        }
    }
}

class Depositor implements Runnable {
    private final BankAccount account;

    public Depositor(BankAccount account) {
        this.account = account;
    }

    public void run() {
        for (int i = 1; i <= 5; i++) {
            account.deposit(75000.00);
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

class Withdrawer extends Thread {
    private final BankAccount account;

    public Withdrawer(BankAccount account) {
        this.account = account;
        setName("Withdrawer");
    }

    public void run() {
        for (int i = 1; i <= 5; i++) {
            try {
                account.withdraw(60000.00);
            } catch (InsufficientFundsException e) {
                System.out.println("Withdrawal rejected: " + e.getMessage());
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

public class MultithreadedBank {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        double openingBalance = 0.0;
        String holderName = "";

        try {
            System.out.print("Enter account holder name: ");
            holderName = input.nextLine();
            System.out.print("Enter opening balance: ");
            openingBalance = input.nextDouble();

            if (openingBalance < 0) {
                throw new IllegalArgumentException(
                        "The opening balance cannot be negative.");
            }

            BankAccount account = new BankAccount(openingBalance);
            Thread depositor = new Thread(new Depositor(account), "Depositor");
            Withdrawer withdrawer = new Withdrawer(account);

            depositor.setPriority(Thread.MAX_PRIORITY);
            withdrawer.setPriority(Thread.MIN_PRIORITY);

            depositor.start();
            withdrawer.start();

            depositor.join();
            withdrawer.join();

            System.out.println("Transactions completed for " + holderName);
            System.out.printf("Final balance: MWK %.2f%n",
                    account.getBalance());

        } catch (InputMismatchException e) {
            System.out.println("Invalid input: enter a numeric opening balance.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid balance: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Main thread was interrupted.");
            Thread.currentThread().interrupt();
        } finally {
            input.close();
            System.out.println("Bank system session closed.");
        }
    }
}