package student;

import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class um220244_TagsOperations implements TagsOperations {
    Connection connection;

    public um220244_TagsOperations(){
        connection = DB.getInstance().getConnection();
    }

    @Override
    public Integer addTag(Integer integer, String s) {
        try (PreparedStatement chk = connection.prepareStatement("select 1 from Tag where sifT = ?");
            PreparedStatement insert = connection.prepareStatement("insert into tag values(?)");
            PreparedStatement fin = connection.prepareStatement("insert into Oznacen values (?, ?)")){

            connection.setAutoCommit(false);

            chk.setString(1, s);
            if(!chk.executeQuery().next()){
                insert.setString(1, s);
                insert.execute();
            }
            fin.setString(1, s);
            fin.setInt(2, integer);
            fin.execute();

            connection.commit();
            return integer;
        } catch (Exception e){
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
           // e.printStackTrace();
            return null;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public Integer removeTag(Integer integer, String s) {
        try (PreparedStatement ps = connection.prepareStatement("delete from Oznacen where sifF = ? and sifT = ?")){
            ps.setInt(1, integer);
            ps.setString(2, s);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
           // e.printStackTrace();
        }
        return null;
    }

    @Override
    public int removeAllTagsForMovie(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("delete from Oznacen where sifF = ?")){
            ps.setInt(1, integer);
            ps.execute();
            return ps.getUpdateCount();
        } catch (Exception e){
            //e.printStackTrace();
        }
        return 0;
    }

    @Override
    public boolean hasTag(Integer integer, String s) {
        try (PreparedStatement ps = connection.prepareStatement("select 1 from Oznacen where sifF = ? and sifT = ?;")){
            ps.setInt(1, integer);
            ps.setString(2, s);
            if(ps.executeQuery().next()){
                return true;
            }
        } catch (Exception e){
           // e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<String> getTagsForMovie(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("select SifT from Oznacen where SifF = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<String> list = new ArrayList<>();
            while (rs.next()){
                list.add(rs.getString(1).trim());
            }
            return list;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getMovieIdsByTag(String s) {
        try (PreparedStatement ps = connection.prepareStatement("Select SifF from Oznacen where SifT=?")){
            ps.setString(1, s);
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
    public List<String> getAllTags() {
        try (PreparedStatement ps = connection.prepareStatement("select * from tag")){
            ResultSet rs = ps.executeQuery();
            List<String> list = new ArrayList<>();

            while (rs.next()){
                list.add(rs.getString(1).trim());
            }
            return list;
        } catch (Exception e){
            //e.printStackTrace();
        }
        return null;
    }
}
