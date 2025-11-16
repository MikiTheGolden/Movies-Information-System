package student;

import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class um220244_RatingsOperations implements RatingsOperations {

    Connection connection;

    public um220244_RatingsOperations() {
        connection = DB.getInstance().getConnection();
    }


    @Override
    public boolean addRating(Integer integer, Integer integer1, Integer integer2) {
        try (PreparedStatement ps = connection.prepareStatement("INSERT INTO ocena VALUES (?, ?, ?, ?)");
        PreparedStatement chk = connection.prepareStatement("select 1 from ocena where sifk = ? and siff = ?");
             CallableStatement cs = connection.prepareCall("{ call SP_REWARD_USER_ }");
             PreparedStatement gradeCnt = connection.prepareStatement("select count(*) from ocena where sifk = ?")) {
            gradeCnt.setInt(1, integer);
            ResultSet cnt = gradeCnt.executeQuery();
            Integer gradeCount = 0;
            if (cnt.next()) {
                gradeCount = cnt.getInt(1);
            }
            connection.setAutoCommit(false);
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.setInt(3, integer2);
            ps.setBoolean(4, gradeCount >= 9);
            ps.execute();
            connection.commit();
            chk.setInt(1, integer);
            chk.setInt(2, integer1);
            ResultSet rs = chk.executeQuery();
            if(rs.next()){
                connection.commit();
                return true;
            }
            return  false;
        } catch (Exception e){
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public boolean updateRating(Integer integer, Integer integer1, Integer integer2) {
        try (PreparedStatement ps = connection.prepareStatement("UPDATE ocena SET ocena = ? WHERE siff = ? and sifk = ?")) {
            ps.setInt(1, integer2);
            ps.setInt(2, integer1);
            ps.setInt(3, integer);
            ps.execute();
            return !(ps.getUpdateCount() == 0);
        } catch (Exception e){
           // e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeRating(Integer integer, Integer integer1) {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM ocena WHERE siff = ? and sifk = ?")) {
            ps.setInt(1, integer1);
            ps.setInt(2, integer);
            ps.execute();
            return !(ps.getUpdateCount() == 0);
        } catch (Exception e){
          //  e.printStackTrace();
        }
        return false;
    }

    @Override
    public Integer getRating(Integer integer, Integer integer1) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT ocena FROM ocena WHERE siff = ? and sifk = ?")) {
            ps.setInt(1, integer1);
            ps.setInt(2, integer);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return null;
        } catch (Exception e){

           // e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("Select sifF from ocena where sifk = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> list = new ArrayList<>();
            while (rs.next()) {
                list.add(rs.getInt("sifF"));
            }
            return list;
        } catch (Exception e){
            //e.printStackTrace();
        }


        return null;
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("Select sifK from ocena where siff = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> list = new ArrayList<>();
            while (rs.next()) {
                list.add(rs.getInt("sifK"));
            }
            return list;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return List.of();
    }
}
