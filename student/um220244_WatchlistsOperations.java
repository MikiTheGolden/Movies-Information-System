package student;

import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class um220244_WatchlistsOperations implements WatchlistsOperations {

    Connection con;

    public um220244_WatchlistsOperations(){
        con = DB.getInstance().getConnection();
    }


    @Override
    public boolean addMovieToWatchlist(Integer integer, Integer integer1) {
        try (PreparedStatement ps = con.prepareStatement("insert into lista values(?, ?)")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.execute();
            return true;
        } catch (Exception e){
           // e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeMovieFromWatchlist(Integer integer, Integer integer1) {
        try (PreparedStatement ps = con.prepareStatement("delete from lista where sifk = ? and siff = ?")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ps.execute();
            return !(ps.getUpdateCount() == 0);
        } catch (Exception e){
            //e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean isMovieInWatchlist(Integer integer, Integer integer1) {
        try (PreparedStatement ps = con.prepareStatement("select * from lista where sifk = ? and siff = ?")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return true;
            }
            return false;
        } catch (Exception e){
          //  e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Integer> getMoviesInWatchlist(Integer integer) {
        try (PreparedStatement ps = con.prepareStatement("select siff from lista where sifk = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> list = new ArrayList<>();
            while (rs.next()){
                list.add(rs.getInt(1));
            }
            return list;
        } catch (Exception e){
           // e.printStackTrace();
        }


        return null;
    }

    @Override
    public List<Integer> getUsersWithMovieInWatchlist(Integer integer) {
        try (PreparedStatement ps = con.prepareStatement("select sifk from lista where siff = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> list = new ArrayList<>();
            while (rs.next()){
                list.add(rs.getInt(1));
            }
            return list;
        } catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }
}
