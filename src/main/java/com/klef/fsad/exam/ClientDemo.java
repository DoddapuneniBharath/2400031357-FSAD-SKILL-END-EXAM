package com.klef.fsad.exam;

import java.util.Date;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class ClientDemo {

    private static SessionFactory factory;

    public static void main(String[] args) {

        // Build SessionFactory from hibernate.cfg.xml
        factory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();

        // I. Insert a new record into the database
        System.out.println("========== INSERT OPERATION ==========");
        int insertedId = insertInventory("mobile", "Dell Inspiron 15 inch", new Date(), "Available", 26, 75000.00);
        System.out.println("Record inserted successfully with ID: " + insertedId);

        // II. Update the name of the record
        System.out.println("\n========== UPDATE OPERATION ==========");
        updateInventoryName(insertedId, "mobile");
        System.out.println("Record with ID " + insertedId + " updated successfully.");

        // III. Delete the record based on the ID (commented out to see changes in DB)
        // System.out.println("\n========== DELETE OPERATION ==========");
        // deleteInventory(insertedId);
        // System.out.println("Record with ID " + insertedId + " deleted
        // successfully.");

        // Close the SessionFactory
        factory.close();
    }

    /**
     * Inserts a new Inventory record into the database.
     */
    public static int insertInventory(String name, String description, Date date, String status, int quantity,
            double price) {

        Session session = factory.openSession();
        Transaction transaction = null;
        int id = 0;

        try {
            transaction = session.beginTransaction();

            Inventory inventory = new Inventory(name, description, date, status, quantity, price);
            session.persist(inventory);

            transaction.commit();
            id = inventory.getId();

            System.out.println("Inserted: " + inventory);

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }

        return id;
    }

    /**
     * Deletes an Inventory record from the database based on the given ID.
     */
    public static void deleteInventory(int id) {

        Session session = factory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Inventory inventory = session.get(Inventory.class, id);

            if (inventory != null) {
                session.remove(inventory);
                System.out.println("Deleted: " + inventory);
            } else {
                System.out.println("No Inventory record found with ID: " + id);
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    /**
     * Updates the name of an Inventory record based on the given ID.
     */
    public static void updateInventoryName(int id, String newName) {

        Session session = factory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Inventory inventory = session.get(Inventory.class, id);

            if (inventory != null) {
                String oldName = inventory.getName();
                inventory.setName(newName);
                session.merge(inventory);
                System.out.println("Updated name from '" + oldName + "' to '" + newName + "'");
            } else {
                System.out.println("No Inventory record found with ID: " + id);
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
