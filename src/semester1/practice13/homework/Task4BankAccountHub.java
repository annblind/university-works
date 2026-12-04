package semester1.practice12.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

abstract class Account {
    private final String iban;
    private final String owner;
    protected double balance;

    public Account(String iban, String owner, double initialBalance) {
        if (iban == null || iban.trim().isEmpty()) {
            throw new IllegalArgumentException("IBAN не може бути порожнім");
        }
        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("Ім'я власника не може бути порожнім");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Початковий баланс не може бути від'ємним");
        }
        this.iban = iban;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public String getIban() {
        return iban;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return false;
        }
        balance += amount;
        return true;
    }

    public abstract boolean withdraw(double amount);

    public abstract String getAccountType();
}

class StandardAccount extends Account {
    public StandardAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = amount * 1.01;
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)
                || balance + 1e-9 < total) {
            return false;
        }
        balance -= total;
        if (Math.abs(balance) < 1e-9) {
            balance = 0.0;
        }
        return true;
    }

    @Override
    public String getAccountType() {
        return "Standard";
    }
}

class SavingsAccount extends Account {
    private static final double MINIMUM_BALANCE = 1000.0;

    public SavingsAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)
                || balance - amount < MINIMUM_BALANCE) {
            return false;
        }
        balance -= amount;
        if (Math.abs(balance) < 1e-9) {
            balance = 0.0;
        }
        return true;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

class Bank {
    private final HashMap<String, Account> accounts = new HashMap<>();
    private final HashMap<String, Integer> txCountByIban = new HashMap<>();

    public boolean openAccount(Account account) {
        if (account == null || accounts.containsKey(account.getIban())) {
            return false;
        }
        accounts.put(account.getIban(), account);
        txCountByIban.put(account.getIban(), 0);
        return true;
    }

    public boolean transfer(String fromIban, String toIban, double amount) {
        if (fromIban == null || toIban == null || fromIban.equals(toIban)) {
            return false;
        }

        Account from = accounts.get(fromIban);
        Account to = accounts.get(toIban);
        if (from == null || to == null || amount <= 0
                || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return false;
        }

        if (!from.withdraw(amount)) {
            return false;
        }
        // Сума переказу зараховується отримувачу без комісії відправника.
        to.deposit(amount);
        txCountByIban.put(fromIban, txCountByIban.getOrDefault(fromIban, 0) + 1);
        txCountByIban.put(toIban, txCountByIban.getOrDefault(toIban, 0) + 1);
        return true;
    }

    public int closeZeroBalanceAccounts() {
        int removed = 0;
        Iterator<Map.Entry<String, Account>> iterator = accounts.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Account> entry = iterator.next();
            if (Math.abs(entry.getValue().getBalance()) < 1e-9) {
                String iban = entry.getKey();
                iterator.remove();
                txCountByIban.remove(iban);
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Double> getBalanceByOwner() {
        HashMap<String, Double> balances = new HashMap<>();
        for (Account account : accounts.values()) {
            String owner = account.getOwner();
            balances.put(owner, balances.getOrDefault(owner, 0.0) + account.getBalance());
        }
        return balances;
    }

    public HashMap<String, Integer> getTxCountsCopy() {
        return new HashMap<>(txCountByIban);
    }

    public HashMap<String, Account> getAccountsCopy() {
        return new HashMap<>(accounts);
    }
}

public class Task4BankAccountHub {
    public static void main(String[] args) {
        Bank bank = new Bank();

        bank.openAccount(new StandardAccount("UA-01", "Ірина", 5050.0));
        bank.openAccount(new SavingsAccount("UA-02", "Ірина", 3000.0));
        bank.openAccount(new StandardAccount("UA-03", "Богдан", 2000.0));
        bank.openAccount(new StandardAccount("UA-04", "Олег", 0.0));

        System.out.println("================ 💳 БАНКІВСЬКА СИСТЕМА (HASHMAP + ООП) ================");
        System.out.println("--- Виконання переказів ---");

        boolean first = bank.transfer("UA-01", "UA-03", 1000.0);
        if (first) {
            System.out.printf("  ✅ Переказ UA-01 -> UA-03 на 1000.00 грн виконано (з комісією 1%%: списано 1010.00)%n");
        }

        boolean second = bank.transfer("UA-02", "UA-03", 2500.0);
        if (!second) {
            System.out.println("  ❌ Відхилено переказ UA-02 -> UA-03 на 2500.00 грн (порушення мін. залишку 1000.00)");
        }

        boolean third = bank.transfer("UA-02", "UA-01", 1500.0);
        if (third) {
            System.out.println("  ✅ Переказ UA-02 -> UA-01 на 1500.00 грн виконано (Savings: комісія 0%)");
        }

        System.out.println("\n--- Закриття порожніх рахунків через Iterator ---");
        int closed = bank.closeZeroBalanceAccounts();
        System.out.printf("  🗑️ Закрито рахунків із балансом 0.00: %d (UA-04)%n", closed);

        System.out.println("\n--- Активні рахунки та лічильники операцій ---");
        HashMap<String, Account> accounts = bank.getAccountsCopy();
        HashMap<String, Integer> txCounts = bank.getTxCountsCopy();
        String[] ibanOrder = {"UA-01", "UA-02", "UA-03"};
        for (String iban : ibanOrder) {
            Account account = accounts.get(iban);
            if (account != null) {
                System.out.printf("  • %s [%-8s | %s]: %7.2f грн | Операцій: %d%n",
                        iban, account.getAccountType(), account.getOwner(),
                        account.getBalance(), txCounts.getOrDefault(iban, 0));
            }
        }

        System.out.println("\n--- Сумарний капітал по власниках (HashMap) ---");
        HashMap<String, Double> ownerBalances = bank.getBalanceByOwner();
        String[] ownerOrder = {"Ірина", "Богдан"};
        double total = 0.0;
        for (String owner : ownerOrder) {
            double balance = ownerBalances.getOrDefault(owner, 0.0);
            System.out.printf("  • %-6s: %7.2f грн%n", owner, balance);
            total += balance;
        }
        System.out.printf("  💰 Загальний фонд банку: %.2f грн%n", total);
        System.out.println("========================================================================");
    }
}
