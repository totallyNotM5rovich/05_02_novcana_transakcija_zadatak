//Vježba 16:
//Kreirati novi Java projekt koji će sadržavati perzistentnu klasu „Account” s varijablama „id” (Long), „username” (String) i „balance” (BigDecimal) te odgovarajuću konfiguraciju u datoteci „hibernate.cfg.xml”.
//Kreirati novu klasu „HibernateUtil” koja će sadržavati privatnu metodu „buildSessionFactory” te javne metode „getSessionFactory” koja će vraćati kreirani „sessionFactory” objekt te metodu „shutdown” koja će zatvarati objekt „sessionFactory”.
//Kreirati klasu koja će sadržavati „main” metodu koja će imati metode za kreiranje objekta klase „Account” korištenjem sesije i transakcije, metodu za provođenje jedne transakcije koja prenosi sredstva s jednog računa na drugi te obavlja „commit” ako ima dovoljno sredstava na bankovnom računa, odnosno „rollback” ako nema dovoljno sredstava.
//Na kraju napisati metodu za provjeru stanja zadanog računa koja također koristi Hibernate sesiju.
//
//Primjer implementacije metode za kreiranje računa je prikazan u nastavku:
//public static Long createAccount(String username, BigDecimal initialBalance) {
//    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
//        Transaction transaction = session.beginTransaction();
//        Account account = new Account(username, initialBalance);
//        Long accountId = (Long) session.save(account);
//        transaction.commit()
//        System.out.println("Account created with ID: " + accountId);
//        return accountId;
//    }
//}
//
//izgled upita za dohvaćanje korisnika iz tablice:
//Account receiverAccount = (Account) session.createQuery("FROM Account WHERE username = :username")
//        .setParameter("username", receiverUsername)
//        .uniqueResult();

package org.example;


import org.example.model.Account;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Account posiljatelj = new Account("Posiljatelj", new BigDecimal(345));
        kreiranjeRacuna(posiljatelj);

        Account primatelj = new Account("Primatelj", new BigDecimal(50));
        kreiranjeRacuna(primatelj);

        novcanaTransakcija(posiljatelj, primatelj, new BigDecimal(200));

        novcanaTransakcija(posiljatelj, primatelj, new BigDecimal(200));

        HibernateUtil.shutdown();
    }

    private static void kreiranjeRacuna(Account racun) {
        Transaction t = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            t = s.beginTransaction();
            s.persist(racun);
            t.commit();
            System.out.println("Racun uspjesno kreiran!");
        } catch (Exception e) {
            if (t != null) {
                t.rollback();
                System.out.println("Neuspjesno kreiranje racuna!");
            }
            e.printStackTrace();
        }
    }

    private static void novcanaTransakcija(Account posiljatelj, Account primatelj, BigDecimal iznos) {
        Transaction t = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            t = s.beginTransaction();
            Account posiljateljPO = s.get(Account.class, posiljatelj.getId());
            Account primateljPO = s.get(Account.class, primatelj.getId());

            if(posiljateljPO.getBalance().doubleValue() >= iznos.doubleValue()) {
                posiljateljPO.setBalance(posiljateljPO.getBalance().subtract(iznos));
                s.merge(posiljateljPO);

                primateljPO.setBalance(primateljPO.getBalance().add(iznos));
                s.merge(primateljPO);

                t.commit();
                System.out.println("Novcana transakcija uspjesno izvrsena!");
            } else {
                System.out.println("Nedovoljan iznos na racunu!");
                t.rollback();
            }
        } catch (Exception e) {
            if (t != null) {
                t.rollback();
            }
            e.printStackTrace();
        }
        System.out.println("Stanja racuna nakon novcane transakcije:");
        provjeraStanjaRacuna(posiljatelj, primatelj);
    }

    private static void provjeraStanjaRacuna(Account posiljatelj, Account primatelj) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Account posiljateljPO = s.get(Account.class, posiljatelj.getId());
            Account primateljPO = s.get(Account.class, primatelj.getId());

            System.out.printf("Stanje racuna %s: %.2f\r\n", posiljateljPO.getUsername(), posiljateljPO.getBalance());
            System.out.printf("Stanje racuna %s: %.2f\r\n", primateljPO.getUsername(), primateljPO.getBalance());
        }
    }
}