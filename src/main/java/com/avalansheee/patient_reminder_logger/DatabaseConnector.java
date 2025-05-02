package com.avalansheee.patient_reminder_logger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnector {


    private static final String URL = "jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME";
    private static final String USER = "YOUR_USERNAME";
    private static final String PASSWORD = "YOUR_PASSWORD";



    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }



    public boolean isValidLogin(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isLoggedThatDay(Appointment appointment) {
        String query = "SELECT * FROM appointments WHERE patientNameSurname = ? AND recordDate = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, appointment.getPatientNameSurname());
            stmt.setDate(2, Date.valueOf(appointment.getRecordDate()));
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        }
        catch (SQLException e) {
            return false;
        }

    }





    public static void addAppointment(Appointment appointment) {


        String query = "INSERT INTO appointments (recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck, scheduledDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setDate(1, Date.valueOf(appointment.getRecordDate()));
            stmt.setString(2, appointment.getPatientNameSurname());
            stmt.setString(3, appointment.getApptDescription());
            stmt.setString(4, appointment.getPatientBirthDate());
            stmt.setLong(5, appointment.getPhoneNumber());
            stmt.setLong(6, appointment.getTcNumber());
            stmt.setString(7, appointment.getDoctorName());
            stmt.setString(8, appointment.getImplantBrand());
            stmt.setBoolean(9, appointment.getStatusCheck());
            stmt.setDate(10, Date.valueOf(appointment.getScheduledDate()));

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }






    public static List<Appointment> getApptsForDay(LocalDate date) {
        String query = "SELECT * FROM appointments WHERE recordDate = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                String patientBirthDate = rs.getString("patientBirthDate");
                Long phoneNumber = rs.getLong("phoneNumber");
                Long tcNumber = rs.getLong("tcNumber");
                String doctorName = rs.getString("doctorName");
                String implantBrand = rs.getString("implantBrand");
                Boolean statusCheck = rs.getBoolean("statusCheck");
                LocalDate scheduledDate = rs.getDate("scheduledDate").toLocalDate();


                appointments.add(new Appointment(recordDate,patientNameSurname,apptDescription,patientBirthDate,phoneNumber,tcNumber,doctorName,implantBrand,statusCheck,scheduledDate));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }




    public static boolean hasApptsOnDate(LocalDate date) {
        String query = "SELECT COUNT(*) FROM appointments WHERE recordDate = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }



    public static boolean deleteAppointment(int id) {


        String query = "DELETE FROM appointments WHERE ID = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }


    public static boolean deleteDoneAppointment(int id) {


        String query = "DELETE FROM doneappointments WHERE ID = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;

    }



    public static Boolean updateAppointment(Appointment appointment, int id) {

        String query = "UPDATE appointments SET patientNameSurname = ?, apptDescription = ?, patientBirthDate = ?, phoneNumber = ?, tcNumber = ?, doctorName = ?, implantBrand = ?, statusCheck = ?, scheduledDate = ?  WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)){

            //  stmt.setDate(1, Date.valueOf(appointment.getRecordDate()));
            stmt.setString(1, appointment.getPatientNameSurname());
            stmt.setString(2, appointment.getApptDescription());
            stmt.setString(3, appointment.getPatientBirthDate());
            stmt.setLong(4, appointment.getPhoneNumber());
            stmt.setLong(5, appointment.getTcNumber());
            stmt.setString(6, appointment.getDoctorName());
            stmt.setString(7, appointment.getImplantBrand());
            stmt.setBoolean(8, appointment.getStatusCheck());
            stmt.setDate(9, Date.valueOf(appointment.getScheduledDate()));
            stmt.setInt(10 , id );

            int rowsAffected = stmt.executeUpdate();

            if(rowsAffected <= 0) { return false;}


        } catch (SQLException e){
            e.printStackTrace();
        }

        return true;

    }


    public static Boolean updateDoneAppointment(Appointment appointment, int id) {

        String query = "UPDATE doneappointments SET statusCheck = ?  WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setBoolean(1, appointment.getStatusCheck());
            stmt.setInt(2, id);


            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected <= 0) {
                return false;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

        return true;
    }





    public static List<Appointment> searchAppts(String SearchBarQuery) {
        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT * FROM appointments WHERE patientNameSurname LIKE ? OR CAST(tcNumber AS CHAR) LIKE ?";

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, "%" + SearchBarQuery + "%");
            stmt.setString(2, "%" + SearchBarQuery + "%");

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                String patientBirthDate = rs.getString("patientBirthDate");
                Long phoneNumber = rs.getLong("phoneNumber");
                Long tcNumber = rs.getLong("tcNumber");
                String doctorName = rs.getString("doctorName");
                String implantBrand = rs.getString("implantBrand");
                Boolean statusCheck = rs.getBoolean("statusCheck");
                LocalDate scheduledDate = rs.getDate("scheduledDate").toLocalDate();

                appointments.add(new Appointment(recordDate,patientNameSurname,apptDescription,patientBirthDate,phoneNumber,tcNumber,doctorName,implantBrand,statusCheck,scheduledDate));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    public static List<Appointment> searchDoneAppts(String SearchBarQuery) {

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT * FROM doneappointments WHERE patientNameSurname LIKE ? OR CAST(tcNumber AS CHAR) LIKE ?";

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, "%" + SearchBarQuery + "%");
            stmt.setString(2, "%" + SearchBarQuery + "%");

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                String patientBirthDate = rs.getString("patientBirthDate");
                Long phoneNumber = rs.getLong("phoneNumber");
                Long tcNumber = rs.getLong("tcNumber");
                String doctorName = rs.getString("doctorName");
                String implantBrand = rs.getString("implantBrand");
                Boolean statusCheck = rs.getBoolean("statusCheck");
                LocalDate scheduledDate = rs.getDate("scheduledDate").toLocalDate();

                appointments.add(new Appointment(recordDate,patientNameSurname,apptDescription,patientBirthDate,phoneNumber,tcNumber,doctorName,implantBrand,statusCheck,scheduledDate));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;

    }



    public static int getIDOfChosenRow(Appointment appointment) {

        String query = "SELECT ID FROM appointments WHERE patientNameSurname = ? AND apptDescription = ? AND recordDate = ? " +
                "UNION " +
                "SELECT ID FROM doneappointments WHERE patientNameSurname = ? AND apptDescription = ? AND recordDate = ?";

        int id = 0;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, appointment.getPatientNameSurname());
            stmt.setString(2, appointment.getApptDescription());
            stmt.setDate(3, Date.valueOf(appointment.getRecordDate()));

            stmt.setString(4, appointment.getPatientNameSurname());
            stmt.setString(5, appointment.getApptDescription());
            stmt.setDate(6, Date.valueOf(appointment.getRecordDate()));

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) {
                id = rs.getInt("ID");}

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return id;
    }


    public static List<Appointment> getCloserFive() {

        List<Appointment> appointments = new ArrayList<>();


        String query = "SELECT recordDate,patientNameSurname, apptDescription, phoneNumber, daysLeft FROM appointments WHERE daysLeft > 0 ORDER BY daysLeft ASC LIMIT 5";

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                Long phoneNumber = rs.getLong("phoneNumber");
                Integer daysLeft = rs.getInt("daysLeft");
                appointments.add(new Appointment(recordDate,patientNameSurname,apptDescription,phoneNumber,daysLeft));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }



        return appointments;

    }



    public static List<Appointment> getAlarmedAppts() {

        List<Appointment> appointments = new ArrayList<>();

        String query = "SELECT patientNameSurname, apptDescription, phoneNumber, daysLeft FROM appointments WHERE daysLeft <= 0";

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                Long phoneNumber = rs.getLong("phoneNumber");
                Integer daysLeft = rs.getInt("daysLeft");
                appointments.add(new Appointment(patientNameSurname, apptDescription, phoneNumber, daysLeft));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }



        return appointments;
    }






    public static void switchTables(Appointment appointment) {



        int id = getIDOfChosenRow(appointment);



        if (appointment.getStatusCheck() == true) {

            String insertQuery = "INSERT INTO doneappointments (recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck,scheduledDate,daysLeft)" +
                    " SELECT recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck, scheduledDate, daysLeft FROM appointments WHERE id = ?";
            String deleteQuery = "DELETE FROM appointments WHERE id = ?";



            try (Connection conn = connect();
                 PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                 PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {

                insertStmt.setInt(1, id);
                deleteStmt.setInt(1, id);

                insertStmt.executeUpdate();
                deleteStmt.executeUpdate();


            } catch (SQLException e) {
                e.printStackTrace();
            }


        } else if (appointment.getStatusCheck() == false) {

            appointment.setStatusCheck(false);
            String insertQuery = "INSERT INTO appointments (recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck, scheduledDate,daysLeft)" +
                    " SELECT recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber , doctorName,implantBrand , statusCheck, scheduledDate, daysLeft FROM doneappointments WHERE id = ?";
            String deleteQuery = "DELETE FROM doneappointments WHERE id = ?";

            try (Connection conn = connect();
                 PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                 PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {

                insertStmt.setInt(1, id);
                deleteStmt.setInt(1, id);


                insertStmt.executeUpdate();
                deleteStmt.executeUpdate();



            } catch (SQLException e) {
                e.printStackTrace();}


        }



    }





    public static List<Appointment> getDoneAppts() {
        String query = "SELECT * FROM doneappointments";
        List<Appointment> doneAppointments = new ArrayList<>();

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                String patientBirthDate = rs.getString("patientBirthDate");
                Long phoneNumber = rs.getLong("phoneNumber");
                Long tcNumber = rs.getLong("tcNumber");
                String doctorName = rs.getString("doctorName");
                String implantBrand = rs.getString("implantBrand");
                Boolean statusCheck = rs.getBoolean("statusCheck");
                LocalDate scheduledDate = rs.getDate("scheduledDate").toLocalDate();


                doneAppointments.add(new Appointment(recordDate,patientNameSurname,apptDescription,patientBirthDate,phoneNumber,tcNumber,doctorName,implantBrand,statusCheck,scheduledDate));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doneAppointments;
    }





    public static Integer countTotalAppts() {
        String query = "SELECT COUNT(*) FROM appointments";
        int count = 0;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);

            }
        } catch (SQLException e) {
            e.printStackTrace(); }


        return count;

    }




    public static Integer countTotalDoneAppts() {
        String query = "SELECT COUNT(*) FROM doneappointments";
        int count = 0;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }





}
