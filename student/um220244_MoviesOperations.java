package student;

import rs.ac.bg.etf.sab.operations.MoviesOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class um220244_MoviesOperations implements MoviesOperations {

    Connection connection;

    public um220244_MoviesOperations(){
        connection = DB.getInstance().getConnection();
    }
    @Override
    public Integer addMovie(String s, Integer integer, String s1) {
        try (PreparedStatement insert1 = connection.prepareStatement("insert into film values(?, ?)", PreparedStatement.RETURN_GENERATED_KEYS);
            PreparedStatement insert2 = connection.prepareStatement("insert into Film_Zanr values (?,?)")){

            connection.setAutoCommit(false);

            insert1.setString(1, s);
            insert1.setString(2, s1);
            insert1.execute();
            ResultSet rs = insert1.getGeneratedKeys();
            Integer SifF;
            if (rs.next()){
                SifF = rs.getInt(1);
            } else {
                return null;
            }
            insert2.setInt(1, SifF);
            insert2.setInt(2, integer);
            insert2.execute();
            connection.commit();
            return SifF;
        } catch (Exception e){
            //e.printStackTrace();
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return null;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public Integer updateMovieTitle(Integer integer, String s) {
        try (PreparedStatement ps = connection.prepareStatement("update film set naslov=? where sifF=?")){
            ps.setString(1, s);
            ps.setInt(2, integer);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer addGenreToMovie(Integer integer, Integer integer1) {
        try (PreparedStatement ps = connection.prepareStatement("Insert into Film_Zanr values (?, ?)")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.execute();
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer removeGenreFromMovie(Integer integer, Integer integer1) {
        try (PreparedStatement ps = connection.prepareStatement("Delete from Film_Zanr where SifF = ? and SifZ = ?")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.execute();
            if (ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer updateMovieDirector(Integer integer, String s) {
        try (PreparedStatement ps = connection.prepareStatement("update film set reziser=? where sifF=?")){
            ps.setString(1, s);
            ps.setInt(2, integer);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer removeMovie(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("delete from Film where sifF = ?")){
            ps.setInt(1, integer);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getMovieIds(String s, String s1) {
        try (PreparedStatement ps = connection.prepareStatement("Select SifF from film where naslov=? and reziser=?")){
            ps.setString(1, s);
            ps.setString(2, s1);
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (Exception e){
           // e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getAllMovieIds() {
        try (PreparedStatement ps = connection.prepareStatement("Select SifF from film")){
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        }catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getMovieIdsByGenre(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("Select SifF from Film_Zanr where SifZ = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (Exception e){
           // e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getGenreIdsForMovie(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("Select SifZ from Film_Zanr where SifF = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (Exception e){

        }
        return null;
    }

    @Override
    public List<Integer> getMovieIdsByDirector(String s) {
        try (PreparedStatement ps = connection.prepareStatement("Select SifF from film where reziser=?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (Exception r){
           // r.printStackTrace();
        }
        return null;
    }
}
