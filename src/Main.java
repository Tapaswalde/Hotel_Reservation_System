import java.sql.*;
import java.util.Scanner;

public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "@123";

    public static void main(String[] args) {

        try {

            // Load MySQL Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create Connection
            Connection con = DriverManager.getConnection(url, username, password);

            Scanner sc = new Scanner(System.in);

            while (true) {

                System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("6. Exit");

                System.out.print("Choose an option: ");

                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        reserveRoom(con, sc);
                        break;

                    case 2:
                        displayReservations(con);
                        break;

                    case 3:
                        getRoomNumber(con, sc);
                        break;

                    case 4:
                        updateReservation(con, sc);
                        break;

                    case 5:
                        deleteReservation(con, sc);
                        break;

                    case 6:
                        sc.close();
                        con.close();
                        exit();

                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // DISPLAY ALL RESERVATIONS
    private static void displayReservations(Connection con) {

        try {

            Statement stat = con.createStatement();

            ResultSet rs = stat.executeQuery("SELECT * FROM reservations");

            System.out.println("-------------------------------------------------------------------");
            System.out.printf("| %-5s | %-20s | %-10s | %-20s |\n",
                    "ID", "Guest Name", "Room No", "Reservation Date");
            System.out.println("-------------------------------------------------------------------");

            while (rs.next()) {

                int reservation_id = rs.getInt("reservation_id");
                String name = rs.getString("guest_name");
                int room = rs.getInt("room_number");
                Timestamp date = rs.getTimestamp("reservation_date");

                System.out.printf("| %-5d | %-20s | %-10d | %-20s |\n",
                        reservation_id, name, room, date.toString());
            }

            System.out.println("-------------------------------------------------------------------");

            rs.close();
            stat.close();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // RESERVE ROOM
    private static void reserveRoom(Connection con, Scanner sc) {

        try {

            sc.nextLine();

            System.out.print("Enter guest name: ");
            String guestName = sc.nextLine();

            System.out.print("Enter room number: ");
            int roomNumber = sc.nextInt();

            sc.nextLine();

            System.out.print("Enter contact number: ");
            String contactNumber = sc.nextLine();

            String sql = "INSERT INTO reservations(guest_name, room_number, contact_number) " +
                    "VALUES('" + guestName + "', " + roomNumber + ", '" + contactNumber + "')";

            Statement stat = con.createStatement();

            int affectedRows = stat.executeUpdate(sql);

            if (affectedRows > 0) {
                System.out.println("Reservation Successful!");
            } else {
                System.out.println("Reservation Failed!");
            }

            stat.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // GET ROOM NUMBER
    private static void getRoomNumber(Connection con, Scanner sc) {

        try {

            System.out.print("Enter reservation ID: ");
            int reservationId = sc.nextInt();

            sc.nextLine();

            System.out.print("Enter guest name: ");
            String guestName = sc.nextLine();

            String sql = "SELECT room_number FROM reservations WHERE reservation_id = "
                    + reservationId + " AND guest_name = '" + guestName + "'";

            Statement stat = con.createStatement();

            ResultSet rs = stat.executeQuery(sql);

            if (rs.next()) {

                int roomNumber = rs.getInt("room_number");

                System.out.println("Room Number: " + roomNumber);

            } else {

                System.out.println("Reservation not found.");

            }

            rs.close();
            stat.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // CHECK IF RESERVATION EXISTS
    private static boolean reservationExist(Connection con, int reservationId) {

        try {

            String query = "SELECT * FROM reservations WHERE reservation_id = " + reservationId;

            Statement stat = con.createStatement();

            ResultSet rs = stat.executeQuery(query);

            return rs.next();

        } catch (SQLException e) {

            System.out.println(e.getMessage());
            return false;
        }
    }

    // UPDATE RESERVATION
    private static void updateReservation(Connection con, Scanner sc) {

        try {

            System.out.print("Enter Reservation ID to update: ");
            int reservationId = sc.nextInt();

            if (!reservationExist(con, reservationId)) {
                System.out.println("Reservation not found.");
                return;
            }

            sc.nextLine();

            System.out.print("Enter new guest name: ");
            String newGuestName = sc.nextLine();

            System.out.print("Enter new room number: ");
            int newRoomNumber = sc.nextInt();

            sc.nextLine();

            System.out.print("Enter new contact number: ");
            String newContactNumber = sc.nextLine();

            String sql = "UPDATE reservations SET " +
                    "guest_name = '" + newGuestName + "', " +
                    "room_number = " + newRoomNumber + ", " +
                    "contact_number = '" + newContactNumber + "' " +
                    "WHERE reservation_id = " + reservationId;

            Statement stat = con.createStatement();

            int affectedRows = stat.executeUpdate(sql);

            if (affectedRows > 0) {
                System.out.println("Reservation updated successfully!");
            } else {
                System.out.println("Update failed.");
            }

            stat.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // DELETE RESERVATION
    private static void deleteReservation(Connection con, Scanner sc) {

        try {

            System.out.print("Enter Reservation ID to delete: ");
            int reservationId = sc.nextInt();

            if (!reservationExist(con, reservationId)) {
                System.out.println("Reservation not found.");
                return;
            }

            String sql = "DELETE FROM reservations WHERE reservation_id = " + reservationId;

            Statement stat = con.createStatement();

            int affectedRows = stat.executeUpdate(sql);

            if (affectedRows > 0) {
                System.out.println("Reservation deleted successfully!");
            } else {
                System.out.println("Deletion failed.");
            }

            stat.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public static void exit() throws InterruptedException{
        System.out.print("Exiting System");
        int i=5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("ThankYou for using hotel Reservation System!!");
    }
}