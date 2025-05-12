package com.avalansheee.patient_reminder_logger;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AppointmentRepositoryImpl implements AppointmentRepository{


    private static final Set<String> ALLOWED_TABLES = Set.of("appointments", "doneappointments");

    @Override
    public boolean addAppt(Appointment appointment, String tableName) {

        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Invalid table name " + tableName);
        }

        String query = "INSERT INTO " + tableName + "( recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck, scheduledDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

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


            return (stmt.executeUpdate() > 0);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteAppt(Integer apptID, String tableName) {

        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Invalid table name " + tableName);
        }

        String query = "DELETE FROM "+ tableName +" WHERE ID = ?";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, apptID);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }


    @Override
    public boolean updateAppt(Appointment appointment, String tableName) {

        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Invalid table name " + tableName);
        }

        String query = "UPDATE appointments SET patientNameSurname = ?, apptDescription = ?, patientBirthDate = ?, phoneNumber = ?, tcNumber = ?, doctorName = ?, implantBrand = ?, statusCheck = ?, scheduledDate = ?  WHERE id = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {


            stmt.setString(1, appointment.getPatientNameSurname());
            stmt.setString(2, appointment.getApptDescription());
            stmt.setString(3, appointment.getPatientBirthDate());
            stmt.setLong(4, appointment.getPhoneNumber());
            stmt.setLong(5, appointment.getTcNumber());
            stmt.setString(6, appointment.getDoctorName());
            stmt.setString(7, appointment.getImplantBrand());
            stmt.setBoolean(8, appointment.getStatusCheck());
            stmt.setDate(9, Date.valueOf(appointment.getScheduledDate()));
            stmt.setInt(10, appointment.getApptID());

            return (stmt.executeUpdate() > 0);




        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<Appointment> searchAppts(String searchBarInput, String tableName) {

        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Invalid table name " + tableName);
        }

        List<Appointment> appointments = new ArrayList<>();
        String query = "SELECT * FROM " + tableName + " WHERE patientNameSurname LIKE ? OR CAST(tcNumber AS CHAR) LIKE ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, "%" + searchBarInput + "%");
            stmt.setString(2, "%" + searchBarInput + "%");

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
                Integer apptID = rs.getInt("ID");

                appointments.add(new Appointment(recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName, implantBrand, statusCheck, scheduledDate,apptID));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }




    @Override
    public List<Appointment> getDoneAppts() {

        String query = "SELECT * FROM doneappointments";
        List<Appointment> doneAppointments = new ArrayList<>();

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            while(rs.next()) {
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
                Integer apptID = rs.getInt("ID");

                doneAppointments.add(new Appointment(recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName, implantBrand, statusCheck, scheduledDate,apptID));
            }

            stmt.executeUpdate();

            return doneAppointments;


        }catch (SQLException e) {
            e.printStackTrace();}
        return null;
    }

    @Override
    public List<Appointment> getApptsForDate(LocalDate date) {
        String query = "SELECT * FROM appointments WHERE recordDate = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while(rs.next()) {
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
                Integer apptID = rs.getInt("ID");


                appointments.add(new Appointment(recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName, implantBrand, statusCheck, scheduledDate, apptID));

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    @Override
    public boolean hasApptsOnDate(LocalDate date) {
        String query = "SELECT COUNT(*) FROM appointments WHERE recordDate = ?";
        try (Connection conn = DatabaseConnector.connect();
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

    @Override
    public List<Appointment> getClosestFiveAppts() {
        List<Appointment> appointments = new ArrayList<>();


        String query = "SELECT recordDate,patientNameSurname, apptDescription, phoneNumber, daysLeft FROM appointments ORDER BY daysLeft LIMIT 5";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            while(rs.next()) {
                LocalDate recordDate = rs.getDate("recordDate").toLocalDate();
                String patientNameSurname = rs.getString("patientNameSurname");
                String apptDescription = rs.getString("apptDescription");
                Long phoneNumber = rs.getLong("phoneNumber");
                Integer daysLeft = rs.getInt("daysLeft");

                appointments.add(new Appointment(recordDate, patientNameSurname, apptDescription, phoneNumber, daysLeft));

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    @Override
    public List<Appointment> getAlarmedAppts() {
        List<Appointment> appointments = new ArrayList<>();

        String query = "SELECT patientNameSurname, apptDescription, phoneNumber, daysLeft FROM appointments WHERE daysLeft <= 0";

        try (Connection conn = DatabaseConnector.connect();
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

    @Override
    public boolean switchTables(Appointment appointment, String fromTable, String toTable) {

        if ( (!ALLOWED_TABLES.contains(fromTable)) || (!ALLOWED_TABLES.contains(toTable)) ) {
            throw new IllegalArgumentException("At least one of them is invalid table name: " + fromTable + " and " + toTable);
        }

        Integer apptID = appointment.getApptID();

        String insertQuery = "INSERT INTO "+ toTable +"(recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck,scheduledDate,daysLeft)" +
                " SELECT recordDate, patientNameSurname, apptDescription, patientBirthDate, phoneNumber, tcNumber, doctorName,implantBrand , statusCheck, scheduledDate, daysLeft FROM "+ fromTable +" WHERE id = ?";
        String deleteQuery = "DELETE FROM "+ fromTable +" WHERE id = ?";

        try(Connection conn = DatabaseConnector.connect();
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            PreparedStatement deleteStmt =conn.prepareStatement(deleteQuery)) {

            insertStmt.setInt(1,apptID);
            deleteStmt.setInt(2,apptID);

            return ( (insertStmt.executeUpdate() > 0) && (deleteStmt.executeUpdate() > 0) ) ;




        }catch(SQLException e){e.printStackTrace();}

        return false;
    }



    @Override
    public int countApptTables(String tableName) {

        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Invalid table name " + tableName);
        }

        String query = "SELECT COUNT(*) FROM " + tableName;
        int count = 0;

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            if (rs.next()){
                count = rs.getInt(1);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }



}
